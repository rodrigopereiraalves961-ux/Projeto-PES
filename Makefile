# Atalhos para os comandos mais usados (para pessoas e para o agente).

.PHONY: help verify build run docker hooks lint clean

# Escrever só "make" mostra esta lista.
.DEFAULT_GOAL := help

## Mostra os comandos disponíveis
help:
	@awk '/^## /{desc=substr($$0,4); next} /^[a-z]+:/{if(desc){split($$0,t,":"); printf "  %-8s %s\n", t[1], desc}} {desc=""}' $(MAKEFILE_LIST)

## Corre o pipeline completo
verify:
	cd harness && mvn -B verify

## Gera o harness.jar sem correr os testes
build:
	cd harness && mvn -B -q clean package -DskipTests

## Corre a harness (ex.: make run ARGS=help)
run: build
	java -jar harness/target/harness.jar $(ARGS)

## Constrói a imagem Docker
docker:
	docker build -t harness harness

## Instala os hooks de pre-commit neste repositório (requer o pre-commit)
hooks:
	pre-commit install

## Corre os hooks de pre-commit em todos os ficheiros
lint:
	pre-commit run --all-files

## Apaga a pasta target
clean:
	cd harness && mvn -B -q clean
