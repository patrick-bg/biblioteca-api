import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { DadosAutorForm, DetalhesAutor, FiltroAutor } from './dados-autor';
import { Observable } from 'rxjs';
import { PageResult } from '../common/pagination/page-result';

@Injectable({
  providedIn: 'root',
})
export class AutorService {
  http = inject(HttpClient);
  baseUrl = `http://localhost:8080/autores`;

  criar(dados: DadosAutorForm) : Observable<DetalhesAutor>{
    return this.http.post<DetalhesAutor>(this.baseUrl, dados);
  }

  listar(page: number=  0, size: number = 10) : Observable<PageResult<DetalhesAutor>>{
    const url = `${this.baseUrl}?page=${page}&size=${size}`;
    return this.http.get<PageResult<DetalhesAutor>>(url);
  }

  obterPorId(id: string) : Observable<DetalhesAutor>{
    console.log('Obter por ID com sucesso!');
    return this.http.get<DetalhesAutor>(`${this.baseUrl}/${id}`);
  }

  atualizar(id: string, dados: DadosAutorForm) : Observable<void>{
    return this.http.put<void>(`${this.baseUrl}/${id}`, dados);
  }

  deletar(id: string) : Observable<void>{
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  listarTodos(filtros : FiltroAutor) : Observable<PageResult<DetalhesAutor>>{
    let params = new HttpParams();

    if(filtros.nome){
      params = params.set('nome', filtros.nome);
    }

    if(filtros.generoAutor){
      params = params.set('autor-genero',filtros.generoAutor);
    }

    if(filtros.paisOrigem){
      params = params.set('pais-origem', filtros.paisOrigem);
    }

    if(filtros.statusAutor){
      params = params.set('autor-status', filtros.statusAutor);
    }

    let page = filtros.page ?? 0;
    let size = filtros.size ?? 10;

    params = params.set('page', page).set('size', size);

    return this.http.get<PageResult<DetalhesAutor>>(this.baseUrl, {params});
  }

}
