# SOS Patas — Backend (API REST)

API REST do sistema de gestão de animais SOS Patas.
Java 21 + Spring Boot 3.5 + Spring Data JPA + PostgreSQL (Supabase).

---

## 1. Como executar

### Variáveis de ambiente

| Variável | Obrigatória | Para que serve |
|---|---|---|
| `DB_URL` | sim | `jdbc:postgresql://<host>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | sim | usuário do banco |
| `DB_PASSWORD` | sim | senha do banco |
| `ADMIN_SENHA` | não | senha inicial do usuário `admin` (padrão `admin123`) |
| `CORS_ORIGINS` | não | endereços do frontend liberados (padrão `http://localhost:5173,http://127.0.0.1:5173`) |
| `VIACEP_URL` | não | URL-base da API de CEP (padrão `https://viacep.com.br/ws`) |

**No NetBeans:** botão direito no projeto → *Properties* → *Actions* → *Run project* → *Set Properties*:

```
Env.DB_URL=jdbc:postgresql://...
Env.DB_USERNAME=...
Env.DB_PASSWORD=...
```

Essas configurações ficam no `nbactions.xml`, que está no `.gitignore` (a senha não vai para o GitHub).

**Pelo terminal:**

```bash
export DB_URL=... DB_USERNAME=... DB_PASSWORD=...
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Ao iniciar, o `DataSeeder` cria/atualiza os perfis
**Administrador** e **Voluntário** e o usuário `admin`.

### Testes automatizados

```bash
./mvnw test
```

No NetBeans: botão direito no projeto → *Test*. Os testes não usam o banco (os repositories/services são mocks).

| Classe | O que testa |
|---|---|
| `AnimalControllerTest` | POST/GET/PUT/DELETE, paginação, ordenação inválida, validações (400), 404, 401 e 403 |
| `CepServiceTest` | consumo do ViaCEP com WebClient: sucesso, CEP inexistente, erro HTTP da API, falha de conexão, CEP inválido |
| `AdocaoServiceTest` | concluir adoção muda o animal para ADOTADO; não deixa adotar animal já adotado |

---

## 2. Login e permissões

A API usa **HTTP Basic**: o frontend manda login e senha no cabeçalho `Authorization` em todas as requisições.
No lugar do login dá para usar o **e-mail da pessoa** (sem diferenciar maiúsculas). Por isso o e-mail não pode se repetir:
cadastrar ou editar uma pessoa com um e-mail que já existe devolve 409. O administrador continua entrando com `admin`.
As únicas rotas liberadas sem login são `POST /api/auth/login` e `POST /api/auth/cadastro` ("Criar conta").

Cada endpoint exige uma permissão do perfil do usuário (`@PreAuthorize`). Perfis criados automaticamente:

| Funcionalidade | Administrador | Voluntário | Pessoa comum |
|---|---|---|---|
| Visualizar todos os animais e detalhes | ✔ | ✔ | ✘ |
| Visualizar só os animais disponíveis, com foto (`GET /api/animais/disponiveis`) | ✔ | ✔ | ✔ |
| Pedir adoção e acompanhar (`POST /api/adocoes/interesse`, `GET /api/adocoes/minhas`) | ✘ | ✘ | ✔ |
| Ver necessidades e orientações de doação | ✔ | ✘ | ✔ |
| Pedir para ser voluntário (`POST /api/solicitacoes-voluntario/minhas`) | ✘ | ✘ | ✔ |
| Visualizar suas solicitações (`/api/solicitacoes-voluntario/minhas`) | ✔ | ✔ | ✔ |
| Atualizar seus próprios dados (`PUT /api/pessoas/me`) | ✔ | ✔ | ✔ |
| Visualizar ocorrências | ✔ | ✔ | ✘ |
| Registrar atendimento de ocorrência (`POST /api/ocorrencias/{id}/atendimento`) | ✔ | ✔ | ✘ |
| Atualizar ocorrência atribuída a ele (status e descrição) | ✔ | ✔ | ✘ |
| Cadastrar/editar/excluir animais e enviar foto | ✔ | ✘ | ✘ |
| Adoções (abrir, aprovar, concluir) | ✔ | ✘ | ✘ |
| Gerenciar necessidades e orientações de doação | ✔ | ✘ | ✘ |
| Gerenciar usuários e perfis | ✔ | ✘ | ✘ |
| Aprovar voluntários | ✔ | ✘ | ✘ |
| Gerenciar doações | ✔ | ✘ | ✘ |
| Logs de auditoria | ✔ | ✘ | ✘ |

**Pessoa comum:** é quem cria a própria conta em `POST /api/auth/cadastro` (nome, CPF, e-mail, telefone e senha).
Ela entra com o **e-mail** (o login gravado é o CPF, que também funciona). Quando um pedido de voluntariado dela é aprovado, o perfil muda sozinho para **Voluntário**
(só quem é "Pessoa comum" muda; outros perfis, como Administrador, não são trocados).

**Pedido de adoção pela pessoa comum:** nasce com status `PENDENTE` e **sem responsável**. Quando alguém da equipe
edita o pedido (`PUT /api/adocoes/{id}`), quem editou vira o responsável. Para isso a coluna `responsavel_id`
precisa aceitar vazio: o `DataSeeder` faz esse ajuste sozinho quando o backend sobe (o mesmo comando está em
[`sql/pessoa_comum.sql`](sql/pessoa_comum.sql), se preferir rodar à mão no Supabase).

Quando uma solicitação de voluntariado é aprovada, o sistema cria o login do voluntário:
**login = CPF da pessoa**, **senha = `voluntario123`**. O voluntário deve trocar essa senha em `PUT /api/usuarios/me/senha`.

Regras de proteção: nenhum usuário pode desativar a si mesmo, trocar o próprio perfil de acesso ou
alterar/excluir o perfil que ele mesmo usa (409).

---

## 3. Endpoints

Todas as listagens `GET /api/<recurso>` são **paginadas** (veja a seção 5).

| Recurso | Endpoints |
|---|---|
| Autenticação | `POST /api/auth/login`, `POST /api/auth/cadastro` |
| Dashboard | `GET /api/dashboard` (contagens feitas no banco; os indicadores que o perfil não pode ver vêm `null`) |
| Usuários | `GET /api/usuarios/me`, `PUT /api/usuarios/me/senha`, `GET/POST /api/usuarios`, `GET /api/usuarios/ativos`, `GET/PUT/DELETE /api/usuarios/{id}` |
| Perfis | `GET/POST /api/perfis`, `GET/PUT/DELETE /api/perfis/{id}` |
| Pessoas | `GET/POST /api/pessoas`, `GET/PUT/DELETE /api/pessoas/{id}`, `GET /api/pessoas/buscar?nome=`, `GET/PUT /api/pessoas/me` |
| Animais | `GET/POST /api/animais`, `GET/PUT/DELETE /api/animais/{id}`, `GET /api/animais/buscar?nome=`, `GET /api/animais/status/{status}`, `GET /api/animais/disponiveis?especie=&porte=` |
| Foto do animal | `PUT /api/animais/{id}/foto` (multipart, campo `arquivo`; JPG, PNG ou WEBP até 2 MB), `GET /api/animais/{id}/foto`, `DELETE /api/animais/{id}/foto` |
| Adoções | `GET/POST /api/adocoes`, `GET/PUT/DELETE /api/adocoes/{id}`, `GET /api/adocoes/status/{status}`, `POST /api/adocoes/interesse`, `GET /api/adocoes/minhas` |
| Doações | `GET/POST /api/doacoes`, `GET/PUT/DELETE /api/doacoes/{id}`, `GET /api/doacoes/doador/{id}`, `GET /api/doacoes/tipo/{tipo}`, `GET /api/doacoes/periodo?inicio=&fim=` |
| Ocorrências | `GET/POST /api/ocorrencias`, `GET/PUT/DELETE /api/ocorrencias/{id}`, `POST /api/ocorrencias/{id}/atendimento`, `GET /api/ocorrencias/minhas`, `GET /api/ocorrencias/status/{status}`, `GET /api/ocorrencias/tipo/{tipo}` |
| Registros de saúde | `GET/POST /api/registros-saude`, `GET/PUT/DELETE /api/registros-saude/{id}`, `GET /api/registros-saude/animal/{id}`, `GET /api/registros-saude/tipo/{tipo}` |
| Solicitações de voluntariado | `GET/POST /api/solicitacoes-voluntario`, `GET/PUT /api/solicitacoes-voluntario/{id}`, `GET/POST /api/solicitacoes-voluntario/minhas`, `GET /api/solicitacoes-voluntario/status/{status}`, `POST /api/solicitacoes-voluntario/{id}/aprovar`, `POST /api/solicitacoes-voluntario/{id}/recusar` |
| Logs de auditoria | `GET /api/logs-auditoria`, `GET /api/logs-auditoria/{id}`, `GET /api/logs-auditoria/usuario/{id}`, `GET /api/logs-auditoria/buscar?acao=`, `GET /api/logs-auditoria/periodo?inicio=&fim=` |
| Necessidades | `GET/POST /api/necessidades`, `GET/PUT/DELETE /api/necessidades/{id}` |
| Orientações de doação | `GET/POST /api/orientacoes-doacao`, `GET/PUT/DELETE /api/orientacoes-doacao/{id}` |
| CEP (ViaCEP) | `GET /api/cep/{cep}` |

Operações que **não** existem de propósito: `DELETE` de solicitação de voluntariado (o service não tem exclusão;
ela é recusada e fica como histórico) e `POST/PUT/DELETE` de logs (são gravados automaticamente).

**Exclusões:** Animal, Pessoa e Usuário usam **exclusão lógica** (`ativo = false`). Os demais são excluídos do banco.

---

## 4. Padrão de erros

Todos os erros têm o mesmo formato:

```json
{ "timestamp": "2026-12-15T10:40:00", "status": 404, "erro": "Não encontrado", "mensagem": "Animal nao encontrado com id: 99" }
```

Erros de validação dos DTOs mostram o problema de cada campo:

```json
{
  "timestamp": "2026-12-15T10:40:00",
  "status": 400,
  "erro": "Erro de validação",
  "mensagens": {
    "nome": "O nome é obrigatório",
    "email": "Informe um e-mail válido"
  }
}
```

| Código | Quando acontece |
|---|---|
| 400 | validação do DTO, JSON/enum/data inválidos, parâmetro com tipo errado, ordenação por campo não permitido, regra de dado inválido no service |
| 401 | sem login ou login/senha errados |
| 403 | logado, mas sem permissão (ou voluntário tentando editar ocorrência que não é dele) |
| 404 | registro ou rota inexistente, CEP não encontrado |
| 405 | verbo HTTP não suportado na rota |
| 409 | regra de negócio (CPF repetido, animal já adotado, registro já inativo) ou violação de restrição do banco |
| 503 | serviço de CEP fora do ar ou com erro |
| 500 | erro inesperado (o detalhe fica só no log do servidor, nunca na resposta) |

---

## 5. Paginação

```
GET /api/animais?page=0&size=10&sort=nome,asc
```

- `page` começa em **0**; `size` padrão é 10 e o **máximo é 50** (se pedir mais, o Spring limita em 50).
- `sort` aceita apenas os campos liberados em cada controller (constante `CAMPOS_ORDENACAO`).
  Ex.: em animais: `id, nome, especie, sexo, porte, idadeEstimada, status, dataEntrada`. Outro campo → 400.
- A paginação é feita **no banco** (`LIMIT/OFFSET`), pelo `Pageable` do Spring Data.

Resposta:

```json
{ "content": [ ... ], "totalElements": 50, "totalPages": 5, "size": 10, "number": 0, "first": true, "last": false }
```

---

## 6. Transações

- Métodos de escrita dos services usam `@Transactional`; os de consulta usam `@Transactional(readOnly = true)`.
- **Concluir adoção:** salvar a adoção e mudar o animal para `ADOTADO` acontecem na mesma transação.
- **Aprovar voluntário:** aprovar a solicitação, marcar a pessoa como voluntária ativa e criar/atualizar o login
  acontecem juntos. Se qualquer passo falhar, tudo é desfeito (rollback).

---

## 7. WebClient (consulta de CEP)

- `config/WebClientConfig` cria o bean `WebClient` com a URL-base do ViaCEP.
- `cep/service/CepService` faz o `GET {url}/{cep}/json/`, converte o JSON em objeto Java e trata:
  - CEP com formato errado → 400 (nem chama a API);
  - CEP inexistente (ViaCEP responde `{"erro": "true"}`) → 404;
  - resposta HTTP de erro do ViaCEP → 503;
  - falha de comunicação ou mais de 5 segundos sem resposta → 503.
- **Estratégia:** o projeto é Spring MVC (síncrono). A chamada é montada de forma reativa (`retrieve`, `onStatus`,
  `timeout`, `onErrorMap`) e o `block()` é usado **uma única vez**, no final do service, com tempo limite.
  Assim os controllers continuam simples e nenhuma requisição fica presa esperando a API externa.

**Como testar:**
1. `GET /api/cep/01001000` → 200 com o endereço.
2. `GET /api/cep/99999999` → 404.
3. `GET /api/cep/123` → 400.
4. Falha de comunicação: rode a API com `VIACEP_URL=http://localhost:9999` e chame `GET /api/cep/01001000` → 503.

