package com.oow.todowithspirit.domain.spirit;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 정령 만나기 1회. 재화를 내고 서버가 정한 후보 알 중 1개를 고른다.
 * 알마다 들어 있는 정령은 미리 정해 저장하며, 고르기 전까지는 다시 요청해도 같은 후보가 나온다.
 */
@Entity
@Table(name = "spirit_meets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpiritMeet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SpiritMeetStatus status;

    @Column(nullable = false)
    private long cost;

    // 목록 순서(position)가 곧 알 위치(slot)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "spirit_meet_candidates", joinColumns = @JoinColumn(name = "meet_id"))
    @OrderColumn(name = "position")
    private List<SpiritMeetCandidate> candidates = new ArrayList<>();

    @Column(name = "selected_species_id")
    private Long selectedSpeciesId;

    @Column(name = "spirit_id")
    private Long spiritId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public static SpiritMeet start(Long userId, long cost, List<SpiritMeetCandidate> candidates) {
        SpiritMeet meet = new SpiritMeet();
        meet.userId = userId;
        meet.status = SpiritMeetStatus.PENDING;
        meet.cost = cost;
        meet.candidates = new ArrayList<>(candidates);
        meet.createdAt = LocalDateTime.now();
        return meet;
    }

    public boolean isPending() {
        return status == SpiritMeetStatus.PENDING;
    }

    // slot 위치의 알. 범위 밖이면 null
    public SpiritMeetCandidate candidateAt(int slot) {
        return slot >= 0 && slot < candidates.size() ? candidates.get(slot) : null;
    }

    public void complete(Long speciesId, Long spiritId) {
        this.status = SpiritMeetStatus.COMPLETED;
        this.selectedSpeciesId = speciesId;
        this.spiritId = spiritId;
        this.completedAt = LocalDateTime.now();
    }
}
