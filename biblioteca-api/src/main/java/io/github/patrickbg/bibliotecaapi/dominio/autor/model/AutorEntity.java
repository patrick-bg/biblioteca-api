package io.github.patrickbg.bibliotecaapi.dominio.autor.model;

import io.github.patrickbg.bibliotecaapi.dominio.livro.model.LivroEntity;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "autor")
@Getter
@Setter
@ToString(exclude = "livros")
public class AutorEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_autor", nullable = false)
    private StatusAutor statusAutor;

    @Column(name = "data_falecimento")
    private LocalDate dataFalecimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "genero_autor", nullable = false)
    private GeneroAutor generoAutor;

    @Enumerated(EnumType.STRING)
    @Column(name = "pais", nullable = false)
    private PaisOrigemAutor paisOrigem;

    @Column(name = "foto")
    private String foto;

    @OneToMany(mappedBy = "autor", fetch = FetchType.LAZY)
    @OrderBy("titulo ASC")
    private List<LivroEntity> livros = new ArrayList<>();

    @OneToMany(mappedBy = "autor")
    private List<SagaEntity> sagas = new ArrayList<>();
}
