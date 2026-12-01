package com.planit.api.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.CrudRepository;
import org.springframework.web.server.ResponseStatusException;

class EntityLookupTest {

    @SuppressWarnings("unchecked")
    private final CrudRepository<String, Long> repository = mock(CrudRepository.class);

    @Test
    void returnsTheEntityWhenItExists() {
        when(repository.findById(1L)).thenReturn(Optional.of("achado"));

        assertThat(EntityLookup.findOrThrow(repository, 1L, "não achei")).isEqualTo("achado");
    }

    @Test
    void throwsResourceNotFoundWithTheGivenMessageWhenMissing() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> EntityLookup.findOrThrow(repository, 2L, "não achei"))
                .isInstanceOf(ResourceNotFoundException.class)
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        e -> {
                            assertThat(e.getStatusCode().value()).isEqualTo(404);
                            assertThat(e.getReason()).isEqualTo("não achei");
                        });
    }
}
