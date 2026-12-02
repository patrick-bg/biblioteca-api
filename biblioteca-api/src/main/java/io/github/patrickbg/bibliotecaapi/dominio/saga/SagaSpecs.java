package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class SagaSpecs {

    public static Specification<SagaEntity> autorEqual(UUID autorId) {
        return (root, query, criteriaBuilder) -> {
            if (autorId == null) {
                return null;
            }
            return criteriaBuilder.equal(root.get("autor").get("id"), autorId);
        };
    }

    public static Specification<SagaEntity> nomeLike(String nome) {
        return (root, query, criteriaBuilder) -> {
            if (nome == null || nome.isBlank()) {
                return null;
            }

            String padraoBusca = "%" + nome.trim().toLowerCase() + "%";
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("nome")), padraoBusca
            );
        };
    }

    public static Specification<SagaEntity> livrosPrevistosEqual(Integer livrosPrevistos) {
        return (root, query, criteriaBuilder) -> {
            if (livrosPrevistos == null) {
                return null;
            }
            return criteriaBuilder.equal(root.get("saga").get("totalLivrosPrevistos"), livrosPrevistos);
        };
    }
}
