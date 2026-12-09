import { Component, OnInit, inject} from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AutorService } from '../autor-service';
import { DadosAutorForm, DetalhesAutor, StatusAutor } from '../dados-autor';
import { ValidationErrorResponse } from '../../common/validation/validation-error-model';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { Observable } from 'rxjs';
import { Header } from '../../common/components/header/header';
import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

interface CadastroAutorForm{
  nome: FormControl<string>;
  statusAutor: FormControl<StatusAutor | ''>;
  dataNascimento: FormControl<string>;
  dataFalecimento: FormControl<string>;
  generoAutor: FormControl<string>;
  paisOrigem: FormControl<string>;
  foto: FormControl<string>;
}

@Component({
  selector: 'app-cadastro-autor',
  imports: [ Header, ReactiveFormsModule, CommonModule, RouterModule ],
  templateUrl: './cadastro-autor.html',
  styleUrl: './cadastro-autor.scss',
})
export class CadastroAutor implements OnInit {

  form!: FormGroup<CadastroAutorForm>;
  rotaAtiva = inject (ActivatedRoute);
  service = inject(AutorService);
  toast = inject(ToastrService);
  idAutorEdicao?: string | null;
  dataMaxima = new Date().toISOString().split('T')[0];

  ngOnInit(): void {
    this.form = new FormGroup<CadastroAutorForm>({
      nome: new FormControl<string>('', {nonNullable: true, validators: Validators.required }),
      statusAutor: new FormControl<StatusAutor | ''>('', {nonNullable: true, validators: Validators.required}),
      dataNascimento: new FormControl<string>('', {nonNullable: true, validators: [Validators.required, validarDataFutura] }),
      dataFalecimento: new FormControl<string>('', {nonNullable: true, validators: validarDataFutura}),
      generoAutor: new FormControl<string> ('', {nonNullable: true, validators: Validators.required}),
      paisOrigem: new FormControl<string>('', {nonNullable: true, validators: Validators.required}),
      foto: new FormControl<string>('', {nonNullable:true})
    },
    { validators: validarDatasAutor }
  );
    this.monitorarStatusAutor();
    this.carregarDadosParaEdicao();
  }

  private monitorarStatusAutor(): void {
  const statusControl = this.form.controls.statusAutor;
  const falecimentoControl = this.form.controls.dataFalecimento;

  statusControl.valueChanges.subscribe((status) => {
    if (status === 'FALECIDO') {
      falecimentoControl.enable();
      falecimentoControl.setValidators([Validators.required, validarDataFutura]);
    } else {
      falecimentoControl.reset('');
      falecimentoControl.clearValidators();
      falecimentoControl.disable();
    }

    falecimentoControl.updateValueAndValidity();
  });
}

  carregarDadosParaEdicao(){
    this.idAutorEdicao = this.rotaAtiva.snapshot.queryParamMap.get('id');

    if(!this.idAutorEdicao){
      return;
    }

    this.service.obterPorId(this.idAutorEdicao).subscribe({
      next: (autor) => {
        this.form.patchValue({
          nome: autor.nome,
          statusAutor: autor.statusAutor as "" | StatusAutor,
          dataNascimento: autor.dataNascimento ? new Date(autor.dataNascimento).toISOString().split('T')[0] : '',
          dataFalecimento: autor.dataFalecimento ? new Date(autor.dataFalecimento).toISOString().split('T')[0] : '',
          generoAutor: autor.generoAutor,
          paisOrigem: autor.paisOrigem,
          foto: autor.foto,
        });
      },
      error: () => this.toast.error('Erro ao carregar os dados do autor.')
    });
  }

  isFalecido() : boolean {
    return this.form.controls.statusAutor.value === 'FALECIDO';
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
      console.log('Form inválido');
      return;
    }
    const dadosAutor = this.form.value as DadosAutorForm;

    const requisicao : Observable<DetalhesAutor | void > = this.idAutorEdicao ?
      this.service.atualizar(this.idAutorEdicao,dadosAutor) : 
      this.service.criar(dadosAutor);
    
    requisicao.subscribe({
      next: (response) =>{
        this.toast.success('Autor cadastrado/atualizado com sucesso.');
        this.form.reset();
        this.idAutorEdicao = null;
      },
      error: (error) => this.onApiError(error)
    });
  }

  private aplicarErrosValidacao(error: ValidationErrorResponse){
    error.camposInvalidos.forEach( ci => {
      const control = this.form.get(ci.campo);
      if(control){
        control.setErrors({apiError: ci.erro});
        control.markAsTouched();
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

export const validarDatasAutor: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const nascimento = control.get('dataNascimento')?.value;
  const falecimento = control.get('dataFalecimento')?.value;

  if (nascimento && falecimento) {
    const dataNasc = new Date(nascimento);
    const dataFalec = new Date(falecimento);

    if (dataFalec < dataNasc) {
      return { falecimentoAnteriorNascimento: true };
    }
  }

  return null;
};

export const validarDataFutura: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const valor = control.value;
  if (!valor) return null;

  const hoje = new Date();
  const ano = hoje.getFullYear();
  const mes = String(hoje.getMonth() + 1).padStart(2, '0');
  const dia = String(hoje.getDate()).padStart(2, '0');
  const dataHojeStr = `${ano}-${mes}-${dia}`;

  if (valor > dataHojeStr) {
    return { dataFutura: true };
  }

  return null;
};

