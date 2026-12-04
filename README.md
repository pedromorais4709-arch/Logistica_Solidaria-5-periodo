# Logística Solidária

**Integrantes:** Pedro Barbosa Morais e Samuel Castello Branco

## Descrição do Projeto

O **Logística Solidária** é um sistema desenvolvido como projeto acadêmico, com o objetivo de conectar doadores, beneficiários, voluntários e organizações não governamentais (ONGs) em uma única plataforma. A aplicação tem como propósito facilitar o gerenciamento, a distribuição e o acompanhamento de doações, promovendo maior organização, transparência e impacto social.

Este projeto foi desenvolvido utilizando o framework **Spring Boot**, e o motor de templates **Thymeleaf** para renderização das páginas.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 4** (Web MVC, Thymeleaf, Data JPA, Validation) + **Spring Security** (login, sessão, CSRF, BCrypt)
- **PostgreSQL** + **Flyway** (migrations versionadas)
- **Docker** / Docker Compose
- **Spring Boot DevTools**
- **Maven** — gerenciamento de dependências e automação de build
- **Thymeleaf** — motor de templates para integração entre back-end e front-end
- **HTML5, CSS3 e JavaScript** — camada de apresentação

## Pré-requisitos

Para executar este projeto localmente, é necessário possuir os seguintes componentes instalados:

- Java Development Kit (JDK), versão 17 ou superior
- Apache Maven
- PostgreSQL (com um banco vazio chamado `logistica_solidaria`)

### Instalação no Fedora

```bash
sudo dnf install java-17-openjdk maven
```

### Instalação no Ubuntu/Debian

```bash
sudo apt install openjdk-17-jdk maven
```

### Instalação no Windows

