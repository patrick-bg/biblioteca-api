import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LivroService } from '../livro-service';
import { ToastrService } from 'ngx-toastr';
import { catchError, Observable, of, switchMap } from 'rxjs';
import { DetalhesLivros } from '../dados-livros';
import { CommonModule } from '@angular/common';
import { Header } from '../../common/components/header/header';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';

@Component({
  selector: 'app-detalhes-livro',
  imports: [CommonModule, Header, RouterLink, EnumLabelPipe],
  templateUrl: './detalhes-livro.html',
  styleUrl: './detalhes-livro.scss',
})
export class DetalhesLivro implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(LivroService);
  private toast = inject(ToastrService);

  livro$!: Observable<DetalhesLivros | null>;

  ngOnInit(): void {
    this.livro$ = this.route.paramMap.pipe(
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
      })
    );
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
}
