package io.github.patrickbg.bibliotecaapi.dominio.saga.model;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "saga")
@Getter
@Setter
public class SagaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nome", nullable = false, unique = true, length = 100)
    private String nome;

    @Column(name = "total_livros_previstos")
    private Integer totalLivrosPrevistos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id")
    private AutorEntity autor;

    @OneToMany(mappedBy = "saga", fetch = FetchType.LAZY)
    private List<LivroEntity> livros = new ArrayList<>();
}
