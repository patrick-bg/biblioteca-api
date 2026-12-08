import { Component, inject, OnInit } from '@angular/core';
import { AutorService } from '../autor-service';
import { Observable } from 'rxjs';
import { PageResult } from '../../common/pagination/page-result';
import { DetalhesAutor, StatusAutor } from '../dados-autor';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterModule } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Header } from '../../common/components/header/header';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';
import { Paginacao } from '../../common/components/paginacao/paginacao';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

interface FiltrosForm{
  nome: FormControl<string>;
  generoAutor: FormControl<string>;
  statusAutor: FormControl<StatusAutor | ''>;
  paisOrigem: FormControl<string>;
}

@Component({
  selector: 'app-listagem-autores',
  imports: [ Header, CommonModule, RouterLink, RouterModule, EnumLabelPipe, Paginacao, ReactiveFormsModule],
  templateUrl: './listagem-autores.html',
  styleUrl: './listagem-autores.scss',
})
export class ListagemAutores implements OnInit{

  service = inject(AutorService);
  router = inject(Router);
  toast = inject(ToastrService);
  listagem$! : Observable<PageResult<DetalhesAutor>>; 
  autores: DetalhesAutor[] = [];
  paginaAtual = 0;
  tamanhoPagina = 10;
  form!: FormGroup;

  ngOnInit(): void {
    this.form = new FormGroup<FiltrosForm>({
      nome: new FormControl<string>('', {nonNullable: true}),
      generoAutor: new FormControl<string>('', {nonNullable: true}),
      statusAutor: new FormControl<StatusAutor | ''>('', {nonNullable: true}),
      paisOrigem: new FormControl<string>('', {nonNullable: true})
    });

    this.listarAutores();
  }

  listarAutores(){
    const nome = this.form.get('nome')?.value;
    const statusAutor = this.form.get('statusAutor')?.value;
    const generoAutor = this.form.get('generoAutor')?.value;
    const paisOrigem = this.form.get('paisOrigem')?.value
    
    this.listagem$ = this.service.listarTodos({
      page: this.paginaAtual,
      size: this.tamanhoPagina,
      nome: nome || undefined,
      generoAutor: generoAutor || undefined,
      paisOrigem: paisOrigem || undefined,
      statusAutor: statusAutor || undefined
    });
  }

  aplicarFiltros(){
    this.paginaAtual = 0;
    this.listarAutores();
  }

  limparFiltros(){
    this.form.reset();
    this.aplicarFiltros();
  }

  deletar(id:string) : void{
    const confirmacao = confirm('Tem certeza que deseja excluir o autor?');

    if(confirmacao){
      this.service.deletar(id).subscribe({
        next: () => {
          this.toast.success('Autor excluído com sucesso.');
          this.listarAutores();
        },
        error: () => this.toast.error('Erro ao excluir o autor.')
      });
    }
  }

  navegar(pagina : number) {
    this.paginaAtual = pagina;
    this.listarAutores();
  }

  abrirDetalhes(id : string) : void{
    if(!id) return;
    this.router.navigate(['/paginas/detalhes-autor', id]);
  }

  calcularIdade(dataNascimento: string|Date, dataFalecimento?: string | Date ) : number {
    if(!dataNascimento){
      return 0;
    }

    const nascimento = dataNascimento instanceof Date ? dataNascimento : new Date(dataNascimento);
    let dataFim = new Date();

    if(dataFalecimento){
      dataFim = dataFalecimento instanceof Date ? dataFalecimento: new Date(dataFalecimento);
    }

    let idade = dataFim.getFullYear() - nascimento.getFullYear();
    const mes = dataFim.getMonth() - nascimento.getMonth();

    if(mes < 0 || (mes === 0 && dataFim.getDate() < nascimento.getDate())){
      idade--;
    }
    return idade;
  }

  prepararEdicao(idAutor : string){
    this.router.navigate(['/paginas/cadastro-autores'], {
      queryParams:{
        id: idAutor
      }
    });
  }

}
