# Eclipse IDE Guide — SwingX Modern

Guia completo para importar, compilar, testar e desenvolver com o **SwingX Modern** no **Eclipse IDE** (2024-03 ou superior, com m2e integrado), no Windows e no Linux.

---

## 1. Pré-requisitos

- **Eclipse IDE for Java Developers** ou **Eclipse IDE for Enterprise Java and Web Developers** (versão 2024-03 ou mais recente);
- **JDK 17, JDK 21 ou JDK 26** (Eclipse Temurin / OpenJDK) configurado em `Window > Preferences > Java > Installed JREs`;
- **Maven integrado (m2e)** — já vem instalado por padrão no Eclipse.

---

## 2. Importação do Projeto Multimódulo

1. Abra o Eclipse IDE.
2. Acesse **File > Import...**.
3. Expanda **Maven** e selecione **Existing Maven Projects**.
4. Clique em **Next**.
5. Em **Root Directory**, clique em **Browse...** e selecione a pasta raiz do SwingX Modern (a que contém o `pom.xml` principal).
6. O Eclipse listará automaticamente todos os módulos:
   - `swingx-project` (POM raiz)
   - `swingx-mavensupport`
   - `swingx-testsupport`
   - `swingx-common`
   - `swingx-autocomplete`
   - `swingx-action`
   - `swingx-painters`
   - `swingx-graphics`
   - `swingx-plaf`
   - `swingx-core`
   - `swingx-traversal`
   - `swingx-beaninfo`
   - `swingx-flatlaf`
   - `swingx-all`
   - `swingx-demos` (e submódulos)
7. Mantenha todos os projetos selecionados e clique em **Finish**.
8. Aguarde o Eclipse concluir o download das dependências e a compilação inicial do workspace.

---

## 3. Configuração do JDK e Execution Environment

O projeto compila com `maven.compiler.release=17`, garantindo bytecode Java 17 mesmo quando você executa o Eclipse no JDK 21 ou JDK 26:

1. Vá em **Window > Preferences > Java > Installed JREs**.
2. Certifique-se de que um JDK 17, 21 ou 26 esteja marcado como padrão.
3. Vá em **Window > Preferences > Java > Installed JREs > Execution Environments**.
4. Selecione **JavaSE-17** e marque o JDK 17 (ou 21/26 compatível) à direita.
5. Caso o Eclipse exiba avisos de configuração desatualizada após clonar:
   - Selecione todos os projetos no **Package Explorer**;
   - Clique com o botão direito > **Maven > Update Project...** (`Alt+F5`);
   - Marque **Force Update of Snapshots/Releases** se necessário e clique em **OK**.

---

## 4. Compilação pelo Eclipse

### Opção A: Via Maven Run Configuration
1. Clique com o botão direito no projeto raiz `swingx-project`.
2. Escolha **Run As > Maven build...**.
3. Em **Goals**, informe:
   - `clean package` (gera todos os JARs, `-sources.jar` e `-javadoc.jar`, executando os testes); ou
   - `clean package -Pheadless` (ambiente sem interface gráfica ou para pular testes interativos `@Visual`); ou
   - `clean install -DskipTests` (instalação rápida no repositório Maven local `~/.m2/repository`).
4. Clique em **Run**.

### Opção B: Via Terminal integrado com Maven Wrapper
No terminal do Eclipse (ou terminal do sistema), execute:

- **Linux / macOS**:
  ```bash
  ./mvnw clean package
  ```
- **Windows**:
  ```bat
  mvnw.cmd clean package
  ```

---

## 5. Execução de Testes Automatizados (JUnit 5)

O SwingX Modern utiliza **JUnit 5 (Jupiter)**.

1. Abra qualquer classe de teste, por exemplo:
   - `org.jdesktop.swingx.ModernComponentsRegressionTest` (`swingx-core`)
   - `org.jdesktop.swingx.plaf.flatlaf.FlatLafIntegrationTest` (`swingx-flatlaf`)
   - `org.jdesktop.swingx.PaletteBeanInfoVerificationTest` (`swingx-beaninfo`)
2. Clique com o botão direito no arquivo ou no pacote `src/test/java`.
3. Selecione **Run As > JUnit Test**.

Para rodar testes filtrando a tag `@Visual` em ambientes headless via Maven:
```bash
./mvnw test -Pheadless
```

---

## 6. Execução das Demonstrações

Para executar as demonstrações modernas com suporte a FlatLaf e troca de temas em tempo real:

1. Localize uma das classes no projeto `swingx-demos-content`:
   - `org.jdesktop.swingx.demos.modern.ModernShowcaseDemo`
   - `org.jdesktop.swingx.demos.modern.EnterpriseTableDemo`
   - `org.jdesktop.swingx.demos.modern.ChartOfAccountsTreeTableDemo`
2. Clique com o botão direito na classe > **Run As > Java Application**.

---

## 7. Resolução de Problemas Comuns no m2e

### Processamento de anotações (`@JavaBean` e `@MetaInfServices`)
O SwingX utiliza dois processadores de anotações em tempo de compilação:
- `org.jdesktop.beans.JavaBeanProcessor` (em `swingx-mavensupport`) para gerar `META-INF/MANIFEST.MF` com entradas `Java-Bean: True`;
- `org.kohsuke.metainf-services` para gerar arquivos `META-INF/services/*` (como o registro de `FlatLookAndFeelAddons`).

Se o Eclipse não executar o processamento de anotações incrementalmente:
1. Instale o conector **m2e-apt** no Eclipse Marketplace (ou ative **Window > Preferences > Maven > Annotation Processing > Automatically configure JDT APT**).
2. Execute **Maven > Update Project...** (`Alt+F5`).
3. Para empacotamento final de distribuição, sempre execute `./mvnw clean package` (ou `./scripts/build-all.sh` / `scripts\build-all.bat`), que executa todo o ciclo de vida Maven completo, incluindo `maven-shade-plugin` em `swingx-all`.

### Codificação UTF-8 no Windows
Os arquivos do projeto estão em **UTF-8**. Caso o Eclipse no Windows use `Cp1252`:
- Vá em **Window > Preferences > General > Workspace** e defina **Text file encoding** para **UTF-8**.

---

## 8. Usando os JARs do SwingX Modern em Outro Projeto Eclipse

### Projeto Maven no Eclipse
Após rodar `./mvnw install`, adicione ao `pom.xml` do seu projeto:

```xml
<dependencies>
    <dependency>
        <groupId>com.github.wumpz.swingx</groupId>
        <artifactId>swingx-all</artifactId>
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

### Projeto Java Clássico (sem Maven)
1. Clique com o botão direito no seu projeto > **Build Path > Configure Build Path...**.
2. Na aba **Libraries**, selecione **Classpath** e clique em **Add External JARs...**.
3. Adicione `dist/jars/swingx-all-2.3-SNAPSHOT.jar` (e opcionalmente `dist/jars/swingx-flatlaf-2.3-SNAPSHOT.jar` + `flatlaf-3.8.jar`).
4. (Opcional) Associe `dist/sources/swingx-all-2.3-SNAPSHOT-sources.jar` como **Source attachment** e `dist/javadoc/` como **Javadoc location** para autocompletar e documentação inline.
