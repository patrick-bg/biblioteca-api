package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaDetalhes;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaForm;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("sagas")
public class CadastroSagaController {

    @Autowired
    private SagaService sagaService;

    @PostMapping
    public ResponseEntity<SagaDetalhes> criar(
           @RequestBody @Valid SagaForm novaSaga){
        SagaDetalhes detalhes = sagaService.salvar(novaSaga);
        return ResponseEntity.status(HttpStatus.CREATED).body(detalhes);
    }

    @GetMapping("{id}")
    public ResponseEntity<SagaDetalhes> obterDetalhes(@PathVariable UUID id){
        var result =  sagaService.obterDetalhes(id);
        return ResponseEntity.ok(result);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> atualizar(@PathVariable UUID id, @RequestBody @Valid SagaForm sagaAtualizada){
        sagaService.atualizar(id, sagaAtualizada);
        return ResponseEntity.noContent().build();
    }
}
