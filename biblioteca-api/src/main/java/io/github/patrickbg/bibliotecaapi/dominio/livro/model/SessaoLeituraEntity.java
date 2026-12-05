package io.github.patrickbg.bibliotecaapi.dominio.livro.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sessao_leitura")
@Getter
@Setter
@NoArgsConstructor
public class SessaoLeituraEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    private LivroEntity livro;

    @Column(name = "data_leitura", nullable = false)
    private LocalDate dataLeitura;

    @Column(name = "pagina_inicial", nullable = false)
    private Integer paginaInicial;

    @Column(name = "pagina_final", nullable = false)
    private Integer paginaFinal;

    @Column(name = "paginas_lidas_sessao",nullable = false)
    private Integer paginasLidasSessao;

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @CreationTimestamp
    @Column(name = "data_criacao", updatable = false)
    private LocalDateTime dataCriacao;
}
