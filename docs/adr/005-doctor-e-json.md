# ADR-005: `doctor` com FAIL/WARN e saída JSON estável para agentes

- **Estado:** Aceite
- **Data:** 2026-11-30

## Contexto

Antes de trabalhar num projeto, uma pessoa ou um agente precisa de saber se o ambiente tem as
ferramentas necessárias. Quando falta algo, os erros do Maven ou do Docker são longos e pouco claros.
Um agente precisa de uma resposta que consiga ler sem ambiguidade.

## Decisão

O comando `harness doctor`:

- Corre uma lista de verificações (`Check`). Cada uma devolve um `CheckResult` com o nome, o estado,
  a mensagem e uma **dica de resolução** (`hint`).
- Usa três estados:
  - `OK`;
  - `FAIL` para o que é **obrigatório** (Java 21, Maven, Git): sem eles não é possível fazer build;
  - `WARN` para o que é **opcional** (Docker, Make): há alternativas (`mvn` diretamente).
- Termina com o código `1` se houver algum `FAIL` e `0` caso contrário, para poder ser usado em
  scripts e no CI.
- Com `--json` escreve um objeto `{"ok": ..., "checks": [{"name", "status", "message", "hint"}]}`.
  **Os nomes dos campos são um contrato**: só mudam numa versão MAJOR.
- Corre os programas através da interface `CommandRunner`. A implementação real usa
  `ProcessBuilder` com uma lista de argumentos (sem shell), um limite de 10 segundos e ignora o
  `stderr`.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Só OK/FALHA** | Faltar o Docker não impede o desenvolvimento; marcá-lo como falha faria o `doctor` falhar sem necessidade. |
| **Só texto** | Um agente teria de interpretar texto em português, que pode mudar. |
| **Script de shell** (`which mvn`) | Não é portável e não seria testado como o resto do código. |
| **Correr com `sh -c "..."`** | Mais simples de escrever, mas abre a porta a injeção de comandos e depende da shell. |

## Consequências

- ✅ O `AGENTS.md` diz ao agente para correr `doctor --json` antes de começar.
- ✅ Graças à interface `CommandRunner`, os testes usam *stubs* e não dependem do que está instalado.
- ✅ Acrescentar uma verificação é uma linha em `Checks.defaults`.
- ❌ Só verifica se as ferramentas existem, não a versão (exceto o Java).
- ❌ No Windows não encontra o `mvn.cmd` (ver [limitações](../limitacoes.md)).
