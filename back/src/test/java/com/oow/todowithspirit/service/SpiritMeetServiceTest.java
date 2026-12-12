package com.oow.todowithspirit.service;

import com.oow.todowithspirit.domain.currency.CurrencyReason;
import com.oow.todowithspirit.domain.spirit.*;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import com.oow.todowithspirit.dto.spirit.SpiritMeetResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SpiritMeetServiceTest {

    private static final Long USER_ID = 1L;
    private static final long MEET_COST = 100L;

    private final SpiritRepository spiritRepository = mock(SpiritRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final CurrencyService currencyService = mock(CurrencyService.class);
    private final SpiritSpeciesRepository spiritSpeciesRepository = mock(SpiritSpeciesRepository.class);
    private final SpiritMeetRepository spiritMeetRepository = mock(SpiritMeetRepository.class);
    private final SpiritEggOptionRepository spiritEggOptionRepository = mock(SpiritEggOptionRepository.class);
    private final SpiritService spiritService = mock(SpiritService.class);

    // 마스터 데이터 순서: 기본 정령(숨김) → 파이스트롱 → 운디 → 시로 → 나무
    private final SpiritSpecies basic = species(1L, SpiritSpecies.BASIC_CODE, "기본 정령");
    private final SpiritSpecies fire = species(2L, "FIRE", "파이스트롱");
    private final SpiritSpecies water = species(3L, "DROP", "운디");
    private final SpiritSpecies wind = species(6L, "WIND", "시로");
    private final SpiritSpecies tree = species(7L, "TREE", "나무");
    private final List<SpiritSpecies> allSpecies = List.of(basic, fire, water, wind, tree);

    private SpiritMeetService service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new SpiritMeetService(spiritRepository, userRepository, currencyService,
                spiritSpeciesRepository, spiritMeetRepository, spiritEggOptionRepository, spiritService);
        ReflectionTestUtils.setField(service, "meetCost", MEET_COST);
        ReflectionTestUtils.setField(service, "candidateCount", 3);

        user = User.ofSocialSignup("user@example.com", "nick", true);
        ReflectionTestUtils.setField(user, "id", USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(spiritMeetRepository.findByUserIdAndStatus(USER_ID, SpiritMeetStatus.PENDING)).thenReturn(Optional.empty());
        when(spiritService.ownedSpiritsBySpecies(eq(USER_ID), any())).thenReturn(Map.of());

        when(spiritSpeciesRepository.findAllByOrderBySortOrderAsc()).thenReturn(allSpecies);
        when(spiritSpeciesRepository.findAllById(any())).thenAnswer(invocation -> {
            Collection<Long> ids = invocation.getArgument(0);
            return allSpecies.stream().filter(it -> ids.contains(it.getId())).toList();
        });

        SpiritEggOption egg = mock(SpiritEggOption.class);
        when(egg.getId()).thenReturn(100L);
        when(egg.getEggName()).thenReturn("egg");
        when(spiritEggOptionRepository.findAllByIsActiveTrueAndIsTutorialFalse()).thenReturn(List.of(egg));
        when(spiritEggOptionRepository.findAllById(any())).thenReturn(List.of(egg));

        when(spiritMeetRepository.saveAndFlush(any(SpiritMeet.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void draw_firstMeet_isFree() {
        when(spiritMeetRepository.existsByUserId(USER_ID)).thenReturn(false);

        service.draw(USER_ID);

        verify(currencyService, never()).debit(anyLong(), anyLong(), any());
        assertThat(savedMeet().getCost()).isZero();
    }

    @Test
    void draw_firstMeet_followsMasterDataOrderWithoutBasicAndRevealsSpecies() {
        when(spiritMeetRepository.existsByUserId(USER_ID)).thenReturn(false);

        SpiritMeetResponse response = service.draw(USER_ID);

        assertThat(savedMeet().getCandidates()).extracting(SpiritMeetCandidate::getSpeciesId)
                .containsExactly(2L, 3L, 6L);
        assertThat(response.getCandidates()).extracting(candidate -> candidate.getSpecies().getSpeciesName())
                .containsExactly("파이스트롱", "운디", "시로");
    }

    @Test
    void draw_afterFirstMeet_debitsMeetCostAndHidesSpecies() {
        when(spiritMeetRepository.existsByUserId(USER_ID)).thenReturn(true);

        SpiritMeetResponse response = service.draw(USER_ID);

        verify(currencyService).debit(USER_ID, MEET_COST, CurrencyReason.SPIRIT_MEET);
        assertThat(savedMeet().getCost()).isEqualTo(MEET_COST);
        assertThat(savedMeet().getCandidates()).extracting(SpiritMeetCandidate::getSpeciesId)
                .doesNotContain(1L);
        assertThat(response.getCandidates()).allSatisfy(candidate -> assertThat(candidate.getSpecies()).isNull());
    }

    @Test
    void select_createsRepresentativeSpiritWithTraits() {
        SpiritMeet meet = SpiritMeet.start(USER_ID, 0, List.of(new SpiritMeetCandidate(6L, 100L)));
        when(spiritMeetRepository.findByIdAndUserIdForUpdate(10L, USER_ID)).thenReturn(Optional.of(meet));
        when(spiritSpeciesRepository.findById(6L)).thenReturn(Optional.of(wind));
        when(spiritRepository.save(any(Spirit.class))).thenAnswer(invocation -> {
            Spirit spirit = invocation.getArgument(0);
            ReflectionTestUtils.setField(spirit, "id", 50L);
            return spirit;
        });

        service.select(USER_ID, 10L, 0);

        assertThat(user.getRepresentativeSpiritId()).isEqualTo(50L);
        verify(spiritService).assignRandomTraits(50L);
    }

    private SpiritMeet savedMeet() {
        ArgumentCaptor<SpiritMeet> captor = ArgumentCaptor.forClass(SpiritMeet.class);
        verify(spiritMeetRepository).saveAndFlush(captor.capture());
        return captor.getValue();
    }

    private SpiritSpecies species(Long id, String code, String name) {
        SpiritSpecies species = mock(SpiritSpecies.class);
        when(species.getId()).thenReturn(id);
        when(species.getSpeciesName()).thenReturn(name);
        when(species.isBasic()).thenReturn(SpiritSpecies.BASIC_CODE.equals(code));
        return species;
    }
}
