export class ResumoLeituras{
    totalLivrosEstante!: number;
    backlog!: number;
    lendo!: number;
    lidos!: number;
    lidosTotais!: number;
    paginasLidasNoAno!: number;
    paginasLidasTotais!: number;
    mediaNotaNoAno!: number;
    mediaNotaTotal!: number;
    valorTotalInvestido!: number;
}

export class LivroResumoCard {
    id!: string;
    titulo!: string;
    urlCapa!: string | null;
    editora!: string;
    nota!: number | null;
    paginasLidas!: number;
    paginasTotais!: number;
    status!: string;
}


export class AutorRankingResumo{
    autorId!: string;
    nome!: string;
    livrosLidos!: number;
}

export class ContagemResumo<T>{
    categoria!: T;
    quantidade!: number;
}

export class LidosGeneroResumo{
    genero!: string;
    lidos!: number;
}

export class AnoResumo{
    ano!: number;
    quantidade!: number;
}

export class EditoraResumo{
    editora!: string;
    quantidade!: number;
}

export class Dashboard{
    ano!: number;
    resumo!: ResumoLeituras;
    leiturasAtuais!: LivroResumoCard[];
    leiturasFinalizadasNoAno!: LivroResumoCard[];
    livrosNotaCinco!: LivroResumoCard[];
    livrosBacklog!: LivroResumoCard[];
    lidosPorGeneroNoAno!: LidosGeneroResumo[];
    autoresMaisLidosNoAno!: AutorRankingResumo[];
    autoresNaEstante!: AutorRankingResumo[];
    estantePorGenero!: ContagemResumo<string>[];
    estantePorGeneroAutor!: ContagemResumo<string>[];
    estantePorFormato!: ContagemResumo<string>[];
    estantePorEditora!: EditoraResumo[];
    estantePorIdioma!: ContagemResumo<string>[];
    estantePorPaisAutor!: ContagemResumo<string>[];
    anosComLivrosPublicados!: AnoResumo[];
    anosComLivrosMaisLidos!: AnoResumo[];
}

export interface SagaProgresso {
  id: string;
  nome: string;
  autorNome: string;
  urlCapa: string | null;
  livrosCadastrados: number;
  livrosLidos: number;
  livrosPrevistos: number | null;
  totalPaginas: number;
  paginasLidas: number;
  percentualConcluido: number;
  notaMedia: number | null;
}

export interface AutorSagaResumo {
  autorId: string;
  autorNome: string;
  quantidadeSagas: number;
  livrosEmSagasLidos: number;
  totalPaginasEmSagas: number;
}

export interface DashboardSagasResponse {
  totalSagas: number;
  sagasFinalizadas: number;
  sagasEmAndamento: number;
  sagaMaisPaginas: SagaProgresso | null;
  sagaMelhorAvaliada: SagaProgresso | null;
  progressoSagas: SagaProgresso[];
  rankingAutoresSagas: AutorSagaResumo[];
}