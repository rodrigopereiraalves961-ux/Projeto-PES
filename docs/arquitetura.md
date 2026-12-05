# Arquitetura

Este documento descreve como a harness está organizada por dentro: os pacotes, as classes
principais, como se ligam e o que acontece quando se corre cada comando. As razões das escolhas
estão nos [ADRs](adr/) e o que ainda não funciona bem está em [limitações](limitacoes.md).

## Visão geral

A harness tem três partes:

1. **A ferramenta** (`harness/`): um programa Java 21 sem dependências de runtime, distribuído como
   um único `harness.jar`.
2. **O template** (`harness/src/main/resources/templates/java-maven/`): os ficheiros que a ferramenta
   copia para cada projeto novo. Vão dentro do jar.
3. **A automação à volta** (`Makefile`, `Dockerfile`, `.github/workflows/`, `.pre-commit-config.yaml`,
   `AGENTS.md`): aplica ao próprio repositório as mesmas práticas que o template impõe aos projetos
   gerados.

```mermaid
flowchart LR
  P[Pessoa ou agente] -->|harness new / doctor| H[harness.jar]
  H -->|lê| T[template java-maven<br/>dentro do jar]
  H -->|escreve| N[projeto novo<br/>pom, Dockerfile, CI, AGENTS.md, ...]
  H -->|executa java, mvn, git, docker, make| A[ambiente local]
```

## Pacotes

| Pacote | Responsabilidade | Classes |
|---|---|---|
| `pt.ul.fc` | ponto de entrada; liga tudo | `App` |
| `pt.ul.fc.cli` | ler os argumentos e escolher o comando; escrever a resposta | `Cli`, `Contract`, `ExitCode`, `NewCommand`, `DoctorCommand` |
| `pt.ul.fc.project` | gerar um projeto a partir do template | `ProjectSpec`, `TemplateRenderer`, `ProjectGenerator` |
| `pt.ul.fc.doctor` | verificar o ambiente | `Check`, `CheckResult`, `CheckStatus`, `JavaVersionCheck`, `ToolCheck`, `CommandRunner`, `ProcessCommandRunner`, `Checks` |

As dependências vão num só sentido: `App` → `cli` → `project` / `doctor`. Os pacotes `project` e
`doctor` não sabem que existe uma linha de comandos: não escrevem no ecrã nem terminam o programa,
só devolvem resultados ou lançam exceções. Isto permite testá-los sozinhos e, no futuro, usá-los a
partir de outra interface.

```mermaid
classDiagram
  direction LR
  class App {
    +main(String[])
    ~run(args, out, err) int
  }
  class Cli {
    +run(args, out, err) int
  }
  class Contract {
    <<interface>>
    +name() String
    +description() String
    +run(args, out, err) int
  }
  class NewCommand
  class DoctorCommand
  class ProjectGenerator {
    +generate(ProjectSpec, Path) Path
  }
  class TemplateRenderer {
    +render(String) String
  }
  class ProjectSpec {
    <<record>>
    name
    groupId
  }
  class Check {
    <<interface>>
    +run() CheckResult
  }
  class CommandRunner {
    <<interface>>
    +firstLine(List~String~) Optional~String~
  }
  App --> Cli
  Cli o-- Contract
  Contract <|.. NewCommand
  Contract <|.. DoctorCommand
  NewCommand --> ProjectGenerator
  NewCommand ..> ProjectSpec
  ProjectGenerator --> TemplateRenderer
  DoctorCommand o-- Check
  Check <|.. JavaVersionCheck
  Check <|.. ToolCheck
  ToolCheck --> CommandRunner
  CommandRunner <|.. ProcessCommandRunner
```

## Linha de comandos (`cli`)

- **`App`** é a *composition root*: é o único sítio onde se criam os objetos concretos
  (`ProjectGenerator`, `ProcessCommandRunner`, ...) e se ligam uns aos outros. É também o único sítio
  que usa `System.out`, `System.err` e `System.exit`. O método `run` devolve o código de saída em vez
  de terminar o programa, para poder ser testado.
- **`Contract`** é a interface que todos os comandos implementam: `name()`, `description()` e
  `run(args, out, err)`. Segue o padrão *Command*.
- **`Cli`** recebe a lista de comandos no construtor, guarda-os por nome e escolhe qual correr a
  partir do primeiro argumento. Trata sozinho de `help`, `-h` e `--help` e dos erros de uso (sem
  argumentos, comando desconhecido). Recusa dois comandos com o mesmo nome.
- **`ExitCode`** define os códigos de saída: `0` sucesso, `1` falha, `2` uso incorreto. Assim um
  script ou um agente distinguem "correu mal" de "chamaste-me mal".

**Acrescentar um comando novo** é criar uma classe que implementa `Contract` e registá-la em `App`.
O `Cli` não muda (princípio aberto/fechado).

Todos os comandos recebem `PrintStream out` e `PrintStream err` em vez de usarem `System.out`. Nos
testes passa-se um `PrintStream` sobre um `ByteArrayOutputStream` e verifica-se o texto escrito.

