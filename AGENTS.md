# AGENTS.md — SOS (Simple Object Storage)

## Setup commands

- Build: `./gradlew build`
- Test: `./gradlew test`
- Run locally: `./gradlew bootRun`
- Run with OpenAPI enabled: `SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun`
- Create an initial admin client: `./gradlew bootRun --args='create-client developer-admin "Developer Admin" --admin'`
- Run migration preview: `./gradlew bootRun --args='migrate-v2 --dry-run'`
- Run migration: `./gradlew bootRun --args='migrate-v2'`
- Run with admin console: set `ADMIN_UI_ENABLED=true`, `ADMIN_UI_USERNAME`, and `ADMIN_UI_PASSWORD`, then run `./gradlew bootRun`

The executable artifact is `build/libs/application.jar`; Docker expects it to have been built.

## Context files

Read `context/.context-mesh-framework.md` and `context/intent/project-intent.md` before work, then load the applicable feature, decision, and pattern files below. The project intent links to all current topics.

## Context Mesh

Before implementation work, read `context/.context-mesh-framework.md` and
`context/intent/project-intent.md`, then load the feature, decision, and pattern
documents relevant to the change. Keep feature intent (what/why), technical
decisions (how/why this approach), and implementation patterns/examples in
separate files. For new implementation work, follow Plan → Approve → Execute:
record the plan and relevant decision before coding, obtain approval where the
change requires it, then implement and update context. Documentation-only
updates that record existing behavior do not require a new implementation ADR.

After changes, update affected context and `context/evolution/changelog.md`.
Treat `context/` as documentation of verified behavior; mark inferences and
unknown rationale clearly. Keep links between related features, decisions, and
patterns bidirectional where applicable. Do not copy secrets or real local
configuration values into context.

## Visão geral

O SOS é uma API HTTP de armazenamento simples de arquivos. Os arquivos são gravados no sistema de arquivos local, organizados por *buckets*, e seus metadados são persistidos no MongoDB.

Principais capacidades:

- upload de arquivos públicos ou privados;
- geração de identificador e nome interno para cada arquivo;
- acesso ao conteúdo e às informações do arquivo;
- listagem paginada por bucket;
- exclusão de arquivos;
- metadados JSON opcionais por arquivo;
- autenticação de clientes por API key e permissões por bucket.

O projeto está em desenvolvimento. Preserve alterações existentes no worktree e faça mudanças pequenas, coerentes com o código atual.

## Stack e execução

- Java 21 (toolchain configurada no Gradle);
- Spring Boot 3.5.9;
- Spring Web, Spring Security, Spring Data MongoDB e Spring Data Redis;
- OpenAPI via springdoc (desabilitado por padrão; perfil `dev`);
- Gradle Wrapper (`./gradlew`);
- Docker para empacotamento da aplicação.

Comandos usuais:

```bash
./gradlew test
./gradlew build
./gradlew bootRun
```

O artefato executável é `build/libs/application.jar`. O `Dockerfile` espera que esse arquivo já tenha sido construído.

## Configuração

As configurações ficam em `src/main/resources/application.yaml` e são preenchidas por variáveis de ambiente. Use `.env.example` como referência; não versione credenciais reais.

Variáveis principais:

| Variável | Finalidade |
| --- | --- |
| `MONGO_HOST` | Host do MongoDB |
| `MONGO_PORT` | Porta do MongoDB; padrão `27017` |
| `MONGO_USER` / `MONGO_PASSWORD` | Credenciais do MongoDB |
| `SERVER_BASE_URL` | URL base usada nas respostas de upload |
| `TEMPORARY_URL_SIGNING_SECRET` | Segredo para assinar URLs temporárias |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas para leitura de conteúdo público |
| `STORAGE_ROOT_PATH` | Diretório raiz dos arquivos armazenados |
| `ADMIN_UI_ENABLED` | Habilita o console; padrão `false` |
| `ADMIN_UI_USERNAME` / `ADMIN_UI_PASSWORD` | Credenciais do operador do console |

O MongoDB usa o banco `filestorage` e `authSource=admin`. O limite multipart configurado é de 50 MB por arquivo e 55 MB por requisição. A porta atual em `application.yaml`, `.env.example` e `Dockerfile` é 8088.

## Estrutura do código