---

## 8. Testes no Postman

1. Importe `postman/GestaoAnimal.postman_collection.json`.
2. A coleção já usa **Basic Auth** com as variáveis `login` = `admin` e `senha` = `admin123`.
3. Rode as pastas **em ordem** (botão *Run collection*). Cada requisição tem testes automáticos (status e formato).

| Pasta | O que verifica |
|---|---|
| 1. Autenticação | login válido, senha errada (401), campos vazios (400), acesso sem login (401) |
| 2. Pessoas | cadastro válido, CPF duplicado (409), campos ausentes e dados inválidos (400), listagem paginada e ordenada, ordenação inválida (400), busca por id/nome, 404, atualização válida/inválida/inexistente |
| 3. Animais | POST válido/inválido/enum inexistente, paginação, limite de 50 por página, GET por id e 404, id com formato errado (400), PUT válido/inválido/404, DELETE 204, já inativo (409) e 404 |
| 4. Doações | valor negativo, data futura, doador inexistente, listagem, PUT, DELETE e 404 |
| 5. Adoção | concluir a adoção muda o animal para ADOTADO; adotar de novo dá 409 |
| 6. Voluntariado | **rollback**: aprovação que falha no meio não deixa nada salvo; aprovação válida; login do voluntário e bloqueios (403) |
| 7. Ocorrências | voluntário assume o atendimento e atualiza a ocorrência atribuída a ele |
| 8. CEP | WebClient: sucesso, 404 e 400 |
| 9. Logs | listagem e verbo não permitido (405) |
| 10. Dashboard e proteções | indicadores por perfil, ocorrências do voluntário, troca de senha, admin não desativa a si mesmo nem altera o próprio perfil (409) |

