# ADR-006: Checkstyle, SpotBugs e JaCoCo a falhar o build

- **Estado:** Aceite
- **Data:** 2026-11-26

## Contexto

O enunciado pede validação de qualidade, análise estática e regras de qualidade. A harness vai ser
alterada por pessoas e por agentes. Os agentes produzem código rapidamente, mas nem sempre com o
estilo ou os testes que se esperam. As regras têm de ser verificadas por máquinas e não só
recomendadas.

## Decisão

Ligar três ferramentas às fases do Maven, para `mvn verify` falhar em qualquer violação:

| Ferramenta | Fase | Regra |
|---|---|---|
| **Checkstyle 14** com `google_checks.xml` | `validate` | Google Java Style; avisos contam como erros (`violationSeverity=warning`); inclui os testes |
| **JaCoCo** | `test` / `verify` | cobertura de linhas ≥ 80% |
| **SpotBugs** | `verify` | esforço `Max`, limiar `Low`: qualquer bug encontrado falha |

O mesmo comando (`mvn verify` / `make verify`) corre localmente, no Docker, no CI e na release. O
template gera projetos com as mesmas regras.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Só relatórios, sem falhar o build** | Ninguém os lê; as regras deixavam de ser cumpridas. |
| **PMD** | Sobrepõe-se em parte ao Checkstyle e ao SpotBugs; três ferramentas já cobrem estilo, bugs e testes. |
| **SonarQube / SonarCloud** | Precisa de um servidor ou de uma conta externa; mais difícil de reproduzir. |
| **Cobertura de 100%** | Obrigaria a testes artificiais (por exemplo, para o tempo esgotado de um processo). 80% é um limite comum e realista. |
| **Regras próprias do Checkstyle** | Discutir regras de estilo gasta tempo. As da Google são conhecidas e documentadas. |

## Consequências

- ✅ Um agente recebe uma indicação clara ("BUILD FAILURE" com a linha e a regra) e pode corrigir
  sozinho.
- ✅ O código tem um estilo uniforme independentemente de quem o escreveu.
- ✅ Apanharam erros reais durante o projeto: imports fora de ordem e Javadoc em falta (Checkstyle no
  CI), cobertura em falta numa classe sem testes (JaCoCo) e um possível `null` no `ProjectGenerator`
  (SpotBugs).
- ❌ O Checkstyle da Google é exigente (Javadoc em todas as classes públicas, a primeira frase com
  maiúscula), o que torna as primeiras alterações mais lentas.
- ❌ A cobertura mede linhas executadas, não a qualidade dos testes.
- O `AGENTS.md` proíbe alterar estes limites para fazer o build passar.
