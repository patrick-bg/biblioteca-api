import { Component, inject, OnInit } from '@angular/core';
import { Header } from '../../common/components/header/header';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EnumLabelPipe } from '../../common/components/enum-label.pipe';
import { RouterLink } from '@angular/router';
import { DashboardService } from '../dashboard-service';
import { BehaviorSubject, catchError, Observable, of, switchMap } from 'rxjs';
import { Dashboard, DashboardSagasResponse } from '../dados-dashboard';

@Component({
  selector: 'app-estatisticas-page',
  imports: [Header, CommonModule, FormsModule, EnumLabelPipe, RouterLink],
  templateUrl: './estatisticas-page.html',
  styleUrl: '../dashboard-page/dashboard-page.scss',
})
export class EstatisticasPage implements OnInit{
  service = inject(DashboardService);
  anoSelecionado: number = new Date().getFullYear();
  anosDisponiveis: number[] = [];
  erro: string | null = null;

  dashboard$!: Observable<Dashboard | null>;
  resumoSagas$!: Observable<DashboardSagasResponse | null>;
  anoSubject = new BehaviorSubject<number>(this.anoSelecionado);

  constructor() {
    const anoAtual = new Date().getFullYear();
    for (let i = 0; i <=11; i++){
      this.anosDisponiveis.push(anoAtual - i);
    }
  }

  ngOnInit(): void {
    this.dashboard$ = this.anoSubject.pipe(
      switchMap((ano) =>{
        this.erro = null;
        return this.service.obterDashboardPorAno(ano).pipe(
          catchError((err) => {
            this.erro = err.error?.erro || 'Erro ao carregar as estatísticas.';
            return of(null);
          })
        );
      })
    );

    this.resumoSagas$ = this.service.obterResumoSagas().pipe(
      catchError(() => of(null))
    );
  }

  aoMudarAno(novoAno : number): void {
    this.anoSelecionado = Number(novoAno);
    this.anoSubject.next(this.anoSelecionado);
  }

  percentual(valor : number, total : number) : number {
    if(!total) return 0;
    return Math.round((valor / total) * 100);
  }

  calcularPercentualBarra(
    quantidade : number,
    lista : {livrosLidos?: number; quantidade?: number; totalPaginasEmSagas?: number}[]
  ): number {
    if(!lista || lista.length === 0) return 0;
    const maximo = lista[0].livrosLidos ?? lista[0].quantidade ?? lista[0].totalPaginasEmSagas ?? 1;
    if(maximo === 0) return 0;
    return Math.round((quantidade / maximo) * 100);
  }

}
