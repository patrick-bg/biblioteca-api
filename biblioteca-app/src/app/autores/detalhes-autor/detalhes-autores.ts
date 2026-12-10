import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { Header } from '../../common/components/header/header';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';
import { AutorService } from '../autor-service';
import { ToastrService } from 'ngx-toastr';
import { catchError, Observable, of, switchMap, tap } from 'rxjs';
import { CitacaoResumo, DetalhesAutor, LivroResumoAutor } from '../dados-autor';

@Component({
  selector: 'app-detalhes-autor',
  imports: [CommonModule, Header, RouterLink, EnumLabelPipe],
  templateUrl: './detalhes-autores.html',
  styleUrl: './detalhes-autores.scss',
})
export class DetalhesAutores implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(AutorService);
  private toast = inject(ToastrService);
  citacaoAtual : CitacaoResumo | null = null;
  autor$!: Observable<DetalhesAutor | null>;

  ngOnInit(): void {
    this.autor$ = this.route.paramMap.pipe(
      switchMap((params) => {
        const id = params.get('id');
        if(!id){
          this.router.navigate(['/paginas/listagem-autores']);
          return of(null);
        }
        return this.service.obterPorId(id).pipe(
          catchError(() => {
            this.toast.error('Erro ao carregar os detalhes do autor.');
            this.router.navigate(['/paginas/listagem-autores']);
            return of(null);
          })
        );
      }),
      tap((autor) => this.sortearCitacao(autor?.citacoes))
    );
  }

  irParaEdicao(id : string) : void {
    this.router.navigate(['/paginas/cadastro-autor'] , {
      queryParams: { id },
    });
  }

  abrirDetalhesLivro(idLivro : string) : void {
    this.router.navigate(['/paginas/detalhes-livro', idLivro]);
  }

  contarLidos(livros?: LivroResumoAutor[] | null): number{
    return livros?.filter((l) => l.status === 'LIDO').length ?? 0;
  }

  somarPaginas(livros? : LivroResumoAutor[] | null) : number {
    return livros?.reduce((acc, l) => acc + (l.paginasTotais || 0), 0) ?? 0;
  }

  calcularNotaMedia(livros? : LivroResumoAutor[] | null) : number | null{
    const avaliados = livros?.filter((l) => l.nota !== null && l.nota !== undefined) ?? [];
    if(avaliados.length === 0) return null;
    const soma = avaliados.reduce((acc, l) => acc + Number(l.nota), 0);
    return soma / avaliados.length;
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

  sortearCitacao(citacoes? : CitacaoResumo[] | null) : void {
    if(!citacoes || citacoes.length === 0) {
      this.citacaoAtual = null;
      return;
    }

    if(citacoes.length === 1) {
      this.citacaoAtual = citacoes[0];
      return;
    }

    // Lógica para evitar repetições, caso houver mais de uma citação
    const opcoes = citacoes.filter((c) => c.id !== this.citacaoAtual?.id);
    const indice = Math.floor(Math.random() * opcoes.length);
    this.citacaoAtual = opcoes[indice];
  }


}
