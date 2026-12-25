# SwingX Modern (2.3-SNAPSHOT)

O **SwingX Modern** é uma versão profundamente modernizada da biblioteca Java Swing multimódulo SwingX, preservando 100% dos pacotes `org.jdesktop.swingx`, assinaturas públicas e compatibilidade de API, enquanto adiciona suporte completo a **Java 17, 21 e 26**, **Apache NetBeans**, **Eclipse IDE**, **Windows e Linux**, **integração opcional com FlatLaf**, **Palette e GUI Builder do NetBeans**, **JUnit 5** e **Maven Wrapper**.

> For English documentation, see [`README.md`](README.md).

---

## Principais Recursos

- **Compatibilidade com Java 17, 21 e 26**: Compilação com `maven.compiler.release = 17` e regra do Maven Enforcer `[17,)`, gerando bytecode compatível com Java 17 em qualquer JDK moderno.
- **Preservação Integral de API**: Mantém pacotes `org.jdesktop.swingx.*`, construtores, eventos e propriedades JavaBeans existentes.
- **Integração Opcional com FlatLaf (`swingx-flatlaf`)**: Suporte nativo para `FlatLightLaf`, `FlatDarkLaf`, `FlatIntelliJLaf` e `FlatDarculaLaf`, descoberta automática via `ServiceLoader`, ícones vetoriais HiDPI, cores derivadas dos tokens do Look and Feel e **troca de tema em tempo de execução sem reiniciar a aplicação**.
- **Pronto para NetBeans Palette e GUI Builder**: Manifesto `META-INF/MANIFEST.MF` corrigido para o padrão JavaBeans (`org/jdesktop/swingx/JX*.class`), classes `BeanInfo` completas, ícones 16x16 e 32x32 e construtores sem argumentos verificados.
- **Adaptadores `java.time` no Calendário**: `JavaTimeDateAdapter` e métodos `LocalDate`/`LocalDateTime` em `JXDatePicker` e `JXMonthView` mantendo total compatibilidade com `java.util.Date`.
- **Multi-IDE e Multiplataforma**: Importação direta pelo `pom.xml` raiz no Apache NetBeans e no Eclipse IDE, com `mvnw` / `mvnw.cmd` e scripts para Linux e Windows.
- **Distribuição Completa**: Geração automática dos JARs, `-sources.jar`, `-javadoc.jar`, `swingx-all` agregado e exemplos funcionais organizados em `dist/`.

---

## Compilação Rápida

### Linux
```bash
./scripts/build-linux.sh
# Ou compilação completa + instalação no repositório Maven local (~/.m2):
./scripts/build-all.sh
```

### Windows
```bat
scripts\build-windows.bat
REM Ou compilação completa + instalação no repositório Maven local:
scripts\build-all.bat
```

Os artefatos compilados são organizados automaticamente em:
- `dist/jars/` — JARs de todos os módulos + `swingx-all` + `swingx-flatlaf`
- `dist/sources/` — JARs de código-fonte (`-sources.jar`)
- `dist/javadoc/` — JARs de documentação Javadoc (`-javadoc.jar`)
- `dist/examples/` — Demonstrações compiladas
- `dist/documentation/` — Documentação completa e licença

---

## Como Utilizar em Outro Projeto Maven

Primeiro, instale os módulos no seu repositório local com `./scripts/build-all.sh` (Linux) ou `scripts\build-all.bat` (Windows), ou via `./mvnw install`.

Em seguida, adicione ao `pom.xml` do seu projeto Swing:

```xml
<dependencies>
  <!-- Núcleo SwingX -->
  <dependency>
    <groupId>com.github.wumpz.swingx</groupId>
    <artifactId>swingx-core</artifactId>
    <version>2.3-SNAPSHOT</version>
  </dependency>

  <!-- Opcional: integração com FlatLaf -->
  <dependency>
    <groupId>com.github.wumpz.swingx</groupId>
    <artifactId>swingx-flatlaf</artifactId>
    <version>2.3-SNAPSHOT</version>
  </dependency>
  <dependency>
    <groupId>com.formdev</groupId>
    <artifactId>flatlaf</artifactId>
    <version>3.8</version>
  </dependency>
</dependencies>
```

Se preferir um único JAR agregado contendo os módulos principais e BeanInfo:

```xml
<dependency>
  <groupId>com.github.wumpz.swingx</groupId>
  <artifactId>swingx-all</artifactId>
  <version>2.3-SNAPSHOT</version>
</dependency>
```

---

## Executando a Demonstração Empresarial

```bash
./mvnw -pl swingx-demos/swingx-demos-content exec:java \
  -Dexec.mainClass=org.jdesktop.swingx.demos.modern.ModernShowcaseDemo
```

Demonstrações individuais incluídas:
- `org.jdesktop.swingx.demos.modern.EnterpriseTableDemo` — `JXTable` empresarial (Código, Descrição, Categoria, Quantidade, Valor, Situação, busca instantânea, filtros, ordenação e visibilidade de colunas)
- `org.jdesktop.swingx.demos.modern.ChartOfAccountsTreeTableDemo` — `JXTreeTable` de Plano de Contas hierárquico com edição e totalização automática
- `org.jdesktop.swingx.demos.modern.ModernShowcaseDemo` — Vitrine completa com troca de temas FlatLaf em tempo real

---

## Índice da Documentação

- [`BUILD.md`](BUILD.md) — Guia completo de compilação, testes e empacotamento
- [`BUILD-LINUX.md`](BUILD-LINUX.md) — Guia específico para Linux
- [`BUILD-WINDOWS.md`](BUILD-WINDOWS.md) — Guia específico para Windows
- [`NETBEANS.md`](NETBEANS.md) — Como abrir, compilar e testar no Apache NetBeans
- [`PALETTE-NETBEANS.md`](PALETTE-NETBEANS.md) — Como adicionar os componentes SwingX à Palette do NetBeans
- [`ECLIPSE.md`](ECLIPSE.md) — Como importar e compilar no Eclipse IDE
- [`FLATLAF.md`](FLATLAF.md) — Integração detalhada com FlatLaf e troca de temas
- [`MIGRATION.md`](MIGRATION.md) — Guia de migração e desenvolvimento de novos componentes
- [`CHANGELOG.md`](CHANGELOG.md) — Histórico das modernizações realizadas
