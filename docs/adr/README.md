# Decisões técnicas (ADRs)

Cada ficheiro regista uma decisão importante: o contexto, a decisão, as alternativas consideradas e
as consequências. O formato segue os *Architecture Decision Records* de Michael Nygard.

Uma decisão aceite não se apaga: se mudar, escreve-se um ADR novo que a substitui e o antigo passa a
"Substituído por ADR-00X".

| ADR | Decisão | Estado |
|---|---|---|
| [001](001-java-sem-dependencias.md) | Ferramenta em Java 21 puro, sem dependências de runtime | Aceite |
| [002](002-templates-com-indice.md) | Templates com marcadores `{{...}}` e um índice `files.txt` | Aceite |
| [003](003-docker-multi-stage.md) | Docker multi-stage com utilizador sem privilégios | Aceite |
| [004](004-processo-git.md) | Branches por membro, Pull Requests, `main` protegido e tags SemVer | Aceite |
| [005](005-doctor-e-json.md) | `doctor` com FAIL/WARN e saída JSON estável para agentes | Aceite |
| [006](006-ferramentas-de-qualidade.md) | Checkstyle, SpotBugs e JaCoCo a falhar o build | Aceite |
| [007](007-nullaway-e-checker-framework.md) | NullAway no build e Checker Framework informativo | Aceite |
| [008](008-dev-container.md) | Dev Container para isolar o desenvolvimento (pessoas e agentes) | Aceite |
