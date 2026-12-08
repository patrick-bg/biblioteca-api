package io.github.patrickbg.bibliotecaapi.dominio.autor;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.PaisOrigemAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.StatusAutor;
import org.springframework.data.jpa.domain.Specification;

public class AutorSpecs {

    public static Specification<AutorEntity> paisOrigemEqual(PaisOrigemAutor paisOrigem){
        return (root, query, criteriaBuilder) -> {
            if(paisOrigem == null){
                return null;
            }
            return criteriaBuilder.equal(root.get("paisOrigem"), paisOrigem);
        };
    }

    public static Specification<AutorEntity> nomeLike(String nome){
        return (root, query, criteriaBuilder) -> {
            if(nome == null || nome.isBlank()){
                return null;
            }

            String padraoBusca = "%" + nome.trim().toLowerCase() + "%" ;
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("nome")), padraoBusca);
        };
    }

    public static Specification<AutorEntity> generoAutorEqual(GeneroAutor generoAutor){
        return (root, query, criteriaBuilder) -> {
            if(generoAutor == null){
                return null;
            }
            return criteriaBuilder.equal(root.get("generoAutor"), generoAutor);
        };
    }

    public static Specification<AutorEntity> statusAutorEqual(StatusAutor statusAutor){
        return (root, query, criteriaBuilder) -> {
            if(statusAutor == null){
                return null;
            }
            return criteriaBuilder.equal(root.get("statusAutor"), statusAutor);
        };
    }
}