## Geração de projetos (`project`)

- **`ProjectSpec`** é um `record` com o nome e o `groupId`. O construtor valida os dois com expressões
  regulares e lança `IllegalArgumentException` se forem inválidos (*fail fast*): não é possível existir
  um `ProjectSpec` inválido. Também calcula o nome do pacote Java (`pt.ul.fc` + `loja` →
  `pt.ul.fc.loja`) e o caminho correspondente (`pt/ul/fc/loja`).
- **`TemplateRenderer`** troca marcadores `{{nome}}` pelos valores. Um marcador sem valor é um erro.
  A expressão regular só aceita letras e números dentro das chavetas, por isso as expressões do
  GitHub Actions como `${{ github.ref }}` passam sem ser alteradas.
- **`ProjectGenerator`** lê o índice `files.txt` do template e, para cada linha
  `<recurso> <destino>`, lê o recurso de dentro do jar, troca os marcadores e escreve-o no destino.

### O template

```text
templates/java-maven/
├── files.txt                    índice: recurso → destino
├── pom.xml.tmpl                 → pom.xml
├── Dockerfile.tmpl              → Dockerfile
├── dockerignore.tmpl            → .dockerignore
├── gitignore.tmpl               → .gitignore
├── pre-commit-config.yaml.tmpl  → .pre-commit-config.yaml
├── ci.yml.tmpl                  → .github/workflows/ci.yml
├── Makefile.tmpl                → Makefile
├── AGENTS.md.tmpl               → AGENTS.md
├── README.md.tmpl               → README.md
├── App.java.tmpl                → src/main/java/{{packagePath}}/App.java
└── AppTest.java.tmpl            → src/test/java/{{packagePath}}/AppTest.java
```

Marcadores disponíveis: `{{projectName}}`, `{{groupId}}`, `{{package}}`, `{{packagePath}}`.

Três detalhes do desenho:

- **Porquê um índice?** Os ficheiros dentro de um jar não se podem listar de forma fiável, só ler
  pelo nome. O `files.txt` diz quais existem e para onde vão.
- **Porquê nomes sem ponto?** O Maven não copia para o jar recursos como `.gitignore`. Por isso o
  recurso chama-se `gitignore.tmpl` e o destino com ponto está no índice.
- **Porquê o sufixo `.tmpl`?** Para nenhuma ferramenta tratar o template como ficheiro a sério: o
  Maven não compila `App.java.tmpl` e o GitHub não corre `ci.yml.tmpl`.

### Segurança na escrita

O destino de cada ficheiro é normalizado e tem de ficar **dentro** da pasta do projeto. Uma linha
como `x.tmpl ../../etc/passwd` no índice é recusada com um erro (proteção contra *path traversal*). Se
a pasta do projeto já existir, o comando falha em vez de escrever por cima.

### Fluxo de `harness new loja --group pt.ul.fc`

```mermaid
sequenceDiagram
  participant U as Utilizador
  participant C as Cli
  participant N as NewCommand
  participant S as ProjectSpec
  participant G as ProjectGenerator
  participant R as TemplateRenderer
  U->>C: new loja --group pt.ul.fc
  C->>N: run([loja, --group, pt.ul.fc])
  N->>S: new ProjectSpec("loja", "pt.ul.fc")
  Note over S: valida o nome e o groupId<br/>(inválido → código 2)
  N->>G: generate(spec, pasta atual)
  G->>G: pasta loja/ já existe? → código 1
  G->>R: cria com projectName, groupId, package, packagePath
  loop cada linha do files.txt
    G->>R: render(destino) e render(conteúdo)
    G->>G: verifica que fica dentro de loja/ e escreve
  end
  G-->>N: caminho do projeto
  N-->>U: "Projeto criado em ..." + próximos passos (código 0)
```

## Diagnóstico (`doctor`)

- **`Check`** é a interface de uma verificação: `run()` devolve um `CheckResult`.
- **`CheckResult`** é um `record` com o nome, o estado, a mensagem e a dica de resolução.
- **`CheckStatus`** tem três valores: `OK`, `WARN` (falta algo opcional) e `FAIL` (falta algo
  obrigatório).
- **`JavaVersionCheck`** compara a versão da JVM em que a harness corre com o mínimo (21).
- **`ToolCheck`** corre uma ferramenta (por exemplo `mvn -v`) e usa a primeira linha da resposta como
  versão. Se a ferramenta não existir, devolve `FAIL` se for obrigatória ou `WARN` se for opcional.
- **`CommandRunner`** é a interface "corre este comando e dá-me a primeira linha".
  **`ProcessCommandRunner`** é a implementação real com `ProcessBuilder`:
  - o comando é uma lista de argumentos e não passa por uma shell, por isso não há injeção de comandos;
  - a saída vai para um ficheiro temporário e há um limite de 10 segundos, para um programa
    bloqueado não bloquear a harness;
  - o `stderr` é ignorado.
- **`Checks.defaults`** monta a lista: `java`, `mvn` e `git` obrigatórios; `docker` e `make`
  opcionais.
