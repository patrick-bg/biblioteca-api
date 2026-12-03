import { Component, inject, OnInit } from '@angular/core';
import { Header } from '../../common/components/header/header';
import { ReactiveFormsModule, FormControl, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { SagaService } from '../saga-service';
import { DadosSagaForm, DetalhesSagas } from '../dados-sagas';
import { forkJoin, Observable } from 'rxjs';
import { DetalhesAutor } from '../../autores/dados-autor';
import { ValidationErrorResponse } from '../../common/validation/validation-error-model';

interface CadastroSagaForm{
  nome: FormControl<string>;
  livrosPrevistos: FormControl<number>;
  autorId: FormControl<string | null>;
}

@Component({
  selector: 'app-cadastro-sagas',
  imports: [Header, ReactiveFormsModule, RouterLink],
  templateUrl: './cadastro-sagas.html',
  styleUrl: './cadastro-sagas.scss',
})
export class CadastroSagas implements OnInit {

  form!: FormGroup<CadastroSagaForm>;
  toast = inject(ToastrService);
  rotaAtiva = inject (ActivatedRoute);
  service = inject(SagaService);
  idSagaEdicao?: string | null;
  autoresDisponiveis: DetalhesAutor[] = [];

  ngOnInit(): void {
    this.form = new FormGroup<CadastroSagaForm>({
      nome: new FormControl<string>('', {nonNullable: true, validators: Validators.required}),
      livrosPrevistos: new FormControl<number>(1, {nonNullable: true, validators:Validators.required}),
      autorId: new FormControl<string | null>(null, {nonNullable:true})
    });
    this.inicializarDropDowns();
    this.carregarDadosParaEdicao();
  }

  carregarDadosParaEdicao(){
    this.idSagaEdicao = this.rotaAtiva.snapshot.queryParamMap.get('id');

    if(!this.idSagaEdicao){
      return;
    }

    this.service.obterPorId(this.idSagaEdicao).subscribe({
      next: (saga) => {
        this.form.patchValue({
          nome: saga.nome,
          livrosPrevistos: saga.livrosPrevistos ?? 1,
          autorId: saga.autorId
        });
      },
      error: () => this.toast.error('Erro ao carregar os dados do livro.')
    });
  }

  inicializarDropDowns(){
    forkJoin({
      autores: this.service.listarAutores()
    }).subscribe({
      next: (resultado) => {
        this.autoresDisponiveis = resultado.autores;
      },
      error: () => this.toast.error('Erro ao carregar autores.')
    })
  }

  isFormInvalid() : boolean{
    if(this.form.invalid){
      this.form.markAllAsTouched();
      this.toast.error('Erro de validação. Verifique os valores informados.');
      return true;
    }
    return false;
  }

  handleSubmit(){
    if(this.isFormInvalid()){
      console.log('Form Inválido.');
      return;
    }

    const dados = this.form.value as DadosSagaForm;
    const requisicao: Observable<DetalhesSagas | void> = this.idSagaEdicao ?
    this.service.atualizar(this.idSagaEdicao, dados) :
    this.service.criar(dados);

    requisicao.subscribe({
      next: () => {
        this.toast.success('Saga cadastrada com sucesso!');
        this.form.reset();
        this.idSagaEdicao = null;
      },
      error: (error) => this.onApiError(error)
    });
  }

  private aplicarErrosValidacao(error: ValidationErrorResponse){
    error.camposInvalidos.forEach( ci => {
      const control = this.form.get(ci.campo);
      if(control){
        control.setErrors({apiError: ci.erro});
        control.markAllAsTouched();
      }
    });
  }

  private onApiError(response: any) : void{
    if(response.status === 422){
      this.aplicarErrosValidacao(response.error);
      this.toast.error('Erro de validação. Verifique os valores informados.');
      return;
    }
    this.toast.error('Ocorreu um erro ao processar a requisição.');
    console.error(response.error);
  }


}
