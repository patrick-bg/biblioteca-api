export type StatusLivro = 'LIDO' | 'LENDO' | 'BACKLOG' | 'RELEITURA' | 'ABANDONADO';

export class DadosLivroForm {
    titulo!: string;
    isbn!: string;
    genero!: string;
    preco!: string;
    autorId!: string;
    idioma!: string;
    formato!: string;
    editora!: string;
    dataPublicacao!: string;
    paginasTotais!: number;
    status!: StatusLivro;
    paginasLidas?: number | null;
    nota?: number | null;
    lidoEm?: string;
    urlCapa?: string | null;
    sagaId?: string | null;
    volumeSaga?: number | null;
}

export class DetalhesLivros{
    id!: string;
    titulo!: string;
    isbn!: string;
    genero!: string;
    preco!: string;
    autorId!: string;
    idioma!: string;
    formato!: string;
    editora!: string;
    dataPublicacao!: Date;
    paginasTotais!: number;
    status!: StatusLivro;
    paginasLidas?: number;
    nota?: number | null;
    lidoEm?: string;
    urlCapa?: string | null;
    autorNome?: string | null;
    sagaId?: string | null;
    sagaNome?: string | null;
    volumeSaga?: number | null;
    resenha?: string | null;
    sessoes?: SessaoLeituraResumo[];
    citacoes?: CitacaoResumo[];
}

export class FiltroLivro{
    genero?: string;
    titulo?: string;
    autorId?: string;
    idioma?: string;
    formato?: string;
    editora?: string;
    mes?: string;
    ano?: string;
    status?: StatusLivro;
    nota?: number;
    lidoEm?: string
    autorNome?: string;
    autorGenero?: string;
    paisOrigemAutor?: string;
    page?: number;
    size?: number;
}

export class LivroBuscaExterna{
    titulo?: string;
    isbn?: string;
    editora?: string;
    paginasTotais?: number;
    urlCapa?: string;
    autorNome?: string;
}

export interface SessaoLeituraResumo {
  id: string;
  dataLeitura: string;
  paginaInicial: number;
  paginaFinal: number;
  paginasLidasSessao: number;
  comentario?: string | null;
}

export interface CitacaoResumo{
    id: string;
    texto: string;
    pagina?: number | null;
    livroId: string;
    livroTitulo: string;
}