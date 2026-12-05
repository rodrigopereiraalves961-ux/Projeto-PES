# ADR-004: Branches por membro, Pull Requests, `main` protegido e tags SemVer

- **Estado:** Aceite
- **Data:** 2026-11-28 (proteção do `main` e tags: 2026-12-03)

## Contexto

Somos dois a trabalhar no mesmo repositório, por vezes ao mesmo tempo, e com a ajuda de agentes. O
enunciado pede um processo de desenvolvimento rastreável e a entrega inclui o histórico, os branches
e as etiquetas. É preciso que o `main` funcione sempre e que se saiba quem mudou o quê e porquê.

## Decisão

- Cada membro trabalha no **seu branch** (`65654`, `65606`).
- As alterações entram no `main` por **Pull Request**. O `main` está **protegido**: exige os três
  checks do CI verdes. A revisão pelo outro membro é recomendada, mas não obrigatória (ver
  "Alternativas").
- **Commits pequenos**, um por passo (por exemplo, uma classe e depois os seus testes), com mensagens
  descritivas. As mensagens novas seguem o formato **Conventional Commits** (`feat:`, `fix:`,
  `docs:`, ...).
- **Hooks de pre-commit** verificam problemas simples antes de cada commit.
- As versões seguem **SemVer** e são marcadas com **tags anotadas** (`v1.0.0`). O push de uma tag
  publica a release (`release.yml`). Só um membro cria tags.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Todos no `main`** | Sem revisão nem CI antes da integração; um erro de um parte o trabalho do outro. |
| **Merge local sem PR** | Foi o que fizemos no início, mas não deixa registo da revisão nem garante que o CI passou antes do merge. |
| **Git Flow** (`develop`, `release/*`, `hotfix/*`) | Demasiado pesado para duas pessoas e um projeto com releases ocasionais. |
| **Branches por funcionalidade** (`feat/doctor`) | Mais limpo, mas com duas pessoas e trabalho sequencial um branch por membro foi suficiente. |
| **Rebase e *force push*** | Reescreve o histórico; num branch partilhado com o GitHub pode fazer perder trabalho. Preferimos `git merge origin/main`. |
| **Aprovação obrigatória do outro membro** | Esteve ativa, mas com duas pessoas bloqueava o merge sempre que o outro não estava disponível. O CI já garante a qualidade; a revisão passou a ser feita quando possível, sem bloquear. |

## Consequências

- ✅ Cada alteração no `main` tem um PR com o CI associado.
- ❌ Sem aprovação obrigatória, um membro pode fazer o merge do seu próprio PR sem revisão; a
  qualidade depende do CI e da revisão voluntária.
- ✅ A tag `v1.0.0` identifica exatamente o código da primeira release.
- ✅ Os ficheiros de cada membro ficam identificados no histórico (`git log`, `git blame`).
- ❌ Os branches por membro ficam desatualizados depois de cada merge e é preciso lembrar de fazer
  `git fetch` + `git merge origin/main`.
- ❌ As mensagens dos primeiros commits não seguem Conventional Commits (o formato foi adotado depois).
- ❌ A versão do `pom.xml` e a tag são sincronizadas à mão (ver [limitações](../limitacoes.md)).
