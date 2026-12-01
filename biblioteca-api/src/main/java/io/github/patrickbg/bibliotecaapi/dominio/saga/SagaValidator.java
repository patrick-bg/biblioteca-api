package io.github.patrickbg.bibliotecaapi.dominio.saga;

import io.github.patrickbg.bibliotecaapi.common.validation.CampoInvalido;
import io.github.patrickbg.bibliotecaapi.common.validation.ValidationResult;
import io.github.patrickbg.bibliotecaapi.dominio.saga.dto.SagaForm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SagaValidator {

    @Autowired
    private SagaRepository sagaRepository;

    public ValidationResult validarSaga(SagaForm form, UUID uuid){
        var result = ValidationResult.novo();

        if(form.nome() != null && form.nome().isBlank()){
            String nomeNormalizado = form.nome().trim();

            boolean nomeJaExiste = (uuid == null)
                    ? sagaRepository.existsByNomeIgnoreCase(nomeNormalizado)
                    : sagaRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, uuid);

            if(nomeJaExiste){
                result.add(new CampoInvalido("nome", "Já cadastrado"));
            }
        }

        return result;
    }
}
