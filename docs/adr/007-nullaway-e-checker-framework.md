# ADR-007: NullAway no build e Checker Framework informativo

- **Estado:** Aceite
- **Data:** 2026-12-03

## Contexto

O `NullPointerException` é um dos erros mais comuns em Java. O SpotBugs (ADR-006) já deteta alguns
casos, mas só depois de compilar e sem saber que valores podem ser `null` por intenção. Um agente que
altere o código pode facilmente introduzir um `null` que só rebenta em execução.

## Decisão

- **NullAway** (um plugin do **Error Prone**) corre **em cada compilação**, no pacote `pt.ul.fc`.
  Assume que nada é `null`, a não ser que esteja anotado com `@Nullable` (da biblioteca
  **JSpecify**), e falha a compilação se um valor possivelmente `null` for usado sem verificação.
  Como faz parte da compilação, corre no `mvn verify`, no CI, no Docker e na release.
- O **Checker Framework** (verificações *Nullness* e *Index*) fica num perfil Maven separado
  (`-Pcheckerframework`), corrido pelo pre-commit. É mais rigoroso e mais lento. Por enquanto é
  **informativo**: usa `-Awarns`, por isso mostra avisos mas não falha.
- As anotações (`jspecify`, `checker-qual`) são dependências com `scope` `provided`: só são
  precisas para compilar e não vão para o jar, como exige o ADR-001.
- Nos testes que passam `null` de propósito usa-se `@SuppressWarnings({"NullAway", "nullness"})`.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Só o SpotBugs** | Encontra menos casos e não usa anotações para distinguir o que pode ser `null`. |
| **Checker Framework a falhar o build** | É o mais rigoroso, mas deu 12 avisos no código existente (alguns falsos positivos nos testes). Corrigi-los a todos não cabia no prazo. |
| **Usar `Optional` em todo o lado** | Já é usado nos retornos (`CommandRunner`), mas não serve para parâmetros e campos. |
| **Anotações `javax.annotation` (JSR-305)** | Abandonadas; o JSpecify é o padrão atual, suportado pelo NullAway. |

## Consequências

- ✅ Um possível `null` não tratado falha o build, como uma violação de estilo.
- ✅ O jar continua sem dependências de runtime.
- ✅ Os projetos gerados têm a mesma configuração: o `pom.xml.tmpl` inclui o NullAway (com
  `AnnotatedPackages` igual ao pacote do projeto) e o perfil `checkerframework`, usados pelos hooks
  de pre-commit do template.
- ❌ A compilação precisa de várias opções `-J--add-exports` no `pom.xml`, porque o Error Prone usa
  partes internas do compilador do Java.
- ❌ O Checker Framework não impede o merge; os seus avisos podem acumular-se (ver
  [limitações](../limitacoes.md)).