**Teste de rollback (pasta 6):** a pessoa C recebe um usuário cujo login é o CPF da pessoa B. Ao aprovar a
solicitação de B, o sistema aprova a solicitação e marca B como voluntária, mas falha ao criar o login de B
(login já existe). A resposta é 409 e, nas consultas seguintes, a solicitação continua `PENDENTE` e a pessoa B
não virou voluntária: a transação foi desfeita por inteiro.

---

## 9. Como o frontend React deve consumir a API

**CORS:** em desenvolvimento o Vite (`http://localhost:5173`) já está liberado. Em produção, configure `CORS_ORIGINS`
com o endereço real do frontend.

Exemplo simples com `fetch`:

```js
// src/api.js
const API = "http://localhost:8080/api";

// guarda as credenciais depois do login (ex: no sessionStorage)
export function salvarLogin(login, senha) {
  sessionStorage.setItem("auth", "Basic " + btoa(login + ":" + senha));
}

export async function api(caminho, opcoes = {}) {
  const resposta = await fetch(API + caminho, {
    ...opcoes,
    headers: {
      "Content-Type": "application/json",
      Authorization: sessionStorage.getItem("auth") ?? "",
      ...opcoes.headers,
    },
  });
  if (resposta.status === 204) return null;          // DELETE
  const corpo = await resposta.json();
  if (!resposta.ok) throw corpo;                     // { status, erro, mensagem } ou { status, erro, mensagens }
  return corpo;
}
```

