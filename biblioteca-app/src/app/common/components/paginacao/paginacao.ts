import { Component, computed, input, output } from "@angular/core";
import { PageResult } from "../../pagination/page-result";

@Component({
  selector: 'app-paginacao',
  standalone: true,
  templateUrl: './paginacao.html',
  styleUrl: './paginacao.scss',
})
export class Paginacao {
  listagem = input.required<PageResult<any>>();
  mudarPagina = output<number>();

  registroInicial = computed(() => {
    const p = this.listagem();
    if (!p || p.totalElements === 0) return 0;
    return p.number * p.size + 1;
  });

  registroFinal = computed(() => {
    const p = this.listagem();
    if (!p || p.totalElements === 0) return 0;
    return Math.min((p.number + 1) * p.size, p.totalElements);
  });

  paginasVisiveis = computed<(number | string)[]>(() => {
    const p = this.listagem();
    const total = p?.totalPages ?? 0;
    const atual = p?.number ?? 0;

    if (total <= 7) {
      return Array.from({ length: total }, (_, i) => i);
    }

    const paginas: (number | string)[] = [];
    const delta = 1;

    const inicio = Math.max(1, atual - delta);
    const fim = Math.min(total - 2, atual + delta);

    paginas.push(0);

    if (inicio > 1) {
      paginas.push('...');
    }

    for (let i = inicio; i <= fim; i++) {
      paginas.push(i);
    }

    if (fim < total - 2) {
      paginas.push('...');
    }

    paginas.push(total - 1);

    return paginas;
  });

  navegar(pagina: number | string): void {
    if (typeof pagina === 'number' && pagina !== this.listagem().number) {
      this.mudarPagina.emit(pagina);
    }
  }

  navegarAnterior(): void {
    const p = this.listagem();
    if (!p.first) {
      this.mudarPagina.emit(p.number - 1);
    }
  }

  navegarProximo(): void {
    const p = this.listagem();
    if (!p.last) {
      this.mudarPagina.emit(p.number + 1);
    }
  }
}