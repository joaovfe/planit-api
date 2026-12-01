package com.planit.api.common;

import org.springframework.data.repository.CrudRepository;

/** Busca por id que lança {@link ResourceNotFoundException} quando o registro não existe. */
public final class EntityLookup {

    private EntityLookup() {}

    /**
     * Devolve a entidade com o id dado.
     *
     * @throws ResourceNotFoundException com a mensagem informada, se não existir
     */
    public static <T> T findOrThrow(CrudRepository<T, Long> repository, Long id, String message) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(message));
    }
}
