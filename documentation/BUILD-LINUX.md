# Linux Build Guide / Guia de Compilação no Linux

## Requisitos

1. **JDK 17, JDK 21 ou JDK 26** instalado (OpenJDK, Eclipse Temurin, etc.).
2. `JAVA_HOME` configurado ou `java` disponível no `PATH`.

Verifique no terminal:
```bash
java -version
```

## Compilação e Geração de JARs

A partir da raiz do projeto:

```bash
chmod +x mvnw scripts/build-linux.sh scripts/build-all.sh
./scripts/build-linux.sh
```

Para compilar, testar, organizar `dist/` **e instalar no repositório Maven local (`~/.m2/repository`)**:

```bash
./scripts/build-all.sh
```

> **Detecção automática de ambiente sem interface gráfica (headless)**:
> Se a variável `DISPLAY` não estiver definida (ex.: servidores SSH, containers Docker ou CI), o script ativa automaticamente o perfil `-Pheadless`.

## Execução Direta com Maven Wrapper

```bash
# Ambiente desktop (com X11/Wayland)
./mvnw clean package

# Ambiente sem monitor (CI / servidor)
./mvnw -Pheadless clean package

# Instalar localmente para outros projetos Maven
./mvnw -Pheadless clean install
```

## Testando em Múltiplos JDKs (17, 21 e 26)

```bash
JAVA_HOME=/caminho/para/jdk-17 ./mvnw -Pheadless clean test-compile
JAVA_HOME=/caminho/para/jdk-21 ./mvnw -Pheadless clean test-compile
JAVA_HOME=/caminho/para/jdk-26 ./mvnw -Pheadless clean test-compile
```
