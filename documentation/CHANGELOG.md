# Changelog — SwingX Modern

Todas as alterações notáveis desta modernização do **SwingX Modern (2.3-SNAPSHOT)** estão documentadas abaixo.

---

## [2.3-SNAPSHOT] — Modernização Completa Multi-IDE, Multi-JDK e FlatLaf

### Compatibilidade Java 17, 21 e 26
- Configurado `maven.compiler.release=17` no `pom.xml` raiz com codificação UTF-8 explícita, gerando bytecode compatível com Java 17 em JDK 17, JDK 21 e JDK 26.
- Atualizada regra do `maven-enforcer-plugin` de faixa restrita para `[17,)`, permitindo compilação e execução em JDK 17, 21 e 26+.
- Removidas chamadas descontinuadas/removidas a `AccessController.doPrivileged` em `LookAndFeelAddons` e `RolloverProducer` (essencial para compatibilidade com JDK 24/26).
- Substituído `Class.newInstance()` obsoleto por `getDeclaredConstructor().newInstance()` em `LookAndFeelAddons`.
- Atualizado `JavaBeanProcessor` (`swingx-mavensupport`) para declarar `SourceVersion.latestSupported()`.

### Build Maven, Empacotamento e Automação
- Adicionado **Maven Wrapper oficial** (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/*` com Maven 3.9.9) para compilações reproduzíveis sem exigir Maven pré-instalado.
- Corrigido o módulo **`swingx-all`** substituindo plugins legados (`maven-dependency-plugin:2.4`, `build-helper-maven-plugin:1.4`, presos ao perfil `jvnet-release`) pelo `maven-shade-plugin:3.6.0` no ciclo `package` padrão, gerando JAR agregado funcional com `META-INF/services/*` mesclados e `META-INF/MANIFEST.MF` com entradas `Java-Bean: True`.
- Adicionada geração automática de JARs de fontes (`-sources.jar` via `maven-source-plugin:3.3.1`) e Javadoc (`-javadoc.jar` via `maven-javadoc-plugin:3.12.0`).
- Desativados repositórios legados `jvnet-nexus-releases`/`jvnet-nexus-snapshots` que causavam falhas SSL (`PKIX path building failed`).
- Corrigido escopo explícito `<scope>test</scope>` para `junit-jupiter` e `assertj-core` em `swingx-autocomplete/pom.xml`.
- Movido `spotless-maven-plugin` da fase padrão `verify` para perfil opt-in `-Pformat` (evitando alterações inesperadas no código durante compilações normais).
- Adicionado perfil `-Pheadless` configurando `-Djava.awt.headless=true` e excluindo testes marcados com `@Visual` (`@Tag("visual")`).
- Criados scripts portáveis com caminhos relativos para Linux e Windows: `scripts/build-linux.sh`, `scripts/build-windows.bat`, `scripts/build-all.sh`, `scripts/build-all.bat` (e atalhos na raiz) gerando a estrutura `dist/`.
- Atualizado CI `.github/workflows/maven.yml` para testar a matriz Java `[17, 21, 26]` com `./mvnw -Pheadless verify`.

### Compatibilidade Multi-IDE (Apache NetBeans & Eclipse IDE)
- Removidas referências fixas a JDKs locais (`Temurin_17.0.21.1_2`, `JDK_1.8`) de todos os arquivos `nb-configuration.xml` para abertura limpa em qualquer máquina.
- Corrigido bug crítico em `JavaBeanProcessor`: nomes de entradas no `META-INF/MANIFEST.MF` agora usam separador de caminho `/` (`org/jdesktop/swingx/JXTable.class`) em vez de pontos, restaurando o reconhecimento automático dos componentes na Palette do NetBeans.
- Adicionada anotação `@JavaBean` em componentes públicos que não a possuíam (`JXColorSelectionButton`, `JXComboBox`, `JXFormattedTextField`, `JXTableHeader`).
- Criadas 9 classes `BeanInfo` ausentes em `swingx-beaninfo`: `JXStatusBarBeanInfo`, `JXComboBoxBeanInfo`, `JXLoginPaneBeanInfo`, `JXColorSelectionButtonBeanInfo`, `JXGradientChooserBeanInfo`, `JXMultiThumbSliderBeanInfo`, `JXRootPaneBeanInfo`, `JXTableHeaderBeanInfo`, `JXTipOfTheDayBeanInfo`.
- Enriquecidos 7 `BeanInfo` existentes (`JXTable`, `JXTreeTable`, `JXDatePicker`, `JXMonthView`, `JXSearchField`, `JXList`, `JXHeader`) com nomes amigáveis, descrições, `isContainer` e propriedades preferenciais.
- Criados ícones PNG transparentes 16x16 e 32x32 para todos os 15 componentes prioritários da Palette do NetBeans.

### Integração FlatLaf (`swingx-flatlaf`)
- Criado novo módulo opcional `swingx-flatlaf` (com dependência opcional `com.formdev:flatlaf:3.8`), mantendo total independência para aplicações que não utilizam FlatLaf.
- Implementados `FlatLookAndFeelAddons` (auto-registrado via `@MetaInfServices`), `FlatSwingXSupport`, `FlatThemeColors`, `FlatVectorIcons`, `FlatTaskPaneUI`, `FlatStatusBarUI` e `FlatHeaderUI`.
- Suporte completo a `FlatLightLaf`, `FlatDarkLaf`, `FlatIntelliJLaf` e `FlatDarculaLaf`, com troca de tema em tempo real (`FlatSwingXSupport.switchTheme(...)`) sem reiniciar a aplicação e zebra striping adaptativa em tabelas.

### Modernização de Calendário (`java.time`)
- Criado `JavaTimeDateAdapter` em `org.jdesktop.swingx.calendar` para conversão segura entre `java.util.Date` e `java.time.LocalDate` / `LocalDateTime`.
- Adicionados métodos não-destrutivos em `JXDatePicker` (`getLocalDate`, `setLocalDate`, `getLocalDateTime`, `setLocalDateTime`) e `JXMonthView` (`getSelectionLocalDate`, `setSelectionLocalDate`, `getSelectionLocalDates`), mantendo 100% das APIs `java.util.Date`.

### Demonstrações Corporativas
- Adicionadas novas demonstrações em `swingx-demos-content` (`org.jdesktop.swingx.demos.modern`):
  - `EnterpriseTableDemo` (tabela corporativa com Código, Descrição, Categoria, Quantidade, Valor e Situação, busca em tempo real, ordenação e alternância de tema);
  - `ChartOfAccountsTreeTableDemo` (Plano de Contas hierárquico em `JXTreeTable` com expansão/recolhimento e totais);
  - `ModernShowcaseDemo` (vitrine integrada com troca ao vivo entre os 4 temas FlatLaf).

### Testes Automatizados (JUnit 5)
- Atualizadas anotações `@Visual` e `@Issue` (`swingx-testsupport`) para meta-anotações JUnit 5 com `@Retention(RUNTIME)` e `@Tag("visual")` / `@Tag("issue")`.
- Adicionados novos conjuntos de testes JUnit 5:
  - `FlatLafIntegrationTest` (`swingx-flatlaf`);
  - `ModernComponentsRegressionTest` (`swingx-core`);
  - `PaletteBeanInfoVerificationTest` (`swingx-beaninfo`).

### Documentação
- Criada documentação completa em português e inglês: `README.md`, `README-PT-BR.md`, `BUILD.md`, `BUILD-WINDOWS.md`, `BUILD-LINUX.md`, `NETBEANS.md`, `ECLIPSE.md`, `FLATLAF.md`, `PALETTE-NETBEANS.md`, `MIGRATION.md` e `CHANGELOG.md` (espelhada também em `documentation/`).
