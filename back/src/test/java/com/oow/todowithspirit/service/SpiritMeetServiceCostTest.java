package com.oow.todowithspirit.service;

import com.oow.todowithspirit.domain.currency.CurrencyReason;
import com.oow.todowithspirit.domain.spirit.*;
import com.oow.todowithspirit.domain.user.User;
import com.oow.todowithspirit.domain.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SpiritMeetServiceCostTest {

    private static final Long USER_ID = 1L;
    private static final long MEET_COST = 100L;

    private final SpiritRepository spiritRepository = mock(SpiritRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final CurrencyService currencyService = mock(CurrencyService.class);
    private final SpiritSpeciesRepository spiritSpeciesRepository = mock(SpiritSpeciesRepository.class);
    private final SpiritMeetRepository spiritMeetRepository = mock(SpiritMeetRepository.class);
    private final SpiritEggOptionRepository spiritEggOptionRepository = mock(SpiritEggOptionRepository.class);
    private final SpiritService spiritService = mock(SpiritService.class);

    private SpiritMeetService service;

    @BeforeEach
    void setUp() {
        service = new SpiritMeetService(spiritRepository, userRepository, currencyService,
                spiritSpeciesRepository, spiritMeetRepository, spiritEggOptionRepository, spiritService);
        ReflectionTestUtils.setField(service, "meetCost", MEET_COST);
        ReflectionTestUtils.setField(service, "candidateCount", 3);

        User user = User.ofSocialSignup("user@example.com", "nick", true);
        ReflectionTestUtils.setField(user, "id", USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(spiritMeetRepository.findByUserIdAndStatus(USER_ID, SpiritMeetStatus.PENDING)).thenReturn(Optional.empty());
        when(spiritService.ownedSpiritsBySpecies(eq(USER_ID), any())).thenReturn(Map.of());

        List<SpiritSpecies> species = List.of(species(10L), species(11L), species(12L));
        when(spiritSpeciesRepository.findAllByOrderBySortOrderAsc()).thenReturn(species);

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
    void draw_afterFirstMeet_debitsMeetCost() {
        when(spiritMeetRepository.existsByUserId(USER_ID)).thenReturn(true);

        service.draw(USER_ID);

        verify(currencyService).debit(USER_ID, MEET_COST, CurrencyReason.SPIRIT_MEET);
        assertThat(savedMeet().getCost()).isEqualTo(MEET_COST);
    }

    private SpiritMeet savedMeet() {
        ArgumentCaptor<SpiritMeet> captor = ArgumentCaptor.forClass(SpiritMeet.class);
        verify(spiritMeetRepository).saveAndFlush(captor.capture());
        return captor.getValue();
    }

    private SpiritSpecies species(Long id) {
        SpiritSpecies species = mock(SpiritSpecies.class);
        when(species.getId()).thenReturn(id);
        return species;
    }
}
