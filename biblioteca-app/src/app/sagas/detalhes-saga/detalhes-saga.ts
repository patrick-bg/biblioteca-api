import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SagaService } from '../saga-service';
import { ToastrService } from 'ngx-toastr';
import { catchError, Observable, of, switchMap } from 'rxjs';
import { DetalhesSagas, LivroResumoSaga } from '../dados-sagas';
import { CommonModule } from '@angular/common';
import { Header } from '../../common/components/header/header';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';

@Component({
  selector: 'app-detalhes-saga',
  imports: [CommonModule, Header, RouterLink, EnumLabelPipe],
  templateUrl: './detalhes-saga.html',
  styleUrl: './detalhes-saga.scss',
})
export class DetalhesSaga implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(SagaService);
  private toast = inject(ToastrService);

  saga$!: Observable<DetalhesSagas | null>;

  ngOnInit(): void {
    this.saga$ = this.route.paramMap.pipe(
      switchMap((params) => {
        const id = params.get('id');
        if (!id) {
          this.router.navigate(['/paginas/listagem-sagas']);
          return of(null);
        }
        return this.service.obterPorId(id).pipe(
          catchError(() => {
            this.toast.error('Erro ao carregar os detalhes da saga.');
            this.router.navigate(['/paginas/listagem-sagas']);
            return of(null);
          })
        );
      })
    );
  }

  irParaEdicao(id: string): void {
    this.router.navigate(['/paginas/cadastro-sagas'], {
      queryParams: { id },
    });
  }

  abrirDetalhesLivro(idLivro: string): void {
    this.router.navigate(['/paginas/detalhes-livro', idLivro]);
  }

  contarLidos(livros?: LivroResumoSaga[] | null): number {
    return livros?.filter((l) => l.status === 'LIDO').length ?? 0;
  }

  calcularPercentual(saga: DetalhesSagas): number {
    const lidos = this.contarLidos(saga.livros);
    const meta = saga.livrosPrevistos || saga.livros?.length || 0;
    if (meta <= 0) return 0;
    return Math.min(100, Math.round((lidos / meta) * 100));
  }

  somarPaginas(livros?: LivroResumoSaga[] | null): number {
    return livros?.reduce((acc, l) => acc + (l.paginasTotais || 0), 0) ?? 0;
  }

  calcularNotaMedia(livros?: LivroResumoSaga[] | null): number | null {
    const avaliados = livros?.filter((l) => l.nota !== null && l.nota !== undefined) ?? [];
    if (avaliados.length === 0) return null;
    const soma = avaliados.reduce((acc, l) => acc + Number(l.nota), 0);
    return soma / avaliados.length;
  }

  obterCapaPrincipal(livros?: LivroResumoSaga[] | null): string {
    const comCapa = livros?.find((l) => !!l.urlCapa);
    return comCapa?.urlCapa || 'assets/capa-padrao.png';
  }

  abrirDetalhesAutor(id : string | undefined) : void{
    if(!id) return;
    this.router.navigate(['/paginas/detalhes-autor', id]);
  }

}
