# ADR-003: Docker multi-stage com utilizador sem privilégios

- **Estado:** Aceite
- **Data:** 2026-11-27

## Contexto

O enunciado pede um ambiente de execução reproduzível e isolado. Quem usa a harness pode não ter o
Java 21 nem o Maven instalados, ou ter outras versões. O build e a execução devem dar o mesmo
resultado em qualquer máquina, incluindo no CI.

## Decisão

Usar um **contentor Docker** com um `Dockerfile` de duas fases:

1. **build** (`maven:3.9.11-eclipse-temurin-21`): copia o `pom.xml`, descarrega as dependências
   (camada reaproveitada pela cache enquanto o pom não mudar), copia o código e corre **`mvn verify`**.
   A imagem só é criada se todas as verificações de qualidade passarem.
2. **runtime** (`eclipse-temurin:21.0.13.1_2-jre-noble`): só tem o JRE e o `harness.jar`, e corre com
   um **utilizador sem privilégios** (`harness`).

As versões das imagens são fixas, para o mesmo `Dockerfile` dar sempre o mesmo ambiente. O
`.dockerignore` exclui o `target/`, as configurações dos editores e o `.git/`. O template gera um
`Dockerfile` igual para cada projeto novo.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Uma só fase** (imagem do Maven) | A imagem final teria o JDK, o Maven e o código-fonte: maior e com mais superfície de ataque. |
| **Máquina virtual** (Vagrant) | Isolamento mais forte, mas muito mais pesada e lenta de arrancar. Não corre facilmente no GitHub Actions. |
| **Dev Containers / Nix** | Bons para o ambiente de desenvolvimento, mas dependem de um editor ou de uma ferramenta pouco conhecida. O Docker sozinho já cobre o requisito e é usado no CI. |
| **Tag `latest` nas imagens** | O build deixaria de ser reprodutível: a mesma linha daria imagens diferentes com o tempo. |
| **Correr como root** | Se algo correr mal dentro do contentor, um utilizador root tem mais poder sobre o sistema. |

## Consequências

- ✅ `docker build` + `docker run` funcionam numa máquina só com Docker.
- ✅ O job `docker` do CI garante que a imagem se constrói e arranca.
- ✅ A imagem final é pequena e não tem o código-fonte nem as ferramentas de build.
- ❌ As versões fixas têm de ser atualizadas à mão (ver [limitações](../limitacoes.md)).
- ❌ O `dependency:go-offline` não descarrega todos os plugins; o build ainda precisa de rede.
