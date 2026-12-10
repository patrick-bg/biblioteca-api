package io.github.patrickbg.bibliotecaapi.dominio.livro.model;

import io.github.patrickbg.bibliotecaapi.dominio.autor.model.AutorEntity;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.model.CitacaoEntity;
import io.github.patrickbg.bibliotecaapi.dominio.saga.model.SagaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "livro")
@Getter
@Setter
@ToString(exclude = "autor")
public class LivroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "isbn", length = 20, nullable = false)
    private String isbn;

    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;

    @Column(name = "data_publicacao", nullable = false)
    private LocalDate dataPublicacao;

    @Column(name = "genero", nullable = false)
    @Enumerated(EnumType.STRING)
    private GeneroLivro genero;

    @Column(name = "preco", nullable = false, precision = 15, scale = 2)
    private BigDecimal preco;

    @ManyToOne
    @JoinColumn(name = "autor_id", nullable = false)
    private AutorEntity autor;

    @Enumerated(EnumType.STRING)
    @Column(name = "idioma", nullable = false)
    private IdiomaLivro idioma;

    @Enumerated(EnumType.STRING)
    @Column(name = "formato", nullable = false)
    private FormatoLivro formato;

    @Column(name = "editora", nullable = false)
    private String editora;

    @Column(name = "paginas_totais", nullable = false)
    private Integer paginasTotais;

    @Column(name = "paginas_lidas")
    private Integer paginasLidas = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusLivro status;

    @Column(name = "data_atualizacao")
    private LocalDate dataAtualizacao;

    @Column(name = "lido_em")
    private YearMonth lidoEm;

    @Column(name = "url_capa")
    private String urlCapa;

    @Column(name = "nota", precision = 2, scale = 1)
    private BigDecimal nota;

    //@Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "capa")
    private byte[] capa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saga_id")
    private SagaEntity saga;

    @Column(name = "volume_saga")
    private Integer volumeSaga;

    @Column(name = "resenha", columnDefinition = "TEXT")
    private String resenha;

    @OneToMany(mappedBy = "livro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataLeitura DESC, dataCriacao DESC")
    private List<SessaoLeituraEntity> sessoes = new ArrayList<>();

    @OneToMany(mappedBy = "livro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("pagina ASC, dataCriacao DESC")
    private List<CitacaoEntity> citacoes = new ArrayList<>();

    @PrePersist
    @PreUpdate
    public void prePersist(){
        setDataAtualizacao(LocalDate.now());
    }

}
