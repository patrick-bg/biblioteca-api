import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LivroService } from '../livro-service';
import { ToastrService } from 'ngx-toastr';
import { BehaviorSubject, catchError, Observable, of, switchMap, tap } from 'rxjs';
import { DetalhesLivros } from '../dados-livros';
import { CommonModule } from '@angular/common';
import { Header } from '../../common/components/header/header';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-detalhes-livro',
  imports: [CommonModule, Header, RouterLink, EnumLabelPipe, ReactiveFormsModule],
  templateUrl: './detalhes-livro.html',
  styleUrl: './detalhes-livro.scss',
})
export class DetalhesLivro implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(LivroService);
  private toast = inject(ToastrService);

  private livroSubject = new BehaviorSubject<DetalhesLivros | null>(null);
  livro$ = this.livroSubject.asObservable();

  editandoResenha = false;

  formSessao = new FormGroup({
    dataLeitura: new FormControl<string>(this.hojeIso(), { nonNullable: true, validators: [Validators.required] }),
    paginaFinal: new FormControl<number | null>(null, { validators: [Validators.required, Validators.min(1)] }),
    comentario: new FormControl<string>(''),
  });

  // Formulário para resenha e avaliação final
  formResenha = new FormGroup({
    nota: new FormControl<number | null>(null, [Validators.min(0), Validators.max(5)]),
    lidoEm: new FormControl<string | null>(null),
    resenha: new FormControl<string | null>(null),
  });

  // Formulário para registro de citação
  formCitacao = new FormGroup({
    texto: new FormControl<string>('', {nonNullable: true, validators: Validators.required}),
    pagina: new FormControl<number | null>(null, [Validators.min(1)]),
  });

  ngOnInit(): void {
    this.route.paramMap
      .pipe(
        switchMap((params) => {
          const id = params.get('id');
          if (!id) {
            this.router.navigate(['/paginas/dashboard']);
            return of(null);
          }
          return this.service.obterPorId(id).pipe(
            catchError(() => {
              this.toast.error('Erro ao carregar os detalhes do livro.');
              this.router.navigate(['/paginas/dashboard']);
              return of(null);
            })
          );
        }),
        tap((livro) => {
          if (livro) {
            this.atualizarEstadoLivro(livro);
          }
        })
      )
      .subscribe();
  }

  private atualizarEstadoLivro(livro: DetalhesLivros): void {
    this.livroSubject.next(livro);

    // Preenche o formulário de resenha com os dados atuais do livro
    this.formResenha.patchValue({
      nota: livro.nota ?? null,
      lidoEm: livro.lidoEm ?? null,
      resenha: livro.resenha ?? null,
    });

    // Sugere a próxima página no input da nova sessão
    this.formSessao.patchValue({
      dataLeitura: this.hojeIso(),
      paginaFinal: null,
      comentario: '',
    });
  }

  registrarSessao(livro: DetalhesLivros): void {
    if (this.formSessao.invalid) {
      this.formSessao.markAllAsTouched();
      return;
    }

    const { dataLeitura, paginaFinal, comentario } = this.formSessao.getRawValue();

    this.service
      .registrarSessao(livro.id, {
        dataLeitura,
        paginaFinal: paginaFinal!,
        comentario: comentario?.trim() ? comentario.trim() : null,
      })
      .subscribe({
        next: (livroAtualizado) => {
          this.toast.success('Sessão de leitura registrada!');
          this.atualizarEstadoLivro(livroAtualizado);
        },
        error: (err) => {
          const msg = err?.error?.erros?.[0]?.mensagem || err?.error?.mensagem || 'Erro ao registrar sessão.';
          this.toast.error(msg);
        },
      });
  }

  salvarResenha(livro: DetalhesLivros): void {
    if (this.formResenha.invalid) {
      this.formResenha.markAllAsTouched();
      return;
    }

    const dados = this.formResenha.getRawValue();

    this.service.salvarResenha(livro.id, dados).subscribe({
      next: (livroAtualizado) => {
        this.toast.success('Resenha salva com sucesso!');
        this.editandoResenha = false;
        this.atualizarEstadoLivro(livroAtualizado);
      },
      error: () => this.toast.error('Erro ao salvar a resenha.'),
    });
  }

  irParaEdicao(id: string): void {
    this.router.navigate(['/paginas/cadastro-livros'], {
      queryParams: { id },
    });
  }

  calcularProgresso(lidas?: number | null, totais?: number | null): number {
    if (!totais || totais <= 0 || !lidas) return 0;
    return Math.min(100, Math.round((lidas / totais) * 100));
  }

  private hojeIso(): string {
    return new Date().toISOString().split('T')[0];
  }

  abrirDetalhesAutor(id : string) : void{
    if(!id) return;
    this.router.navigate(['/paginas/detalhes-autor', id]);
  }

  abrirDetalhesSaga(idSaga: string | undefined | null): void {
    this.router.navigate(['/paginas/detalhes-saga', idSaga]);
  }

  adicionarCitacao(livro : DetalhesLivros) : void {
    if(this.formCitacao.invalid){
      this.formCitacao.markAllAsTouched();
      return;
    }

    const {texto, pagina} = this.formCitacao.getRawValue();
    this.service.adicionarCitacao(livro.id, {texto: texto.trim(), pagina}).subscribe({
      next: (atualizado) => {
        this.toast.success('Citação salva!');
        this.formCitacao.reset({texto : '', pagina : null});
        this.atualizarEstadoLivro(atualizado);
      },
      error: (err) => {
          const msg = err?.error?.erros?.[0]?.mensagem || 'Erro ao salvar citação.';
          this.toast.error(msg);
      },
    });
  }

  removerCitacao(livro : DetalhesLivros, citacaoId: string) : void {
    this.service.removerCitacao(livro.id, citacaoId).subscribe({
      next: (atualizado) => {
        this.toast.success('Citação removida');
        this.atualizarEstadoLivro(atualizado);
      },
      error : () => this.toast.error('Erro ao remover a citação.'),
    });
  }
}