```js
// Login: confere a senha e devolve o usuário com a lista de permissões
const usuario = await fetch("http://localhost:8080/api/auth/login", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ login, senha }),
}).then((r) => r.json());
salvarLogin(login, senha);
// usuario.permissoes.includes("CADASTRAR_ANIMAL") -> mostrar ou esconder o botão "Novo animal"

// Listagem paginada
const pagina = await api("/animais?page=0&size=10&sort=nome,asc");
// pagina.content, pagina.totalPages, pagina.first, pagina.last

// Cadastro com tratamento de erro de validação
try {
  await api("/animais", { method: "POST", body: JSON.stringify(form) });
} catch (erro) {
  if (erro.mensagens) setErrosDosCampos(erro.mensagens); // { especie: "A espécie é obrigatória", ... }
  else alert(erro.mensagem);
}

// Preencher endereço pelo CEP
const endereco = await api("/cep/44900000"); // { logradouro, bairro, cidade, uf, ... }
```

Observações para o frontend:
- datas vão e voltam no formato `aaaa-mm-dd` (e `aaaa-mm-ddThh:mm:ss` para data e hora);
- enums vão pelo nome (`"CACHORRO"`, `"DISPONIVEL"`...);
- relacionamentos são enviados só pelo id (`animalId`, `adotanteId`...) e voltam com id + nome;
- a API nunca devolve senha.

---

## 10. Relatório final

