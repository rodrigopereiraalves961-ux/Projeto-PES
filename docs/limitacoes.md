# Limitações

O que a harness ainda não faz, ou faz com restrições, e como se poderia melhorar. Cada limitação
indica o impacto e uma possível evolução.

## Plataforma

| Limitação | Impacto | Evolução possível |
|---|---|---|
| **Testada só em Linux** (máquinas de desenvolvimento e GitHub Actions `ubuntu-24.04`). | Noutros sistemas pode haver diferenças não detetadas. | Acrescentar `windows-latest` e `macos-latest` ao CI (matriz). |
| **No Windows, o `doctor` não encontra o Maven.** O `ProcessBuilder` procura `mvn`, mas no Windows o ficheiro chama-se `mvn.cmd`. | O `doctor` diz `FALHA` para o Maven mesmo que esteja instalado. | Usar `mvn.cmd` quando `os.name` começar por "Windows". |
| **Os acentos dependem da codificação do terminal.** As mensagens estão em português e são escritas na codificação do sistema. | Num terminal que não use UTF-8 (por exemplo, a consola antiga do Windows) aparece `Utiliza??o`. | Forçar UTF-8 na saída ou ter mensagens sem acentos como alternativa. |
| **O `Makefile` precisa de `make` e de uma shell Unix.** | No Windows sem WSL ou Git Bash os atalhos não funcionam (os comandos `mvn` continuam a funcionar). | Os comandos Maven continuam a funcionar sozinhos (por exemplo `cd harness && mvn -B verify`). Documentá-los ao lado dos atalhos no README. |

## Comando `doctor`

| Limitação | Impacto | Evolução possível |
|---|---|---|
| **Só verifica se as ferramentas existem, não a versão** (exceto o Java). Um Maven 3.6 aparece como `OK`. | O projeto pode falhar com uma versão antiga, apesar do `doctor` dizer que está tudo bem. | Ler a versão da primeira linha e compará-la com um mínimo, como o `JavaVersionCheck` já faz. |
| **A verificação do Java quase nunca dá `FALHA`.** O jar é compilado para Java 21, por isso numa versão mais antiga o Java recusa-se a abri-lo antes de o `doctor` correr. | Quem tem Java 17 vê um erro `UnsupportedClassVersionError` em vez da mensagem amigável do `doctor`. | Um pequeno script de arranque (`harness.sh`) que verifique a versão antes de abrir o jar. |
| **O caso de "tempo esgotado" do `ProcessCommandRunner` não tem teste.** Exigia um programa que bloqueasse durante mais de 10 segundos. | Esse caminho do código não está coberto pela cobertura de testes. | Tornar o limite de tempo configurável e testar com um limite curto. |
| **Não verifica a rede nem o daemon do Docker.** Verifica `docker --version`, que funciona mesmo com o daemon parado. | O `doctor` diz `OK` e o `make docker` falha a seguir. | Usar `docker info`, que precisa do daemon a correr. |

## Comando `new` e template

| Limitação | Impacto | Evolução possível |
|---|---|---|
| **Há um único template** (`java-maven`). | Só cria projetos Java com Maven. | Uma opção `--template` e mais pastas em `templates/` (por exemplo Gradle ou Python). Hoje a pasta está fixa numa constante do `ProjectGenerator`; passaria a ser um parâmetro. |
| **Não atualiza projetos já criados.** Se o template melhorar, os projetos antigos ficam com a versão antiga. | Os projetos gerados vão ficando desatualizados. | Um comando `harness upgrade` que mostre as diferenças para o template atual. |
| **As versões no template estão fixas** (plugins, imagens Docker, actions). | Com o tempo ficam desatualizadas e podem ter falhas de segurança conhecidas. | Ativar o Dependabot ou o Renovate no template e neste repositório. |
| **O `harness new` não corre o `git init`**, só o sugere nos próximos passos. | Mais um passo manual para o utilizador. | Uma opção `--git` que inicialize o repositório e faça o primeiro commit. |
| **Os marcadores são substituições de texto simples**, sem condições nem ciclos. | Não dá para ter partes opcionais no template (por exemplo, "sem Docker"). | Se for preciso, usar um motor de templates. Ver o ADR sobre templates. |
| **O CI só verifica que o projeto gerado passa no `mvn verify`.** Não constrói a imagem Docker nem corre o CI do projeto gerado. | Um erro no `Dockerfile.tmpl` ou no `ci.yml.tmpl` só aparece quando alguém usar o projeto. | Acrescentar ao job `template` um `docker build` do projeto gerado e validar o `ci.yml` gerado (por exemplo com `actionlint`). |

