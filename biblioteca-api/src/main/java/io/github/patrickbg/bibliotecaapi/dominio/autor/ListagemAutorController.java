package io.github.patrickbg.bibliotecaapi.dominio.autor;

import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.GeneroAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.PaisOrigemAutor;
import io.github.patrickbg.bibliotecaapi.dominio.autor.model.StatusAutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("autores")
public class ListagemAutorController {

    @Autowired
    private AutorService autorService;

    @GetMapping
    public Page<AutorDetalhes> listar(
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size,
            @RequestParam(value = "autor-genero", required = false) String generoAutor,
            @RequestParam(value = "pais-origem", required = false) String paisOrigem,
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "autor-status", required = false) String statusAutor
    ){
        var pageRequest = PageRequest.of(page, size);
        var generoAutorConvertido = parseGeneroAutor(generoAutor);
        var paisOrigemConvertido = parsePaisOrigem(paisOrigem);
        var statusAutorConvertido = parseStatusAutor(statusAutor);

        return autorService.listarAutores(
                pageRequest,
                generoAutorConvertido,
                paisOrigemConvertido,
                nome,
                statusAutorConvertido
        );
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar (@PathVariable UUID id){
        autorService.deletar(id);
    }

    private GeneroAutor parseGeneroAutor(String generoAutor) {
        if(generoAutor == null || generoAutor.isBlank()) {
            return null;
        }
        try {
            return GeneroAutor.valueOf(generoAutor);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parâmetro 'generoAutor' inválido");
        }
    }

    private PaisOrigemAutor parsePaisOrigem(String paisOrigem){
        if (paisOrigem == null || paisOrigem.isBlank()) {
            return null;
        }

        try {
            return PaisOrigemAutor.valueOf(paisOrigem);
        }catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parâmetro 'paisOrigem' inválido.");
        }
    }

    private StatusAutor parseStatusAutor(String statusAutor){
        if (statusAutor == null || statusAutor.isBlank()) {
            return null;
        }

        try {
            return StatusAutor.valueOf(statusAutor);
        }catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Parâmetro 'statusAutor' inválido.");
        }
    }
}