- **`DoctorCommand`** corre todas as verificações e escreve o resultado em texto ou, com `--json`, em
  JSON. Devolve `0` se não houver nenhuma `FAIL` e `1` caso contrário.

Nos testes, o `ToolCheck` recebe um `CommandRunner` falso (uma *lambda*) que finge que a ferramenta
existe ou não. Assim os testes não dependem do que está instalado na máquina.

### Formato JSON (para agentes)

```json
{"ok":true,"checks":[{"name":"java","status":"OK","message":"Java 21","hint":""}, ...]}
```

`ok` diz se o ambiente está pronto. Cada `hint` diz como resolver o que falta. Os nomes dos campos
são um contrato com os agentes e não devem mudar sem subir a versão MAJOR. O JSON é escrito à mão
(com escape de aspas, barras e caracteres de controlo) para não acrescentar uma biblioteca.

## Build e qualidade

O `harness/pom.xml` liga as ferramentas às fases do Maven, por isso `mvn verify` corre tudo por
ordem:

| Fase | Ferramenta | Falha se |
|---|---|---|
| `validate` | Checkstyle (Google Java Style) | houver qualquer violação, no código ou nos testes |
| `compile` | javac (Java 21) + NullAway (Error Prone) | não compilar, ou houver um possível `null` não tratado |
| `test` | JUnit 6 + agente do JaCoCo | algum teste falhar |
| `package` | maven-jar-plugin | (gera `harness.jar` com `Main-Class: pt.ul.fc.App`) |
| `verify` | JaCoCo `check` | a cobertura de linhas for inferior a 80% |
| `verify` | SpotBugs | encontrar algum bug |

Os relatórios ficam em `harness/target/` (`site/jacoco/`, `checkstyle-result.xml`,
`spotbugsXml.xml`).

## Ambiente isolado (Docker)

O `harness/Dockerfile` tem duas fases (*multi-stage*):

1. **build** (`maven:3.9.11-eclipse-temurin-21`): copia primeiro só o `pom.xml` e descarrega as
   dependências, para o Docker reaproveitar essa camada enquanto o pom não mudar. Depois copia o código
   e corre `mvn verify`. A imagem só se constrói se a qualidade passar.
2. **runtime** (`eclipse-temurin:21.0.13.1_2-jre-noble`): só tem o JRE e o `harness.jar`. Corre com
   um utilizador sem privilégios (`harness`), não como root.

As versões das imagens estão fixas para o build ser reprodutível.

Para o **desenvolvimento** há um segundo contentor, o Dev Container (`.devcontainer/`). Parte da
mesma imagem da fase de build, acrescenta `git`, `make`, `xmllint`, `perl` e `pre-commit` e corre
com o utilizador `ubuntu`. O VS Code abre o projeto lá dentro, por isso o editor e os agentes
lançados no seu terminal só veem a pasta do projeto ([ADR-008](adr/008-dev-container.md)).

## CI/CD e processo

```mermaid
flowchart LR
  B[commit no branch] -->|pre-commit| B2[push]
  B2 --> PR[Pull Request]
  PR --> CI{ci.yml}
  CI --> V[verify]
  V --> D[docker]
  V --> T[template]
  D & T -->|3 checks verdes| M[merge no main protegido]
  M -->|git tag vX.Y.Z| R{release.yml}
  R --> RV[mvn verify] --> GH[GitHub Release<br/>harness-vX.Y.Z.jar]
```

- **`ci.yml`** corre em cada push e PR para `main`, com três jobs:
  - `verify`: `mvn verify` e guarda os relatórios;
  - `docker`: constrói a imagem e corre `harness help` dentro dela;
  - `template`: gera um projeto com `harness new` e corre `mvn verify` nele, o que garante que o
    template produz sempre um projeto válido.

  `docker` e `template` só correm se `verify` passar.
- **`release.yml`** corre quando é enviada uma tag `vX.Y.Z`: volta a correr `mvn verify` e publica
  uma Release com o jar. Só ele tem permissão para escrever no repositório.
- **O `main` está protegido:** só aceita alterações por PR com os três checks verdes.
- **O pre-commit** apanha problemas simples (YAML e XML inválidos, espaços no fim das linhas, falta
  da mudança de linha no fim), formata o XML e, se o commit tiver código Java, corre o Checkstyle, o
  NullAway e o Checker Framework (informativo).

## Apoio a agentes

Um agente encontra três coisas:

1. **`AGENTS.md`** (e o `CLAUDE.md`, que o importa): onde está cada coisa, que comandos usar e as
   regras a cumprir.
2. **`harness doctor --json`**: uma resposta estruturada sobre o que falta no ambiente e como
   resolver.
3. **Verificação automática**: `make verify` dá ao agente um sinal claro de sucesso ou falha. O CI e a
   proteção do `main` garantem as regras mesmo que o agente as ignore.

Os projetos gerados recebem o mesmo apoio: um `AGENTS.md` próprio, `make verify`, pre-commit e CI.
