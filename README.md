# 📚 Sistema de Gerenciamento de Biblioteca Pessoal

Aplicação **Full Stack** desenvolvida para catalogar, organizar e acompanhar hábitos de leitura de uma biblioteca pessoal. O sistema permite gerenciar livros, autores e sagas, registrar o progresso diário através de sessões de leitura, salvar citações favoritas, escrever resenhas e analisar hábitos em painéis dedicados de visão geral e estatísticas.

---

## ✨ Funcionalidades Principais

* **Dashboard (Visão Geral):**
  * Filtro dinâmico por ano de referência.
  * Indicadores principais (leituras em andamento, livros concluídos no ano, páginas lidas, média de avaliações, valor total investido e resumo de sagas).
  * Vitrines visuais de *Leituras Atuais*, *Finalizados no Ano*, *Favoritos (Nota 5)* e *Fila de Leitura (Backlog)*.
* **Estatísticas & Rankings:**
  * Gráficos comparativos anuais e históricos por gênero literário, gênero e país de origem do autor, formato, idioma, editoras, anos de publicação, evolução de sagas e ranking de autores.
* **Gerenciamento de Livros & Diário de Leitura:**
  * Cadastro, edição, listagem com filtros dinâmicos e paginação.
  * Tela de detalhes do livro com barra de progresso em tempo real e histórico cronológico de sessões de leitura (data, intervalo de páginas e anotações).
  * Espaço dedicado para avaliações (0 a 5 estrelas), resenhas completas e cadastro de **citações favoritas** com indicação de página.
* **Gestão de Autores e Sagas:**
  * Página de detalhes do autor com dados biográficos, cálculo automático de idade, vitrine de obras cadastradas e **destaque aleatório de citações** extraídas dos seus livros.
  * Agrupamento de livros por saga e ordem de volume, com cálculo automático de percentual de conclusão da série.
* **Experiência de Uso (UI/UX):**
  * Navegação cruzada completa entre livros, autores e sagas.
  * Suporte a alternância de tema (**Dark Mode** e **Light Mode**) e layout responsivo.

---

## 🛠️ Tecnologias Utilizadas

### Backend
* **Java 21+** & **Spring Boot**
* **Spring Data JPA** (Specifications para filtros dinâmicos, Pageable e queries JPQL/SQL nativas)
* **Bean Validation** (validação de regras de negócio e integridade de dados)
* **MapStruct** & **Java Records** (mapeamento limpo entre entidades e DTOs)
* **Banco de Dados Relacional** (PostgreSQL / SQL)

### Frontend
* **Angular** (Standalone Components e Control Flow `@if` / `@for`)
* **TypeScript**
* **Reactive Forms** & **RxJS**
* **SCSS / CSS Variables** (estilização modular e temas dinâmicos)

---

## 🏗️ Arquitetura e Organização

* **Backend (API REST):**
  * `controller`: Exposição dos endpoints RESTful (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).
  * `service`: Regras de negócio (cálculo de progresso, conclusão automática de leitura, validações de unicidade e agregações analíticas).
  * `repository`: Consultas otimizadas e projeções diretas para DTOs.
  * `mapper` & `dto`: Isolamento da camada de persistência utilizando `Java Records`.
* **Frontend (SPA):**
  * Organização modular por domínio (`dashboard`, `livros`, `sagas`, `autores`) e componentes compartilhados reutilizáveis (`header`, `paginacao`, pipes de formatação).

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
* Java JDK 21+
* Maven
* Node.js (v20+) e Angular CLI
* Banco de dados PostgreSQL (ou configurado no `application.yml` / `application.properties`)

### 1. Executando o Backend
```bash
# Clone o repositório
git clone https://github.com

# Acesse a pasta do backend
cd backend

# Configure as credenciais do banco de dados no application.properties / application.yml
# Execute a aplicação
./mvnw spring-boot:run
```
A API estará disponível em `http://localhost:8080`.

### 2. Executando o Frontend
```bash
# Acesse a pasta do frontend
cd frontend

# Instale as dependências
npm install

# Inicie o servidor de desenvolvimento
ng serve
```
Acesse a aplicação no navegador em `http://localhost:4200`.

---

## 📌 Endpoints Principais da API

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/dashboard` | Retorna métricas gerais, vitrines e dados estatísticos por ano |
| `GET` / `POST` | `/livros` | Lista livros paginados/filtrados ou cadastra um novo |
| `GET` / `PUT` | `/livros/{id}` | Obtém detalhes completos ou atualiza um livro |
| `POST` | `/livros/{id}/sessoes` | Registra uma nova sessão de leitura no histórico |
| `PATCH` | `/livros/{id}/resenha` | Salva ou atualiza a resenha e nota do livro |
| `POST` / `DELETE` | `/livros/{id}/citacoes` | Adiciona ou remove citações favoritas do livro |
| `GET` / `POST` | `/sagas` | Gerencia sagas, progresso e volumes vinculados |
| `GET` / `POST` | `/autores` | Gerencia autores, obras vinculadas e citações |

---

## 👨‍💻 Autor

Desenvolvido por **Patrick de Paula Borges** — [LinkedIn](www.linkedin.com/in/patrick-de-paula-borges-630088273) | [GitHub](https://github.com/patrick-bg)
