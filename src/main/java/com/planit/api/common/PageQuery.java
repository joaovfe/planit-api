package com.planit.api.common;

import org.springframework.data.domain.PageRequest;

/** Parâmetros de listagem paginada que andam sempre juntos: busca, quantidade e deslocamento. */
public record PageQuery(String search, int take, int skip) {

    public boolean hasSearch() {
        return search != null && !search.isEmpty();
    }

    /** Converte o deslocamento em número de página: {@code skip / take}. */
    public PageRequest toPageRequest() {
        return PageRequest.of(skip / take, take);
    }
}
