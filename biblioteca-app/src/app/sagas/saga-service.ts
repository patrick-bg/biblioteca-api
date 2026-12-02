import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { DadosSagaForm, DetalhesSagas, FiltroSaga } from './dados-sagas';
import { Observable } from 'rxjs';
import { DetalhesAutor } from '../autores/dados-autor';
import { PageResult } from '../common/pagination/page-result';

@Injectable({
  providedIn: 'root',
})
export class SagaService {
  http = inject(HttpClient);
  baseUrl = 'http://localhost:8080/sagas';

  criar(dados : DadosSagaForm) : Observable<DetalhesSagas>{
    return this.http.post<DetalhesSagas>(this.baseUrl,dados);
  }

  listarAutores() : Observable<DetalhesAutor[]>{
    return this.http.get<DetalhesAutor[]>(`${this.baseUrl}/autores-listagem`);
  }

  deletar(id : string) : Observable<void>{
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  atualizar(id : string, dados : DadosSagaForm) : Observable<void>{
    return this.http.put<void>(`${this.baseUrl}/${id}`, dados);
  }

  obterPorId(id : string) : Observable<DetalhesSagas>{
    console.log('Obter por ID com sucesso!');
    return this.http.get<DetalhesSagas>(`${this.baseUrl}/${id}`);
  }

  listar( filtros: FiltroSaga) : Observable<PageResult<DetalhesSagas>>{
    let params = new HttpParams();

    if(filtros.autorId){
      params = params.set('autor-id', filtros.autorId);
    }

    if(filtros.nome){
      params = params.set('nome', filtros.nome);
    }

    let page = filtros.page ?? 0;
    let size = filtros.size ?? 10;

    params = params.set('page', page).set('size', size);

    return this.http.get<PageResult<DetalhesSagas>>(this.baseUrl,{params});
  }
}