## Build, CI/CD e processo

| Limitação | Impacto | Evolução possível |
|---|---|---|
| **A versão do `pom.xml` e a da tag são mantidas à mão.** Já aconteceu escrever `1.0,0` em vez de `1.0.0`. | Pode publicar-se uma release cujo jar diz uma versão diferente da tag. | O `release.yml` falhar se a tag não for `v` + a versão do pom, ou usar `mvn versions:set` a partir da tag. |
| **Os jobs do CI não têm limite de tempo** (por omissão, o GitHub deixa-os correr até 6 horas). | Um job bloqueado gasta minutos de Actions e atrasa o PR. Já aconteceu um job ficar bloqueado. | `timeout-minutes: 15` em cada job. |
| **O `dependency:go-offline` do Dockerfile não descarrega tudo.** Alguns plugins só são descarregados durante o `mvn verify`. | A cache de camadas do Docker é menos eficaz e o build precisa de rede. | Aceitável para o tamanho do projeto. Em alternativa, usar uma cache do BuildKit (`--mount=type=cache`) para `~/.m2`. |
| **A imagem Docker não é publicada.** Só o jar vai para a release. | Quem quiser usar a imagem tem de a construir (`make docker`). | Publicar no GitHub Container Registry (`ghcr.io`) no `release.yml`. |
| **O jar da release não é assinado.** | Não há forma de provar que o jar veio deste repositório. | Gerar um checksum SHA-256 e/ou uma atestação de proveniência (`actions/attest-build-provenance`). |
| **As regras do `AGENTS.md` só são recomendações.** Um agente pode ignorá-las. | Algumas regras (por exemplo, "não usar `System.out` fora de `App`") não são verificadas automaticamente. | As regras importantes já são garantidas pelo build e pelo CI (estilo, testes, cobertura, bugs e `null` com o NullAway). As restantes poderiam passar a regras do Checkstyle ou a testes de arquitetura (ArchUnit). |
| **Os hooks de pre-commit são opcionais.** Cada pessoa tem de correr `make hooks` e ter `xmllint` e `perl`. | Quem não os instalar só descobre os problemas mais tarde. O `doctor` não verifica estas ferramentas. | Correr o `pre-commit` também no CI e acrescentar `pre-commit` e `xmllint` ao `doctor` como opcionais. |
| **O Checker Framework só avisa.** Usa `-Awarns` e só corre no pre-commit, não no CI. Num build limpo dá 12 avisos (acessos a arrays no `ProjectGenerator`, `Map.get` no `TemplateRenderer` e campos de teste inicializados pelo JUnit). | Os avisos não impedem o merge e podem acumular-se. | Corrigir ou anotar os avisos e depois retirar o `-Awarns` e acrescentá-lo ao CI. |
| **O isolamento do agente é parcial.** O Dev Container só partilha a pasta do projeto, mas a rede está aberta e o VS Code passa para o contentor as credenciais do Git e o agente SSH. Fora do Dev Container, o agente não tem qualquer isolamento. | Um agente no contentor ainda pode aceder à internet e fazer push com as credenciais do programador. | Limitar a rede do contentor (`runArgs` com uma rede própria ou uma *firewall*) e desligar a partilha de credenciais. Usar as sandboxes dos próprios agentes (por exemplo, as permissões do Claude Code). |

## O que está fora do âmbito

- **Deployment para um servidor:** a harness é uma ferramenta de linha de comandos, por isso a
  "entrega contínua" é publicar o jar numa Release do GitHub, não fazer o deploy de um serviço.
- **Interface gráfica:** a harness é usada no terminal e por agentes, que leem texto e JSON.
