import { Routes } from '@angular/router';
import { Template } from './template/template';
import { CadastroAutor } from './autores/cadastro-autor/cadastro-autor';
import { ListagemAutores } from './autores/listagem-autores/listagem-autores';
import { CadastroLivro } from './livros/cadastro-livro/cadastro-livro';
import { ListagemLivros } from './livros/listagem-livros/listagem-livros';
import { DashboardPage } from './dashboard/dashboard-page/dashboard-page';
import { Login } from './auth/login/login';
import { authGuard } from './auth/auth-guard';
import { ListagemSagas } from './sagas/listagem-sagas/listagem-sagas';
import { CadastroSagas } from './sagas/cadastro-sagas/cadastro-sagas';

export const routes: Routes = [
    {
        path: 'login',
        component: Login
    },
    {
        path: '',
        redirectTo: 'login',
        pathMatch: 'full'
    },
    {
        path: 'paginas',
        component: Template,
        canActivate:[authGuard],
        children: [
            {
                path: '',
                redirectTo: 'dashboard',
                pathMatch: 'full'
            },
            {
                path: 'dashboard',
                component: DashboardPage
            },
            {
                path: 'estatisticas',
                loadComponent: () =>
                    import('./dashboard/estatisticas-page/estatisticas-page').then((m) => m.EstatisticasPage),
            },
            {
                path: 'cadastro-autores',
                component: CadastroAutor
            },
            {
                path: 'listagem-autores',
                component: ListagemAutores
            },
            {
                path: 'detalhes-autor/:id',
                loadComponent: () =>
                    import('./autores/detalhes-autor/detalhes-autores').then((m) => m.DetalhesAutores),
            },
            {
                path: 'cadastro-livros',
                component: CadastroLivro
            },
            {
                path: 'listagem-livros',
                component: ListagemLivros
            },
            {
                path: 'detalhes-livro/:id',
                loadComponent: () =>
                    import('./livros/detalhes-livro/detalhes-livro').then((m) => m.DetalhesLivro),
            },
            {
                path: 'cadastro-sagas',
                component: CadastroSagas
            },
            {
                path: 'listagem-sagas',
                component: ListagemSagas
            },
            {
                path: 'detalhes-saga/:id',
                loadComponent: () =>
                    import('./sagas/detalhes-saga/detalhes-saga').then((m) => m.DetalhesSaga),
            }
        ]
    }
];
