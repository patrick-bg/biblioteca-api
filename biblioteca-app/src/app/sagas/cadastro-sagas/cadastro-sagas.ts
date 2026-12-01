import { Component, inject, OnInit } from '@angular/core';
import { Header } from '../../common/components/header/header';
import { ReactiveFormsModule, FormControl, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { ActivatedRoute } from '@angular/router';
import { SagaService } from '../saga-service';
import { DadosSagaForm } from '../dados-sagas';

interface CadastroSagaForm{
  nome: FormControl<string>;
  livrosPrevistos: FormControl<number>;
  autorId: FormControl<string>;
}

@Component({
  selector: 'app-cadastro-sagas',
  imports: [Header, ReactiveFormsModule],
  templateUrl: './cadastro-sagas.html',
  styleUrl: './cadastro-sagas.scss',
})
export class CadastroSagas implements OnInit {

  form!: FormGroup<CadastroSagaForm>;
  toast = inject(ToastrService);
  rotaAtiva = inject (ActivatedRoute);
  service = inject(SagaService);
  idSagaEdicao?: string | null;

  ngOnInit(): void {
    this.form = new FormGroup<CadastroSagaForm>({
      nome: new FormControl<string>('', {nonNullable: true, validators: Validators.required}),
      livrosPrevistos: new FormControl<number>(1, {nonNullable: true, validators:Validators.required}),
      autorId: new FormControl<string>('', {nonNullable:true})
    });
    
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
  }
}
