import { StatusLivro } from "../livros/dados-livros";

export type StatusAutor = 'VIVO' | 'FALECIDO' ;

export class DadosAutorForm{
    nome!: string;
    statusAutor!: string;
    dataNascimento!: string;
    dataFalecimento?: Date;
    generoAutor!: string;
    paisOrigem!: string;
    foto!: string;
}

export class DetalhesAutor{
    id!: string;
    nome!: string;
    statusAutor!: string;
    dataNascimento!: Date;
    dataFalecimento?: Date;
    generoAutor!: string;
    paisOrigem!: string;
    foto!: string;
    livros?: LivroResumoAutor[];
    citacoes?: CitacaoResumo[];
}

export class FiltroAutor{
    nome?: string;
    generoAutor?: string;
    statusAutor?: StatusAutor;
    paisOrigem?: string;
    page?: number;
    size?: number;
}

export class LivroResumoAutor{
    id!: string;
    titulo!: string;
    urlCapa!: string;
    status!: StatusLivro;
    paginasTotais!: number;
    nota!: number;
}

export interface CitacaoResumo{
    id: string;
    texto: string;
    pagina?: number | null;
    livroId: string;
    livroTitulo: string;
}