# Windows Build Guide / Guia de Compilação no Windows

## Requisitos

1. **JDK 17, JDK 21 ou JDK 26** instalado (ex.: Eclipse Temurin).
2. Variável de ambiente `JAVA_HOME` apontando para o diretório do JDK (ou `java.exe` disponível no `PATH`).

Verifique no Prompt de Comando (CMD) ou PowerShell:
```bat
echo %JAVA_HOME%
java -version
```

## Compilação e Geração de JARs

A partir da raiz do projeto:

```bat
scripts\build-windows.bat
```

Ou para compilar, testar, organizar `dist\` **e instalar no repositório Maven local** (`%USERPROFILE%\.m2\repository`):

```bat
scripts\build-all.bat
```

Os atalhos `build-windows.bat` e `build-all.bat` na raiz também executam os mesmos scripts com caminhos relativos.

## Execução Direta com Maven Wrapper

```bat
mvnw.cmd clean package
mvnw.cmd clean install
mvnw.cmd -Pheadless test
```

## Solução de Problemas no Windows

- **Erro `JAVA_HOME` não definido**: Configure `set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17` (ou JDK 21/26) nas Variáveis de Ambiente do Windows.
- **Execução no PowerShell**: Use `.\scripts\build-windows.bat` ou `.\mvnw.cmd clean package`.
- **Codificação UTF-8**: O `pom.xml` fixa `project.build.sourceEncoding=UTF-8`, garantindo compilação correta de acentos independentemente do codepage do Windows.