1. Baixe e instale o **JDK 17** (ou superior) através do site oficial da Oracle ou de uma distribuição OpenJDK, como a [Eclipse Temurin](https://adoptium.net/).

2. Baixe o **Apache Maven** em [maven.apache.org/download.cgi](https://maven.apache.org/download.cgi), na versão "Binary zip archive".

3. Extraia o arquivo `.zip` do Maven em uma pasta de sua preferência, por exemplo: `C:\Program Files\Apache\maven`.

4. Configure as variáveis de ambiente:
   - Abra o menu Iniciar e pesquise por **"Variáveis de ambiente"**
   - Clique em **"Editar as variáveis de ambiente do sistema"**
   - Em **Variáveis do sistema**, adicione:
     - `JAVA_HOME`: caminho da instalação do JDK (ex: `C:\Program Files\Java\jdk-17`)
     - `MAVEN_HOME`: caminho da pasta onde o Maven foi extraído (ex: `C:\Program Files\Apache\maven`)
   - Edite a variável `Path` e adicione:
     - `%JAVA_HOME%\bin`
     - `%MAVEN_HOME%\bin`

5. Reinicie o terminal (Prompt de Comando ou PowerShell) para que as alterações tenham efeito.

### Verificação da instalação

Para confirmar que as ferramentas foram instaladas corretamente, execute:

```bash
java -version
mvn -version
```

## Executando com Docker (recomendado)

Só é preciso ter o **Docker** com o **Docker Compose** (ou Podman + podman-compose). Não precisa instalar Java, Maven nem PostgreSQL.

```bash
cd logistica-solidaria
cp .env.example .env        # edite e defina pelo menos LOCAL_DB_PASSWORD
docker compose up -d --build
```

- Aplicação: `http://localhost:8080`
- Banco (para DBeaver/psql): `localhost:5434`, banco `logistica_solidaria`, usuário/senha em `LOCAL_DB_USERNAME`/`LOCAL_DB_PASSWORD` no `.env`
- Logs: `docker compose logs -f app`
- Parar: `docker compose down` (os dados continuam salvos no volume `dados-postgres`)
- Apagar também os dados: `docker compose down -v`

### Usando o banco Neon (nuvem)

Preencha `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no `.env` com os dados do painel do Neon (modelo no `.env.example`) e suba só a aplicação:

```bash
docker compose -f docker-compose.neon.yml up -d --build
```

Use o endereço direto do Neon (sem `-pooler`), por causa das migrations do Flyway. Usuário e senha não vão dentro da URL.

No Fedora: `sudo dnf install podman-compose` (ou `docker-compose`).

## Instruções de Instalação e Execução

**Versão atual:** 1.0.0 (definida no `pom.xml`)

1. Clone o repositório e entre na pasta do módulo:

```bash
git clone https://github.com/pedromorais4709-arch/Logistica_Solidaria-5-periodo.git
cd Logistica_Solidaria-5-periodo/logistica-solidaria
```

2. Crie o banco vazio (as tabelas são criadas automaticamente pelo Flyway):

```bash
createdb -U postgres logistica_solidaria
```

3. Configure as variáveis de ambiente. Copie o modelo e preencha com seus dados:

```bash
cp .env.example .env
```

| Variável | Descrição | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | — (obrigatória) |
| `DB_USERNAME` | Usuário do banco | — (obrigatória) |
| `DB_PASSWORD` | Senha do banco | — (obrigatória) |
| `SPRING_PROFILES_ACTIVE` | `dev` ou `prod` | `dev` |
| `PORT` | Porta HTTP | `8080` |
| `LOG_FILE` | Arquivo de log (perfil `prod`) | `logs/logistica-solidaria.log` |
| `REMEMBER_ME_KEY` | Chave do "lembrar de mim" (texto longo aleatório) | aleatória a cada início |

> O arquivo `.env` é lido automaticamente pela aplicação e **nunca deve ser versionado** (já está no `.gitignore`). Variáveis de ambiente do sistema têm prioridade sobre o `.env`.

4. Execute em modo desenvolvimento:

```bash
mvn spring-boot:run
```

5. Ou gere o JAR e execute sem IDE:

```bash
mvn clean package
java -jar target/logistica-solidaria-1.0.0.jar
```

Em produção, defina as variáveis no ambiente e use o perfil `prod`:

```bash
SPRING_PROFILES_ACTIVE=prod DB_URL=... DB_USERNAME=... DB_PASSWORD=... java -jar target/logistica-solidaria-1.0.0.jar
```

A aplicação ficará disponível em `http://localhost:8080`.

### Perfis

- **dev**: logs em nível DEBUG para o pacote da aplicação, cache de templates desligado.
- **prod**: logs em nível INFO gravados também em arquivo, cache de templates ligado.

### Banco de dados e migrations

As migrations ficam em `src/main/resources/db/migration` e são executadas em ordem na inicialização:

- `V1__criar_doacoes.sql` — cria a tabela `doacoes`
- `V2__corrigir_tipo_id.sql` — altera o `id` para `BIGINT`
- `V3__criar_usuarios.sql` — cria a tabela `usuarios` (e-mail único, senha guardada como hash BCrypt)
- `V4__relacionar_doacao_usuario.sql` — liga cada doação ao usuário que a cadastrou (chave estrangeira `usuario_id`) e adiciona endereço ao usuário

O Hibernate roda com `ddl-auto=validate`: se a entidade e o schema divergirem, a aplicação não sobe. Nunca edite uma migration já aplicada; crie uma nova (`V3__...`).

### Autenticação

- Crie uma conta em `/cadastro` e entre em `/login` com e-mail e senha.
- Páginas públicas: `/`, `/login` e `/cadastro`. Todas as outras exigem login (quem não está logado é levado para `/login`).
- Senhas são guardadas apenas como hash BCrypt; formulários são protegidos contra CSRF; o logout é feito por POST.
- Cada doação fica vinculada ao usuário que a cadastrou; o perfil mostra e edita os dados do usuário logado (o e-mail não muda, pois é o login).
- Falhas e sucessos de login vão para o log com o e-mail mascarado (`a***@exemplo.com`).

### Testes automatizados

```bash
mvn test
```

Os testes usam um banco **H2 em memória** (modo PostgreSQL), então não precisam de Postgres instalado. Eles também rodam automaticamente no `mvn clean package`.

- `DoacaoServiceTest` / `UsuarioServiceTest` — regras de negócio (status inicial, doador obrigatório, categorias e tipos válidos, senhas iguais, e-mail único, hash da senha, edição de perfil).
- `AplicacaoIntegracaoTest` — sobe a aplicação inteira com banco vazio: migrations em ordem, chave estrangeira, páginas públicas e protegidas, login/logout, CSRF, cadastro de doações e usuários, edição de perfil (inclusive tentativa de alterar outro usuário), validações e páginas de erro sem detalhes internos.

### Tratamento de erros e logs

- Erros nunca exibem stack trace ao usuário; páginas amigáveis em `templates/error/`.
- Erros inesperados recebem um **código** mostrado na tela e registrado no log, permitindo localizar o problema.
- Cadastros de doações e de usuários são registrados no log (`INFO`), sem dados sensíveis.

## Estrutura do Projeto

```
logistica-solidaria/
├── .env.example
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/logisticasolidaria/
        │       ├── LogisticaSolidariaApplication.java
        │       ├── Config/         — tratamento global de erros
        │       ├── Controller/     — camada responsável pelo roteamento e tratamento das requisições
        │       ├── Model/          — classes que representam as entidades do sistema (Doação, Usuário)
        │       ├── Repository/     — acesso ao banco (Spring Data JPA)
        │       └── Service/        — camada de regras de negócio
        └── resources/
            ├── application.properties          — configuração comum (lê variáveis externas)
            ├── application-dev.properties      — perfil de desenvolvimento
            ├── application-prod.properties     — perfil de produção
            ├── db/migration/        — scripts Flyway
    └── test/                — testes automatizados (JUnit 5, Mockito, H2)
            ├── static/              — arquivos estáticos (CSS, JavaScript e imagens)
            └── templates/           — páginas HTML processadas pelo Thymeleaf
```

## Funcionalidades e Rotas

| Rota | Descrição |
|---|---|
| `/` | Página inicial da plataforma |
| `/login` | Autenticação de usuários (pública) |
| `/cadastro` | Cadastro de novos usuários (pública) |
| `/dashboard` | Painel com estatísticas gerais e doações recentes |
| `/doacoes` | Listagem de doações, com filtros por status e categoria |
| `/doacoes/nova` | Formulário para cadastro de novas doações |
| `/rastreamento` | Acompanhamento do status de uma doação |
| `/perfil` | Visualização e edição dos dados do usuário logado |


## Observações

- As telas de **Pedidos**, **Notificações**, **Rastreamento** e **Esqueci minha senha** ainda são apenas visuais (sem back-end).

## Contribuição do Claude (IA)

O assistente **Claude** (Anthropic) mexeu **apenas na parte do front-end**: pequenos ajustes visuais no CSS (foco visível para navegação por teclado, efeitos de hover em links, tabelas e cartões, animação nos modais e respeito à preferência de movimento reduzido). Também removeu os comentários que havia deixado no código. Regras de negócio, back-end e banco de dados não foram alterados.

## Licença

Distribuído sob a licença MIT. Consulte o arquivo `LICENSE`.
