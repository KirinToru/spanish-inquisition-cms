package com.sic.core.interrogation;

import com.sic.common.exception.BadRequestException;
import com.sic.common.exception.ConflictException;
import com.sic.core.heretic.Heretic;
import com.sic.core.heretic.HereticRepository;
import com.sic.core.inventory.InterrogationRoom;
import com.sic.core.inventory.InterrogationRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests verifying interrogation time-range validation and room collision detection.
 *
 * @brief Unit tests for InterrogationService scheduling rules.
 */
@ExtendWith(MockitoExtension.class)
class InterrogationServiceTest {

    @Mock
    private InterrogationRepository interrogationRepository;

    @Mock
    private InterrogationRecordRepository recordRepository;

    @Mock
    private HereticRepository hereticRepository;

    @Mock
    private InquisitorRepository inquisitorRepository;

    @Mock
    private InterrogationRoomRepository roomRepository;

    private InterrogationService interrogationService;

    @BeforeEach
    void setUp() {
        interrogationService = new InterrogationService(
                interrogationRepository,
                recordRepository,
                hereticRepository,
                inquisitorRepository,
                roomRepository
        );
    }

    @Test
    void shouldRejectEndTimeEarlierThanStartTime() {
        Instant start = Instant.parse("2026-12-10T12:00:00Z");
        Instant end = Instant.parse("2026-12-10T11:30:00Z");

        assertThatThrownBy(() -> InterrogationService.validateTimeRange(start, end))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("endTime");
    }

    @Test
    void shouldDetectOverlappingAndAllowBackToBackIntervals() {
        Instant t10 = Instant.parse("2026-12-10T10:00:00Z");
        Instant t11 = Instant.parse("2026-12-10T11:00:00Z");
        Instant t12 = Instant.parse("2026-12-10T12:00:00Z");
        Instant t13 = Instant.parse("2026-12-10T13:00:00Z");

        // Overlapping intervals collide
        assertThat(InterrogationService.intervalsOverlap(t10, t12, t11, t13)).isTrue();
        // Contained interval collides
        assertThat(InterrogationService.intervalsOverlap(t10, t13, t11, t12)).isTrue();
        // Back-to-back sessions do not collide
        assertThat(InterrogationService.intervalsOverlap(t10, t11, t11, t12)).isFalse();
        // Open-ended ongoing session collides with later slot
        assertThat(InterrogationService.intervalsOverlap(t10, null, t11, t12)).isTrue();
        // Open-ended session starting exactly when previous ends does not collide
        assertThat(InterrogationService.intervalsOverlap(t10, t11, t11, null)).isFalse();
    }

    @Test
    void shouldThrowConflictWhenRoomAlreadyBookedInTimeSlot() {
        Instant existingStart = Instant.parse("2026-12-10T10:00:00Z");
        Instant existingEnd = Instant.parse("2026-12-10T12:00:00Z");

        Heretic heretic = mock(Heretic.class);
        Inquisitor inquisitor = mock(Inquisitor.class);
        InterrogationRoom room = mock(InterrogationRoom.class);
        when(room.getId()).thenReturn(3L);

        Interrogation existing = new Interrogation();
        existing.setStartTime(existingStart);
        existing.setEndTime(existingEnd);

        when(hereticRepository.findById(1L)).thenReturn(Optional.of(heretic));
        when(inquisitorRepository.findById(2L)).thenReturn(Optional.of(inquisitor));
        when(roomRepository.findById(3L)).thenReturn(Optional.of(room));
        when(interrogationRepository.findByRoomId(3L)).thenReturn(List.of(existing));

        InterrogationRequest conflictingRequest = new InterrogationRequest(
                1L, 2L, 3L, null,
                Instant.parse("2026-12-10T11:00:00Z"),
                Instant.parse("2026-12-10T13:00:00Z"),
                "Questioning", false, null, null
        );

        assertThatThrownBy(() -> interrogationService.create(conflictingRequest, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already booked");

        verify(interrogationRepository, never()).save(any());
    }
}
