import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink, RouterModule } from '@angular/router';
import { Header } from '../../common/components/header/header';
import { SagaService } from '../saga-service';
import { ToastrService } from 'ngx-toastr';
import { Observable } from 'rxjs';
import { PageResult } from '../../common/pagination/page-result';
import { DetalhesSagas } from '../dados-sagas';
import { DetalhesAutor } from '../../autores/dados-autor';
import { DetalhesLivros } from '../../livros/dados-livros';
import { __values } from 'tslib';

interface FiltrosForm{
  autorId: FormControl<string>;
  nome: FormControl<string>;
  autorNome: FormControl<string>;
  livrosPrevistos: FormControl<number>;
}


@Component({
  selector: 'app-listagem-sagas',
  imports: [CommonModule, RouterLink,Header, RouterModule, ReactiveFormsModule],
  templateUrl: './listagem-sagas.html',
  styleUrl: './listagem-sagas.scss',
})
export class ListagemSagas implements OnInit{

  service = inject(SagaService);
  toast = inject(ToastrService);
  router = inject(Router);

  listagem$!: Observable<PageResult<DetalhesSagas>>;
  autores: DetalhesAutor[] = [];
  livros: DetalhesLivros[] = [];
  sagas: DetalhesSagas[] = [];
  paginaAtual = 0;
  tamanhoPagina = 10;
  form!: FormGroup;

  ngOnInit(): void {
    this.form = new FormGroup<FiltrosForm>({
      autorId: new FormControl<string>('', {nonNullable: true}),
      nome: new FormControl<string>('',{nonNullable: true}),
      autorNome: new FormControl<string>('', {nonNullable: true}),
      livrosPrevistos: new FormControl<number>(1, {nonNullable: true})
    });

    this.listarAutores();
    this.listarSagas();
  }

  deletar(id : string) : void{
    const confirmacao = confirm('Tem certeza que deseja excluir a saga?');

    if(confirmacao){
      this.service.deletar(id).subscribe({
        next: () => {
          this.toast.success('Saga excluída com sucesso.');
          this.listarSagas();
        },
        error: () => this.toast.error('Erro ao excluir a saga.')
      });
    }
  }

  listarAutores(){
    this.service.listarAutores().subscribe({
      next: (resultado: DetalhesAutor[]) => {
        this.autores = resultado;
      },
      error: () => this.toast.error('Erro ao carregar os autores para filtro.')
    });
  }

  listarSagas(){
    const nome = this.form.get('nome')?.value;
    const autorId = this.form.get('autorId')?.value;
    const autorNome = this.form.get('autorNome')?.value;
    const livrosPrevistos = this.form.get('livrosPrevistos')?.value;

    this.listagem$ = this.service.listar({
      page: this.paginaAtual,
      size: this.tamanhoPagina,
      nome: nome || undefined,
      autorId: autorId || undefined,
      autorNome: autorNome || undefined,
      livrosPrevistos: livrosPrevistos || undefined
    });
  }

  aplicarFiltros(){
    console.log(this.form.value);
    this.paginaAtual = 0;
    this.listarSagas();
  }

  limparFiltros(){
    this.form.reset();
    this.aplicarFiltros();
  }

  prepararEdicao(idSagaEdicao : string){
    this.router.navigate(['/paginas/cadastro-sagas'],{
      queryParams: {
        idSaga: idSagaEdicao
      }
    });
  }

  navegar(pagina : number) : void {
    this.paginaAtual = pagina;
    this.listarSagas();
  }

  navegarProximo(listagem: PageResult<DetalhesSagas>): void{
    if(!listagem.last){
      this.navegar(listagem.number + 1);
    }
  }

  navegarAnterior(listagem : PageResult<DetalhesSagas>): void{
    if(!listagem.first){
      this.navegar(listagem.number - 1);
    }
  }

  paginas(totalPages : number) : number[]{
    return Array.from( {length : totalPages} , (__value, index) => index);
  }

  registroInicial(listagem: PageResult<DetalhesSagas>) : number{
    if(listagem.totalElements === 0){
      return 0;
    }
    return listagem.number * listagem.size + 1;
  }

  registroFinal(listagem: PageResult<DetalhesSagas>) : number{
    if(listagem.totalElements === 0){
      return 0;
    }
    return Math.min( (listagem.number + 1) * listagem.size, listagem.totalElements);
  }

}
