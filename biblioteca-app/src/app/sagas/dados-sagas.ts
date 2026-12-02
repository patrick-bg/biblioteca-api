import { StatusLivro } from "../livros/dados-livros";

export class DadosSagaForm{
    nome!: string;
    livrosPrevistos!: number;
    autorId?: string;
}

export class DetalhesSagas{
    id!: string;
    nome!: string;
    livrosPrevistos!: number;
    autorNome?: string;
    autorId?: string;
    livros?: LivroResumoSaga[];
}

export class LivroResumoSaga{
    id!: string;
    titulo!: string;
    volumeSaga?: string;
    urlCapa!: string;
    status!: StatusLivro;
}

export class FiltroSaga{
    nome?: string;
    autorId?: string;
    page?: number;
    size?: number;
    autorNome?: string;
    livrosPrevistos?: number;
}