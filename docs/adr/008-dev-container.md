# ADR-008: Dev Container para isolar o desenvolvimento (pessoas e agentes)

- **Estado:** Aceite
- **Data:** 2026-12-05

## Contexto

O `harness/Dockerfile` (ADR-003) isola o **build** e a **execução** da harness, mas não o
**desenvolvimento**. Um agente (Claude, Codex, Cursor, ...) que trabalhe no repositório corre na
máquina do programador, com as suas ferramentas e permissões: vê todos os ficheiros pessoais, as
chaves SSH e as credenciais. Também depende das versões de Java e Maven que cada um tem instaladas.

## Decisão

Acrescentar um **Dev Container** em `.devcontainer/`:

- `Dockerfile`: parte da **mesma imagem** da fase de build (`maven:3.9.11-eclipse-temurin-21`) e
  acrescenta as ferramentas do `Makefile` e dos hooks (`git`, `make`, `xmllint`, `perl`,
  `pre-commit`). Trabalha com o utilizador `ubuntu`, não como root.
- `devcontainer.json`: no VS Code, **"Dev Containers: Reopen in Container"** abre o projeto dentro
  do contentor. Ao criar o contentor, corre `make hooks && make build`.

O editor, o terminal e qualquer agente lançado nesse terminal passam a correr **dentro do
contentor**. Só a pasta do projeto é partilhada com o computador.

## Alternativas consideradas

| Alternativa | Porque não |
|---|---|
| **Usar o `harness/Dockerfile`** | A imagem final só tem o JRE (sem Maven nem Git), de propósito: serve para correr, não para desenvolver. |
| **Imagem `mcr.microsoft.com/devcontainers/java`** | Funciona, mas é outra imagem base. Usar a da fase de build garante que o build no contentor é igual ao do CI. |
| **Máquina virtual (Vagrant)** | Isolamento mais forte, mas mais pesada e sem integração direta com o editor. |
| **Só documentar o risco** | Era o que havia; o Dev Container resolve a maior parte do problema com dois ficheiros. |

## Consequências

- ✅ O agente só vê a pasta do projeto: não tem acesso aos ficheiros pessoais nem a `/root`.
- ✅ Todos (pessoas, agentes e CI) usam o mesmo Java 21 e Maven 3.9.11.
- ✅ Os hooks e o `harness.jar` ficam prontos ao abrir o contentor; o `doctor` dá 0 falhas.
- ❌ O isolamento não é total: a rede está aberta e o VS Code passa para o contentor as credenciais
  do Git e o agente SSH do computador (comportamento normal dos Dev Containers).
- ❌ Dentro do contentor não há Docker, por isso `make docker` não funciona (o `doctor` avisa).
- ❌ É preciso ter o Docker e a extensão "Dev Containers" do VS Code.
