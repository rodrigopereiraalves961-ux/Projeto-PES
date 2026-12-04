# ADR-001: Ferramenta em Java 21 puro, sem dependências de runtime

- **Estado:** Aceite
- **Data:** 2026-11-28

## Contexto

A harness é uma ferramenta de linha de comandos que tem de correr em qualquer máquina de
desenvolvimento e dentro de um contentor. Precisa de ler argumentos, escrever ficheiros, correr
outros programas e produzir JSON. O grupo conhece Java e Maven das outras cadeiras, e o template gera
projetos Java/Maven.

## Decisão

Escrever a harness em **Java 21** usando **apenas a biblioteca standard**. O resultado é um único
`harness.jar` que só precisa de `java -jar`. A única dependência é o JUnit, com `scope` `test`.

- Os argumentos são lidos à mão pelo `Cli` e por cada comando (interface `Contract`).
- O JSON do `doctor` é escrito à mão, com escape dos caracteres especiais.
- Os outros programas são corridos com `ProcessBuilder`.

Java 21 é uma versão LTS (suporte longo), está disponível em todas as imagens e ferramentas usadas
e traz `record`, `switch` com setas e `Optional`, que tornam o código mais curto.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Picocli** (biblioteca de CLI) | Dá ajuda automática e validação de opções, mas com dois comandos e três opções não compensa uma dependência, nem um *fat jar* (que obrigaria ao `maven-shade-plugin`). |
| **Jackson / Gson** para JSON | Só se escreve um objeto simples; uma biblioteca de 2 MB para isso não se justifica. |
| **Script em Bash ou Python** | Mais rápido de escrever, mas mais difícil de testar com cobertura e de manter portável. Não permitia mostrar as mesmas práticas de qualidade que a harness impõe aos projetos gerados. |
| **Java 17** | Também é LTS e chegaria para este código, mas o 21 é mais recente e tem suporte durante mais tempo. |
| **Java 25** | LTS mais recente, mas mais novo do que as versões instaladas nas nossas máquinas; o 21 é o mais seguro para quem for usar a harness. |

## Consequências

- ✅ Distribuição simples: um jar de ~32 KB, sem conflitos de versões entre bibliotecas.
- ✅ Todo o código é nosso e coberto pelos nossos testes.
- ✅ Superfície de ataque menor (não há dependências com vulnerabilidades a acompanhar).
- ❌ Mais código à mão: o parsing de argumentos e o JSON têm de ser testados por nós.
- ❌ Se a CLI crescer muito (subcomandos, muitas opções), reavaliar o Picocli num ADR novo.
- Regra no `AGENTS.md`: uma dependência de runtime nova exige um ADR.
