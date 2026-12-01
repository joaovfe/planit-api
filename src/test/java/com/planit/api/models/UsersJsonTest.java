package com.planit.api.models;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/** O hash da senha nunca pode sair na resposta da API (bug 7.1, GET /viagens). */
class UsersJsonTest {

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void userJsonDoesNotExposeThePasswordHash() throws Exception {
        Users user =
                Users.builder()
                        .id(1L)
                        .name("Ana")
                        .email("ana@planit.com")
                        .passwordHash("$2a$10$segredo")
                        .build();

        String json = mapper.writeValueAsString(user);

        assertThat(json).doesNotContain("passwordHash").doesNotContain("$2a$10$segredo");
        assertThat(json).contains("\"email\":\"ana@planit.com\"");
    }

    @Test
    void tripJsonDoesNotExposeThePasswordHashOfTheOwnerOrParticipants() throws Exception {
        Users owner = Users.builder().id(1L).passwordHash("hash-do-dono").build();
        Users guest = Users.builder().id(2L).passwordHash("hash-do-convidado").build();
        TripModel trip =
                TripModel.builder()
                        .id(9L)
                        .user(owner)
                        .participants(java.util.List.of(guest))
                        .build();

        String json = mapper.writeValueAsString(trip);

        assertThat(json).doesNotContain("hash-do-dono").doesNotContain("hash-do-convidado");
    }
}
