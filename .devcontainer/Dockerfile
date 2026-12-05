# Ambiente de desenvolvimento (Dev Container) para pessoas e agentes.
# Usa a mesma imagem da fase de build do harness/Dockerfile, para o build ser igual ao do CI.
FROM maven:3.9.11-eclipse-temurin-21

# Ferramentas usadas pelo Makefile e pelos hooks de pre-commit.
RUN apt-get update \
    && apt-get install -y --no-install-recommends git make libxml2-utils perl pre-commit \
    && rm -rf /var/lib/apt/lists/*

# Trabalhar com o utilizador "ubuntu" (já existe na imagem), não como root.
# A imagem do Maven guarda a configuração em /root; passa a ser na pasta do utilizador.
ENV MAVEN_CONFIG=/home/ubuntu/.m2
USER ubuntu
