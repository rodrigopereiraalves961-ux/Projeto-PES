# ADR-002: Templates com marcadores `{{...}}` e um índice `files.txt`

- **Estado:** Aceite
- **Data:** 2026-11-28

## Contexto

O comando `harness new` tem de criar um projeto com vários ficheiros (`pom.xml`, `Dockerfile`, CI,
`AGENTS.md`, código e testes) em que só mudam alguns valores: o nome, o `groupId` e o pacote Java.
Alguns ficheiros, como o `ci.yml`, já usam a sintaxe `${{ ... }}` do GitHub Actions. Os ficheiros
do template têm de ir dentro do jar (ADR-001).

## Decisão

- Os ficheiros do template ficam em `src/main/resources/templates/java-maven/` com o sufixo
  `.tmpl`.
- Os valores são marcadores `{{nome}}`, trocados pelo `TemplateRenderer` com uma expressão regular
  que só aceita letras e números. Assim `${{ github.ref }}` (com espaços e pontos) não é alterado.
  Um marcador sem valor é um erro, não um texto vazio.
- Um ficheiro **`files.txt`** lista cada recurso e o seu destino no projeto. O destino também pode
  ter marcadores (`src/main/java/{{packagePath}}/App.java`).
- Os recursos não começam por ponto (`gitignore.tmpl` → `.gitignore`).

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Maven Archetype** | É a solução "oficial" do Maven, mas obriga a publicar o archetype e usa o Velocity, cuja sintaxe `${...}` colide com as variáveis do Maven e do GitHub Actions. A experiência de utilização (`mvn archetype:generate -D...`) é pior. |
| **Copier / Cookiecutter** | Ferramentas maduras, mas em Python: obrigariam a instalar outra linguagem (contra o ADR-001). |
| **Mustache / FreeMarker** | Têm condições e ciclos, que não são precisos. Seria uma dependência de runtime. |
| **Listar a pasta do template em vez do índice** | Dentro de um jar não é possível listar recursos de forma fiável. |
| **Gerar os ficheiros em código Java** | O template ficava escondido em *strings* e era difícil de ler e alterar. |

## Consequências

- ✅ O template é composto por ficheiros normais, fáceis de ler e alterar.
- ✅ Acrescentar um ficheiro é criar o `.tmpl` e uma linha no `files.txt`.
- ✅ O job `template` do CI gera um projeto e corre `mvn verify` nele: um template partido falha o CI.
- ✅ O destino é verificado para não sair da pasta do projeto (*path traversal*).
- ❌ Não há partes opcionais (condições). Se forem precisas, reavaliar um motor de templates.
- ❌ O `files.txt` tem de ser mantido à mão: um ficheiro esquecido no índice não é gerado.
