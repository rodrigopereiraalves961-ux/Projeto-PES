# Projeto-PES: harness de engenharia de software

Grupo: fc65654 e fc65606

Uma ferramenta de linha de comandos em Java que **cria projetos novos já preparados para serem
desenvolvidos com qualidade** (testes, análise estática, Docker, CI e instruções para agentes) e que
**verifica se o ambiente de desenvolvimento tem tudo o que é preciso**. Foi pensada para ser usada
tanto por pessoas como por agentes de desenvolvimento (Claude, Codex, Cursor, OpenCode).

O enunciado está em [`docs/enunciado.md`](docs/enunciado.md).

## O que a harness faz

| Comando | O que faz |
|---|---|
| `harness new <nome> [--group <groupId>]` | Cria um projeto Java/Maven pronto a usar: `pom.xml` com testes, qualidade e NullAway, `Dockerfile`, CI no GitHub Actions, `Makefile`, pre-commit, `AGENTS.md` e `README.md` |
| `harness doctor [--json]` | Verifica se Java 21, Maven, Git, Docker e Make estão instalados e diz como resolver o que falta. Com `--json`, a resposta é lida por agentes |
| `harness help` | Mostra os comandos disponíveis |

Códigos de saída: `0` sucesso, `1` falha, `2` uso incorreto.

## Requisitos

- Java 21 (por exemplo [Eclipse Temurin](https://adoptium.net/))
- Maven 3.9 ou superior
- Git
- Opcionais: Docker (imagem e contentor), Make (atalhos), [pre-commit](https://pre-commit.com/) com `xmllint` e `perl` (hooks)

## Instalação

**Opção 1: descarregar o jar publicado.** Na página
[Releases](https://github.com/rodrigopereiraalves961-ux/Projeto-PES/releases) está o
`harness-vX.Y.Z.jar`, que só precisa de Java 21:

```bash
java -jar harness-v1.0.0.jar help
```

**Opção 2: construir a partir do código.**

```bash
git clone https://github.com/rodrigopereiraalves961-ux/Projeto-PES.git
cd Projeto-PES
make build
java -jar harness/target/harness.jar help
```

**Opção 3: em Docker** (não é preciso ter Java nem Maven instalados):

```bash
make docker
docker run --rm harness help
```

**Opção 4: Dev Container** (ambiente de desenvolvimento isolado, recomendado para agentes). Com o
Docker e a extensão "Dev Containers" do VS Code, abre o repositório e escolhe
**"Dev Containers: Reopen in Container"** (`Ctrl+Shift+P`). O editor, o terminal e os agentes
lançados nele correm dentro de um contentor com Java 21, Maven, Git e pre-commit, e só veem a pasta
do projeto. Ver o [ADR-008](docs/adr/008-dev-container.md).

## Utilização

### Verificar o ambiente

```bash
java -jar harness/target/harness.jar doctor
```

```text
Diagnóstico do ambiente:
  [OK]    java    Java 21
  [OK]    mvn     Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
  [OK]    git     git version 2.43.0
  [AVISO] docker  não encontrado
                  -> Instale o Docker para usar 'make docker': https://docs.docker.com/get-docker/
  [OK]    make    GNU Make 4.3

Resultado: 0 falha(s), 1 aviso(s)
```

Java, Maven e Git são obrigatórios (`FALHA` se faltarem); Docker e Make são opcionais (`AVISO`).

### Criar um projeto novo

```bash
java -jar harness/target/harness.jar new loja --group pt.ul.fc
cd loja
git init
make verify
```

O projeto `loja` fica com a classe `pt.ul.fc.loja.App`, o respetivo teste e passa logo no
`mvn verify`.

## Desenvolvimento deste repositório

| Comando | O que faz |
|---|---|
| `make` | Lista os comandos disponíveis |
| `make verify` | Pipeline completo: Checkstyle, compilação, testes, cobertura e SpotBugs (o mesmo que o CI) |
| `make build` | Gera `harness/target/harness.jar` sem correr os testes |
| `make run ARGS="..."` | Corre a harness, por exemplo `make run ARGS=doctor` |
| `make docker` | Constrói a imagem Docker |
| `make hooks` | Instala os hooks de pre-commit (uma vez) |
| `make lint` | Corre os hooks de pre-commit em todos os ficheiros |
| `make clean` | Apaga a pasta `target` |

### Qualidade

| Ferramenta | Regra |
|---|---|
| Checkstyle | Google Java Style, qualquer violação falha o build (código e testes) |
| NullAway (Error Prone) | Na compilação: nenhum possível `NullPointerException` no código `pt.ul.fc` |
| JUnit 6 | Todos os testes passam |
| JaCoCo | Cobertura de linhas de pelo menos 80% |
| SpotBugs | Nenhum bug encontrado (esforço máximo, limiar baixo) |
| pre-commit | YAML e XML válidos, XML formatado com TABs, sem espaços no fim das linhas, mudança de linha no fim; Checkstyle e NullAway antes de cada commit com código Java |
| Checker Framework | Só no pre-commit (`mvn test-compile -Pcheckerframework`): **informativo**, mostra avisos mas não falha (ver [ADR-007](docs/adr/007-nullaway-e-checker-framework.md)) |

### Processo

- Cada membro trabalha no seu branch (`65654`, `65606`) e integra no `main` por **Pull Request**.
- O `main` está protegido: só aceita PRs com os checks do CI a verde.
- Mensagens de commit no formato [Conventional Commits](https://www.conventionalcommits.org/).
- Versões no formato [SemVer](https://semver.org/), marcadas com tags anotadas (`v1.0.0`).

### CI/CD

| Workflow | Quando corre | O que faz |
|---|---|---|
| [`ci.yml`](.github/workflows/ci.yml) | push e PR para `main` | 3 jobs: `mvn verify`; build e execução da imagem Docker; gera um projeto com `harness new` e corre `mvn verify` nele |
| [`release.yml`](.github/workflows/release.yml) | push de uma tag `vX.Y.Z` | corre `mvn verify` e publica uma Release no GitHub com o `harness-vX.Y.Z.jar` |

### Agentes

O [`AGENTS.md`](AGENTS.md) tem a estrutura, os comandos e as regras para agentes de desenvolvimento.
O [`CLAUDE.md`](CLAUDE.md) importa-o, para haver uma só fonte de verdade. Os projetos criados com
`harness new` trazem o seu próprio `AGENTS.md`.
Para isolar o agente do resto do computador, corre-o no terminal do Dev Container (`.devcontainer/`).

## Estrutura

```text
.
├── AGENTS.md, CLAUDE.md        instruções para agentes
├── Makefile                    atalhos
├── .pre-commit-config.yaml     hooks de pre-commit
├── .devcontainer/              ambiente de desenvolvimento isolado (Dev Container)
├── .github/workflows/          CI (ci.yml) e release (release.yml)
├── docs/                       enunciado, arquitetura, limitações e decisões (ADRs)
└── harness/
    ├── pom.xml                 build, testes e regras de qualidade
    ├── Dockerfile              imagem multi-stage
    └── src/
        ├── main/java/pt/ul/fc/
        │   ├── App.java        ponto de entrada
        │   ├── cli/            linha de comandos e comandos (new, doctor)
        │   ├── project/        geração de projetos a partir do template
        │   └── doctor/         verificações do ambiente
        ├── main/resources/templates/java-maven/   template dos projetos gerados
        └── test/java/          testes
```

## Documentação

- [Arquitetura](docs/arquitetura.md)
- [Limitações](docs/limitacoes.md)
- [Decisões técnicas (ADRs)](docs/adr/)
