package io.github.patrickbg.bibliotecaapi.dominio.livro;

import io.github.patrickbg.bibliotecaapi.dominio.autor.AutorService;
import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.citacao.dto.NovaCitacaoForm;
import io.github.patrickbg.bibliotecaapi.dominio.livro.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("livros")
public class CadastroLivroController {

    @Autowired
    private LivroService livroService;

    @Autowired
    private AutorService autorService;

    @PostMapping
    public ResponseEntity<LivroDetalhes> criar(
            @RequestBody @Valid LivroForm novoLivro){
        LivroDetalhes detalhes = livroService.criar(novoLivro);
        return ResponseEntity.status(HttpStatus.CREATED).body(detalhes);
    }

    @GetMapping("{id}")
    public ResponseEntity<LivroDetalhes> obterDetalhes(@PathVariable UUID id){
        var result = livroService.obterDetalhes(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> atualizar(@PathVariable UUID id, @RequestBody @Valid LivroForm livroAtualizado){
        livroService.atualizar(id, livroAtualizado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("{id}/progresso")
    public ResponseEntity<LivroDetalhes> atualizarProgresso(
            @PathVariable UUID id,
            @RequestBody @Valid AtualizacaoLeituraForm form
    ){
        return ResponseEntity.ok(livroService.atualizarProgressoLeitura(id, form));
    }

    @PostMapping("{id}/sessoes")
    public ResponseEntity<LivroDetalhes> registrarSessao(
            @PathVariable UUID id,
            @RequestBody @Valid NovaSessaoLeituraForm form) {
        return ResponseEntity.ok(livroService.registrarSessaoLeitura(id, form));
    }

    @PatchMapping("{id}/resenha")
    public ResponseEntity<LivroDetalhes> salvarResenha(
            @PathVariable UUID id,
            @RequestBody @Valid ResenhaLivroForm form) {
        return ResponseEntity.ok(livroService.salvarResenha(id, form));
    }

    @PostMapping("{id}/citacoes")
    public ResponseEntity<LivroDetalhes> adicionarCitacao(
            @PathVariable UUID id,
            @RequestBody @Valid NovaCitacaoForm form
    ){
        return ResponseEntity.ok(livroService.adicionarCitacao(id, form));
    }

    @DeleteMapping("{id}/citacoes/{citacaoId}")
    public ResponseEntity<LivroDetalhes> removerCitacao(
            @PathVariable UUID id,
            @PathVariable UUID citacaoId
    ){
        return ResponseEntity.ok(livroService.removerCitacao(id, citacaoId));
    }

}
