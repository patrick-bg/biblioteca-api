import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { DadosSagaForm, DetalhesSagas } from './dados-sagas';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class SagaService {
  http = inject(HttpClient);
  baseUrl = 'http://localhost:8080/sagas';

  criar(dados : DadosSagaForm) : Observable<DetalhesSagas>{
    return this.http.post<DetalhesSagas>(this.baseUrl,dados);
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
}
