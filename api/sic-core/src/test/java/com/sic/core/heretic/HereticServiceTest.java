package com.sic.core.heretic;

import com.sic.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
 * Unit tests verifying automatic heresyType-to-Sin resolution and sin linking logic.
 *
 * @brief Unit tests for HereticService.
 */
@ExtendWith(MockitoExtension.class)
class HereticServiceTest {

    @Mock
    private HereticRepository hereticRepository;

    @Mock
    private SinRepository sinRepository;

    @Mock
    private HereticSinRepository hereticSinRepository;

    private HereticService hereticService;

    @BeforeEach
    void setUp() {
        hereticService = new HereticService(hereticRepository, sinRepository, hereticSinRepository);
    }

    @Test
    void shouldAutoCreateSinWhenHeresyTypeDoesNotExist() {
        when(hereticRepository.save(any(Heretic.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sinRepository.findByHeresyTypeIgnoreCase("Alchemy")).thenReturn(Optional.empty());
        when(sinRepository.save(any(Sin.class))).thenAnswer(invocation -> {
            Sin sin = invocation.getArgument(0);
            Sin created = mock(Sin.class);
            when(created.getId()).thenReturn(11L);
            when(created.getHeresyType()).thenReturn(sin.getHeresyType());
            return created;
        });

        HereticRequest request = new HereticRequest(
                "Mateo", "Cruz", 34, true, null, "Toledo",
                null, "Penance", " Alchemy ", null, "Brother Luis", null
        );

        HereticResponse response = hereticService.create(request);

        assertThat(response.heresyType()).isEqualTo("Alchemy");
        ArgumentCaptor<Sin> sinCaptor = ArgumentCaptor.forClass(Sin.class);
        verify(sinRepository).save(sinCaptor.capture());
        assertThat(sinCaptor.getValue().getHeresyType()).isEqualTo("Alchemy");
        assertThat(sinCaptor.getValue().getSeverityLevel()).isEqualTo(SeverityLevel.MODERATE);
        verify(hereticSinRepository).save(any(HereticSin.class));
    }

    @Test
    void shouldReuseExistingSinCaseInsensitivelyWithoutCreatingDuplicate() {
        when(hereticRepository.save(any(Heretic.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Sin existing = mock(Sin.class);
        when(existing.getId()).thenReturn(5L);
        when(existing.getHeresyType()).thenReturn("Witchcraft");
        when(sinRepository.findByHeresyTypeIgnoreCase("witchcraft")).thenReturn(Optional.of(existing));

        HereticRequest request = new HereticRequest(
                "Elena", "Ruiz", 29, false, null, "Seville",
                null, null, "witchcraft", null, null, null
        );

        HereticResponse response = hereticService.create(request);

        assertThat(response.heresyType()).isEqualTo("Witchcraft");
        verify(sinRepository, never()).save(any());
        verify(hereticSinRepository).save(any(HereticSin.class));
    }

    @Test
    void shouldThrowNotFoundWhenExplicitSinIdDoesNotExist() {
        when(hereticRepository.save(any(Heretic.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(sinRepository.findById(999L)).thenReturn(Optional.empty());

        HereticRequest request = new HereticRequest(
                "Diego", "Vega", 41, true, null, null,
                null, null, null, List.of(999L), null, null
        );

        assertThatThrownBy(() -> hereticService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }
}
