import { StatusLivro } from "../livros/dados-livros";

export class DadosSagaForm{
    nome!: string;
    livrosPrevistos!: number;
    autorId?: string;
}

export class DetalhesSagas{
    id!: string;
    nome!: string;
    livrosPrevistos!: number | null;
    autorNome?: string;
    autorId?: string;
    livros?: LivroResumoSaga[];
    urlCapa?: string | null;
    statusLeitura?: 'NÃO INICIADA' | 'LENDO' | 'FINALIZADA';
    notaMedia?: number | null;
    livrosLidos?: number;
    livrosCadastrados?: number;
    totalPaginas?: number;
}

export class LivroResumoSaga{
    id!: string;
    titulo!: string;
    volumeSaga?: string;
    urlCapa!: string;
    status!: StatusLivro;
    paginasTotais!: number;
    nota!: number;
}

export class FiltroSaga{
    nome?: string;
    autorId?: string;
    page?: number;
    size?: number;
    autorNome?: string;
    livrosPrevistos?: number;
}

export class SagaListagemResumo{
    id?: string;
    nome?: string;
    urlCapa?: string | null;
    livrosPrevistos?: number | null;
    livrosCadastrados?: number;
    livrosLidos?: number;
    totalPaginas?: number;
    statusLeitura?: 'NÃO INICIADA' | 'LENDO' | 'FINALIZADA';
    notaMedia?: number | null;
    autorNome?: string | null;
    autorId?: string | null;
}