```text
src/main/java/com/alves_dev/sos/
├── SosApplication.java       # inicialização do Spring Boot
├── config/                   # propriedades e configuração Spring
├── controller/               # entrega de conteúdo e API V2
├── exception/                # exceções de domínio e handler global
├── model/                    # entidade FileMetadata e DTOs
├── repository/               # repositórios MongoDB
├── security/                 # autenticação de clientes e contexto
├── service/                  # arquivos, buckets, permissões e operações
└── util/                     # geração de nomes e chaves
```

Responsabilidades principais:

- `FileControllerV2` e `BucketControllerV2`: gestão V2 de arquivos e buckets;
- `AdminConsoleController`: console HTML opcional de administração em `/admin`;
- `FileContentController`: entrega de conteúdo em `/files/**`;
- `FileStorageService`: cria diretórios, grava, lê e remove arquivos no filesystem;
- `FileMetadataService`: acesso aos metadados no MongoDB;
- `ApiKeyAuthFilter` e `ClientAuthenticationService`: autenticação de clientes V2;
- `BucketAuthorizationService`: valida permissões por bucket;
- `GlobalExceptionHandler`: converte exceções da aplicação em respostas HTTP padronizadas.

## Contrato HTTP

As respostas JSON usam `ApiResponseDto`, exceto o streaming do conteúdo do arquivo.

### Gestão V2

As rotas JSON sob `/api/v2/**` exigem API key de cliente no header `X-API-Key`, exceto `GET /api/v2/buckets/{bucketName}/random-image`. Os endpoints principais estão descritos no README. Upload usa `POST /api/v2/files`; informações e exclusão usam `/api/v2/files/{fileId}`. O acesso é controlado por permissões do cliente no bucket ou por privilégios administrativos.

### Entrega de conteúdo

`GET|HEAD /files/{fileId}`, `/files/{bucketName}/{fileId}` e `/files/{bucketName}/{filename}` atendem conteúdo. Arquivos privados exigem `?key=...` permanente ou `?token=...` temporário. As respostas suportam ETag, `If-None-Match` e cabeçalhos de cache apropriados.

Validações atuais de bucket, filename, tamanho, autorização e transições de storage estão distribuídas entre serviços e configuração; consulte os padrões em `context/knowledge/patterns/` antes de alterá-las. A exclusão envolve filesystem e MongoDB e pode sofrer inconsistência se uma etapa falhar.

## Regras de segurança e integridade

- Nunca exponha API keys, senhas do MongoDB ou access keys em logs, testes versionados ou documentação de exemplo real.
- Não remova a validação de bucket, filename ou access key sem revisar riscos de path traversal e acesso indevido.
- `X-API-Key` autentica um cliente para operações de gestão; permissões por bucket controlam as ações. `key` ou `token` autoriza a entrega de arquivos privados.
- Upload, download e exclusão usam o `fileId`; o nome físico é interno e não deve ser tratado como contrato público.
- Ao alterar DTOs ou mensagens de erro, verifique o `GlobalExceptionHandler` e os consumidores da API.
- Ao alterar o modelo `FileMetadata`, revise entidade, repository, serviços e todos os DTOs relacionados.

## Desenvolvimento e testes

Antes de concluir uma alteração:

1. execute `./gradlew test`;
2. se alterar build, configuração ou empacotamento, execute também `./gradlew build`;
3. teste manualmente endpoints afetados quando houver MongoDB e diretório de storage disponíveis;
4. confira `git diff` e não inclua arquivos gerados, credenciais ou conteúdo de `storage/` sem intenção explícita.

Os testes atuais ficam em `src/test/java` e cobrem carregamento do contexto, configuração, segurança, serviços e utilitários. Para novas funcionalidades, prefira testes de controller/service que cubram sucesso, validação, autorização e falhas de persistência.

## Diretrizes para agentes

- Leia primeiro `README.md`, `build.gradle`, `application.yaml` e os arquivos da camada que será alterada.
- Siga o padrão existente de injeção por construtor, records de configuração e respostas `ApiResponse`.
- Não introduza dependências ou abstrações novas se uma solução compatível com Spring/Java já existente resolver o problema.
- Mantenha o código e as mensagens voltados à API em inglês, salvo solicitação explícita; este documento é a orientação em pt-BR para agentes.
- Não faça alterações destrutivas no storage, no MongoDB ou no Git.
- Em caso de divergência entre documentação e implementação, trate a implementação/configuração atual como evidência, registre a divergência e atualize a documentação somente quando a intenção estiver clara.
- Para nova implementação, siga Plan → Approve → Execute conforme `context/.context-mesh-framework.md`; atualize a intenção, decisões/padrões aplicáveis e `context/evolution/changelog.md` após mudanças relevantes.