### O que já estava implementado
- Estrutura em camadas (controller, dto, entity, repository, service) nos 10 módulos.
- Entidades JPA, repositories e services com as regras de negócio (CPF único, exclusão lógica, regras de doação,
  aprovação de voluntário, adoção que marca o animal como adotado).
- Dependências de Web, JPA, PostgreSQL, Validation, Security e testes.
- `GlobalExceptionHandler` básico e `RecursoNaoEncontradoException`.
- Senhas com BCrypt.

### O que foi corrigido
- O projeto não compilava: os controllers implementavam interfaces `IController` que tinham sido apagadas, e faltava a classe principal.
- Senha do banco em texto puro no `application.properties` → variáveis de ambiente.
- `SessaoUsuario` estático (modelo Swing) → usuário lido do Spring Security a cada requisição.
- Registro inexistente devolvia 500/400/`null` em vários módulos → 404 padronizado.
- PUT apagava campos controlados pelo backend (`ativo`, `statusVoluntario`, `dataRegistro`...) → só os campos editáveis são alterados.
- Edição de usuário gravava a senha sem criptografar.
- Perfil "Voluntário" não existia, e por isso a aprovação de voluntários sempre falhava.
- Senhas apareciam no console.
- `AbsoluteLayout` (biblioteca Swing sem uso) removida do `pom.xml`.

### O que foi criado
- Controllers REST com DTOs de requisição e resposta em todos os módulos.
- Login HTTP Basic com permissões por perfil (`@PreAuthorize`).
- Bean Validation em todos os RequestDTOs e `@Valid` nos controllers. Em Pessoa, nome, CPF, e-mail e telefone são obrigatórios.
- Tratamento global de erros (400, 401, 403, 404, 405, 409, 503, 500) em formato único.
- `@Transactional` nos services.
- Paginação com `Pageable` e `Page`, limite de tamanho e campos de ordenação permitidos.
- WebClient + consulta de CEP no ViaCEP.
- CORS para o frontend React.
- Testes automatizados (MockMvc e Mockito) e coleção do Postman com 86 requisições.
- Para o frontend: `GET /api/dashboard`, `PUT /api/usuarios/me/senha`, `GET /api/ocorrencias/minhas` e proteção contra o usuário alterar o próprio acesso.

### Checklist de requisitos

- [x] Projeto configurado com Spring Web
- [x] Projeto configurado com Spring Data JPA
- [x] Banco PostgreSQL funcionando
- [x] Estrutura organizada em camadas
- [x] Controllers REST implementados
- [x] Endpoints POST, GET, PUT e DELETE
- [x] Uso de RequestDTO e ResponseDTO
- [x] Conversão entre entidades e DTOs (métodos `toEntity()` / `fromEntity()`)
- [x] Bean Validation nos RequestDTOs
- [x] Uso de `@Valid` nos controllers
- [x] Handler global com `@ControllerAdvice` (`@RestControllerAdvice`)
- [x] Tratamento detalhado dos erros de validação
- [x] `@Transactional` nas operações de escrita
- [x] `@Transactional(readOnly = true)` nas consultas
- [x] Paginação com `Page`, `Pageable` e Spring Data
- [x] Configuração do WebClient
- [x] Consumo real de API com WebClient (ViaCEP)
- [x] Tratamento de erros do WebClient
- [x] CORS configurado para o frontend React
- [x] Testes de todos os métodos HTTP (MockMvc + Postman)
- [x] Testes de validação e exceções
- [x] Código organizado e comentado nas partes relevantes
- [x] Compatível com PostgreSQL e com as funcionalidades existentes

### Pendências e observações
- **Conversão de DTOs:** é feita com métodos próprios (`toEntity()` / `fromEntity()`) em vez do `ObjectMapper`.
  O `ObjectMapper` não sabe transformar `adotanteId` em uma `Pessoa` do banco; os métodos deixam isso explícito.
- **Rollback de transação:** é verificado pela pasta 6 do Postman, com o banco real. Não há teste automatizado
  com banco, porque os testes rodam sem o PostgreSQL.
- **HTTPS em produção:** o HTTP Basic envia a senha (em Base64) a cada requisição. Em produção a API precisa rodar com HTTPS.
- **`ddl-auto=update`:** o Hibernate altera as tabelas sozinho. Para produção, o ideal seria usar migrações (Flyway).
- **Lista de animais do voluntário:** o voluntário vê todos os animais ativos. Se a regra for mostrar só os
  disponíveis, basta usar `GET /api/animais/status/DISPONIVEL` no frontend ou restringir no backend.
