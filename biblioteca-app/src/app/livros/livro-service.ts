import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { DadosLivroForm, DetalhesLivros, FiltroLivro, LivroBuscaExterna } from './dados-livros';
import { Observable, Observer } from 'rxjs';
import { DetalhesAutor } from '../autores/dados-autor';
import { PageResult } from '../common/pagination/page-result';
import { SagaListagemResumo } from '../sagas/dados-sagas';

@Injectable({
  providedIn: 'root',
})
export class LivroService {
  http = inject(HttpClient);
  baseUrl = 'http://localhost:8080/livros'
  sagaUrl = 'http://localhost:8080/sagas'

  criar(dados: DadosLivroForm) : Observable<DetalhesLivros>{
    return this.http.post<DetalhesLivros>(this.baseUrl,dados);
  }

  listarAutores(): Observable<DetalhesAutor[]>{
    return this.http.get<DetalhesAutor[]>(`${this.baseUrl}/autores-listagem`)
  }

  deletar(id: string) : Observable<void>{
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  atualizar(id: string, dados:DadosLivroForm) : Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${id}`, dados);
  }

  obterPorId(id: string) : Observable<DetalhesLivros>{
    console.log('Obter por ID com sucesso!');
    return this.http.get<DetalhesLivros>(`${this.baseUrl}/${id}`);
  }

  listarSagas() : Observable<PageResult<SagaListagemResumo>>{
    const params = new HttpParams()
      .set('page', 0)
      .set('size', 100);

    return this.http.get<PageResult<SagaListagemResumo>>(this.sagaUrl, {params});
  }

  listrar(filtros: FiltroLivro): Observable<PageResult<DetalhesLivros>>{
    let params = new HttpParams();

    if(filtros.ano){
      params = params.set('ano', filtros.ano);
    }

    if(filtros.lidoEm){
      params = params.set('lido-em', filtros.lidoEm);
    }

    if(filtros.status){
      params = params.set('status', filtros.status);
    }

    if(filtros.autorId){
      params = params.set('autor-id', filtros.autorId);
    }

    if(filtros.genero){
      params = params.set('genero', filtros.genero);
    }

    if(filtros.idioma){
      params = params.set('idioma', filtros.idioma);
    }

    if(filtros.titulo){
      params = params.set('titulo', filtros.titulo);
    }
    
    if(filtros.autorGenero){
      params = params.set('autor-genero', filtros.autorGenero);
    }

    if(filtros.paisOrigemAutor){
      params = params.set('pais-origem', filtros.paisOrigemAutor);
    }    

    if(filtros.editora){
      params = params.set('editora', filtros.editora);
    }

    let page = filtros.page ?? 0;
    let size = filtros.size ?? 10;

    params = params.set('page', page).set('size',size);

    return this.http.get<PageResult<DetalhesLivros>>(this.baseUrl, {params});
  }

  atualizarProgresso(id: string, dados: {
    paginasLidas: number;
    status?: string;
    nota?: number | null;
    lidoEm?: string | null;
    resenha?: string | null;
  }) : Observable<DetalhesLivros>{
    return this.http.patch<DetalhesLivros>(`${this.baseUrl}/${id}/progresso`, dados);
  }

  buscarPorIsbnExterno(isbn : string): Observable<LivroBuscaExterna>{
    return this.http.get<LivroBuscaExterna>(`${this.baseUrl}/buscar`, {params:{isbn}});
  }

  buscarPorTituloExterno(titulo: string): Observable<LivroBuscaExterna[]> {
  return this.http.get<LivroBuscaExterna[]>(`${this.baseUrl}/buscar/titulo`, {
    params: { titulo }
  });
  
}
 registrarSessao(
    livroId: string,
    dados: { dataLeitura: string; paginaFinal: number; comentario: string | null }
  ): Observable<DetalhesLivros> {
    return this.http.post<DetalhesLivros>(`${this.baseUrl}/${livroId}/sessoes`, dados);
  }

  salvarResenha(
    livroId: string,
    dados: { nota: number | null; lidoEm: string | null; resenha: string | null }
  ): Observable<DetalhesLivros> {
    return this.http.patch<DetalhesLivros>(`${this.baseUrl}/${livroId}/resenha`, dados);
  }

  adicionarCitacao( 
    livroId : string, 
    dados : {texto : string, pagina : number | null} ) : Observable<DetalhesLivros> {
      return this.http.post<DetalhesLivros>(`${this.baseUrl}/${livroId}/citacoes`, dados);
    }

  removerCitacao( livroId : string, citacaoId : string ) : Observable<DetalhesLivros> {
    return this.http.delete<DetalhesLivros>(`${this.baseUrl}/${livroId}/citacoes/${citacaoId}`);
  }
}
