# Instruções para agentes

Este ficheiro é lido por agentes de desenvolvimento (Claude, Codex, Cursor, OpenCode, ...) antes de
alterarem este repositório.

## O que é este projeto

Uma harness de engenharia de software: uma ferramenta de linha de comandos em Java que cria
projetos novos já com qualidade, Docker e CI configurados (`harness new`) e verifica o ambiente de
desenvolvimento (`harness doctor`).

## Estrutura

| Pasta | Conteúdo |
|---|---|
| `harness/src/main/java/pt/ul/fc/cli/` | linha de comandos: `Cli`, `Contract` e os comandos |
| `harness/src/main/java/pt/ul/fc/project/` | geração de projetos: `ProjectSpec`, `TemplateRenderer`, `ProjectGenerator` |
| `harness/src/main/java/pt/ul/fc/doctor/` | diagnóstico do ambiente: `Check`, `ToolCheck`, `JavaVersionCheck`, ... |
| `harness/src/main/resources/templates/java-maven/` | template dos projetos gerados (`files.txt` é o índice) |
| `.github/workflows/` | CI (`ci.yml`) e release por tag (`release.yml`) |
| `docs/` | enunciado, arquitetura e decisões técnicas (ADRs) |

## Antes de começar

Corre `java -jar harness/target/harness.jar doctor --json` (depois de `make build`) para confirmar
que o ambiente tem tudo. O campo `ok` diz se está pronto e cada `hint` diz como resolver o que falta.
Se possível, trabalha dentro do Dev Container (`.devcontainer/`): tem todas as ferramentas e isola o
resto do computador.

## Comandos

| Objetivo | Comando |
|---|---|
| Ver todos os comandos | `make` |
| Verificação completa (igual ao CI) | `make verify` |
| Correr a harness | `make run ARGS="new demo"` ou `make run ARGS=doctor` |
| Imagem Docker | `make docker` |
| Instalar os hooks de pre-commit (uma vez) | `make hooks` |
| Correr os hooks em todos os ficheiros | `make lint` |

## Regras obrigatórias

1. **Antes de dar uma tarefa por concluída, corre `make verify` e confirma `BUILD SUCCESS`.**
2. Google Java Style (2 espaços, chavetas na mesma linha, imports por ordem alfabética). O
   Checkstyle falha o build em qualquer violação.
3. Classes e métodos públicos têm Javadoc (`/** ... */`), com a primeira frase em maiúscula.
4. Código novo tem testes. A cobertura de linhas mínima é 80% (JaCoCo).
5. **Não alterar os limites de qualidade (Checkstyle, SpotBugs, JaCoCo, NullAway) para fazer o build passar.**
6. Não acrescentar dependências de runtime: a harness corre só com o Java. Uma exceção exige um ADR
   em `docs/adr/`.
7. Os comandos recebem `PrintStream out/err` e dependências pelo construtor; não usar
   `System.out` nem `System.exit` fora de `App`.
8. Os códigos de saída são os de `ExitCode`: 0 sucesso, 1 falha, 2 uso incorreto.
9. O formato JSON de `harness doctor --json` é usado por agentes: não mudar nomes de campos.
10. Alterações ao template têm de manter o projeto gerado verde (o job `template` do CI verifica-o).
    Os recursos do template não começam por ponto; o destino é indicado em `files.txt`.
11. Não fazer commit diretamente no `main`: usar um branch e um Pull Request.
12. Mensagens de commit no formato Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, ...).
13. O NullAway falha a compilação se um valor puder ser `null` sem estar anotado. Marca com
    `@Nullable` (de `org.jspecify.annotations`) o que pode mesmo ser `null`; não uses
    `@SuppressWarnings("NullAway")` fora dos testes.
14. Os hooks de pre-commit correm em cada commit. Nunca usar `git commit --no-verify`. Se um hook
    corrigir ficheiros, o commit é recusado: faz `git add` desses ficheiros e repete o commit.
