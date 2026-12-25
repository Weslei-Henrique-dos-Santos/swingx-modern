# Migration & Developer Guide — SwingX Modern

Guia de migração para projetos existentes que utilizam **SwingX 1.6.x** ou **SwingX Modern 2.x** e desejam atualizar para o **SwingX Modern 2.3-SNAPSHOT**, além de boas práticas para estender a biblioteca.

---

## 1. Compatibilidade Garantida

O SwingX Modern 2.3-SNAPSHOT mantém **100% de compatibilidade de pacotes e API pública**:

- Todos os pacotes permanecem em `org.jdesktop.swingx.*` (e `org.jdesktop.beans.*`);
- Todos os nomes de classes (`JXTable`, `JXTreeTable`, `JXDatePicker`, `JXMonthView`, `JXTaskPane`, etc.), construtores, propriedades JavaBeans, interfaces e eventos existentes foram preservados;
- Nenhuma classe pública foi removida ou renomeada.

---

## 2. Atualizando de SwingX 1.6.x (org.swinglabs.swingx)

### Coordenadas Maven
Antes (SwingX 1.6.x legado, sem suporte a Java 17+):
```xml
<dependency>
    <groupId>org.swinglabs.swingx</groupId>
    <artifactId>swingx-all</artifactId>
    <version>1.6.5-1</version>
</dependency>
```

Depois (SwingX Modern 2.3-SNAPSHOT):
```xml
<dependency>
    <groupId>com.github.wumpz.swingx</groupId>
    <artifactId>swingx-all</artifactId>
    <version>2.3-SNAPSHOT</version>
</dependency>
```

### Mudanças importantes do Java 8 → Java 17/21/26
1. **Requisitos mínimos de runtime**: Java 17 (o bytecode é compilado com `--release 17`, executando sem alterações em JDK 17, JDK 21 e JDK 26).
2. **Remoção de `AccessController.doPrivileged`**: chamadas legadas do `SecurityManager` (removido definitivamente no JDK 24+) foram substituídas no núcleo do SwingX (`LookAndFeelAddons`, `RolloverProducer`), garantindo execução limpa no Java 26.
3. **Processamento de anotações JavaBeans**: `JavaBeanProcessor` agora declara `SourceVersion.latestSupported()` e gera `META-INF/MANIFEST.MF` com caminhos de classe em barra (`org/jdesktop/swingx/JX*.class`), corrigindo a importação na Palette do NetBeans.

---

## 3. Adotando `java.time.LocalDate` nos Componentes de Calendário

As APIs clássicas com `java.util.Date` (`getDate()`, `setDate(Date)`, `getSelectionDate()`) continuam funcionando normalmente. Quando desejar migrar gradualmente para `java.time`:

### `JXDatePicker`
```java
import java.time.LocalDate;
import org.jdesktop.swingx.JXDatePicker;

JXDatePicker picker = new JXDatePicker();
picker.setLocalDate(LocalDate.of(2026, 5, 15));
LocalDate dataSelecionada = picker.getLocalDate();
```

### `JXMonthView`
```java
import java.time.LocalDate;
import java.util.SortedSet;
import org.jdesktop.swingx.JXMonthView;

JXMonthView monthView = new JXMonthView();
monthView.setSelectionLocalDate(LocalDate.now());
LocalDate inicio = monthView.getSelectionLocalDate();
SortedSet<LocalDate> todasSelecionadas = monthView.getSelectionLocalDates();
```

### Conversão utilitária (`JavaTimeDateAdapter`)
```java
import java.time.ZoneId;
import org.jdesktop.swingx.calendar.JavaTimeDateAdapter;

ZoneId zone = picker.getTimeZone().toZoneId();
Date utilDate = JavaTimeDateAdapter.toDate(LocalDate.now(), zone);
LocalDate localDate = JavaTimeDateAdapter.toLocalDate(utilDate, zone);
```

---

## 4. Adotando FlatLaf em Aplicações Existentes

Se a sua aplicação hoje usa `Nimbus`, `WindowsLookAndFeel` ou `MetalLookAndFeel`:

1. Adicione `swingx-flatlaf` e `com.formdev:flatlaf` ao `pom.xml` (ou ao classpath).
2. Substitua a chamada de inicialização do Look and Feel no `main()` por:
   ```java
   FlatSwingXSupport.install(FlatSwingXSupport.FlatTheme.LIGHT);
   ```
3. (Opcional) Configure tabelas corporativas com:
   ```java
   FlatSwingXSupport.configureEnterpriseTable(minhaTabela);
   ```
   para que altura de linha, controle de colunas e zebrado acompanhem automaticamente temas claros e escuros.

Veja o guia completo em [FLATLAF.md](FLATLAF.md).

---

## 5. Guia para Desenvolver Novos Componentes no SwingX Modern

Ao contribuir ou estender o SwingX Modern:

1. **JavaBeans e NetBeans GUI Builder**:
   - Garanta um construtor público sem argumentos que não dependa de recursos externos;
   - Anote a classe pública do componente com `@JavaBean` (`org.jdesktop.beans.JavaBean`);
   - Crie uma classe `<Componente>BeanInfo` em `swingx-beaninfo` estendendo `BeanInfoSupport`, definindo `displayName`, `shortDescription`, `isContainer` e propriedades preferenciais;
   - Adicione ícones PNG transparentes `16x16` (`<Nome>16.png`) e `32x32` (`<Nome>32.png`) em `swingx-beaninfo/src/main/resources/org/jdesktop/swingx/resources/`.
2. **Suporte a Look and Feel e FlatLaf**:
   - Evite cores hardcoded (`Color.WHITE`, `Color.BLACK`, `new Color(...)`) no painting de componentes; consulte `UIManager.getColor(...)` ou `FlatThemeColors`;
   - Implemente UI delegates em `swingx-plaf` (ou em `swingx-flatlaf` para customizações específicas do FlatLaf).
3. **Testes JUnit 5**:
   - Testes unitários puros devem rodar em modo headless (`./mvnw -Pheadless test`);
   - Testes que abrem janelas reais ou exigem interação de tela devem ser anotados com `@org.jdesktop.test.categories.Visual` (meta-anotado com `@Tag("visual")`).
4. **Formatação**:
   - Para aplicar formatação padronizada (Spotless), execute explicitamente `./mvnw -Pformat spotless:apply`. O build padrão não modifica arquivos automaticamente.
