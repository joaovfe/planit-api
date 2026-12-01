package com.planit.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Teste de fumaça sem subir o contexto do Spring: o contexto completo exige PostgreSQL e a chave do
 * Gemini, que não existem no CI. O pacote antigo (com.planit.planit) impedia o Spring de achar a
 * {@code @SpringBootConfiguration}; aqui a classe da aplicação é verificada direto.
 */
class ApiApplicationTests {

    @Test
    void applicationClassIsTheSpringBootEntryPoint() {
        assertThat(ApiApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
    }
}
