package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.dominio.autor.AutorService;
import io.github.patrickbg.bibliotecaapi.dominio.autor.dto.AutorDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaDetalhes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("sagas")
public class ListagemSagaController {

    @Autowired
    private SagaService sagaService;

    @Autowired
    private AutorService autorService;

    @GetMapping
    public Page<SagaDetalhes> listar(
            @RequestParam(value = "page", required = false, defaultValue = "0") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10")int size,
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "livros-previstos", required = false) Integer livrosPrevistos,
            @RequestParam(value = "autor-id", required = false) UUID autorId
    ){
        var pageRequest = PageRequest.of(page, size);

        return sagaService.listar(
                pageRequest,
                nome,
                livrosPrevistos,
                autorId
        );
    }

    @GetMapping("autores-listagem")
    public List<AutorDetalhes> listarTodosAutores(){
        return  autorService.listaAutores();
    }

    @GetMapping("autores-cadastro-livro")
    public List<AutorDetalhes> listarAutores(){
        return autorService.listaAutores();
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable UUID id){
        sagaService.deletar(id);
    }
}
