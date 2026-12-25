# FlatLaf Integration Guide — SwingX Modern

O **SwingX Modern** inclui um módulo dedicado e **opcional** (`swingx-flatlaf`) para integração visual nativa com o **FlatLaf**, garantindo aparência contemporânea em temas claros e escuros, suporte a telas HiDPI e alternância de temas em tempo de execução sem reiniciar a aplicação.

---

## 1. Arquitetura (Dependência Opcional)

- O núcleo (`swingx-core`, `swingx-plaf`, `swingx-all`) **não exige** o FlatLaf no classpath.
- Projetos que utilizam Look and Feels tradicionais (Metal, Nimbus, Windows LAF, GTK, macOS Aqua) continuam funcionando exatamente como antes.
- Quando `swingx-flatlaf` e `com.formdev:flatlaf` estão presentes no classpath:
  - `FlatLookAndFeelAddons` é descoberto automaticamente pelo mecanismo `ServiceLoader` (`META-INF/services/org.jdesktop.swingx.plaf.LookAndFeelAddons`) do SwingX;
  - `FlatSwingXSupport` oferece utilitários ergonômicos para configurar e alternar entre os 4 temas FlatLaf oficiais.

---

## 2. Dependência Maven

```xml
<dependencies>
    <!-- SwingX completo (ou apenas swingx-core) -->
    <dependency>
        <groupId>com.github.wumpz.swingx</groupId>
        <artifactId>swingx-all</artifactId>
        <version>2.3-SNAPSHOT</version>
    </dependency>

    <!-- Módulo de integração FlatLaf do SwingX Modern -->
    <dependency>
        <groupId>com.github.wumpz.swingx</groupId>
        <artifactId>swingx-flatlaf</artifactId>
        <version>2.3-SNAPSHOT</version>
    </dependency>

    <!-- FlatLaf -->
    <dependency>
        <groupId>com.formdev</groupId>
        <artifactId>flatlaf</artifactId>
        <version>3.8</version>
    </dependency>
</dependencies>
```

---

## 3. Temas Suportados

| Enum `FlatSwingXSupport.FlatTheme` | Classe FlatLaf | Estilo |
|---|---|---|
| `LIGHT` | `com.formdev.flatlaf.FlatLightLaf` | Claro moderno |
| `DARK` | `com.formdev.flatlaf.FlatDarkLaf` | Escuro moderno |
| `INTELLIJ` | `com.formdev.flatlaf.FlatIntelliJLaf` | Claro estilo IntelliJ |
| `DARCULA` | `com.formdev.flatlaf.FlatDarculaLaf` | Escuro estilo Darcula |

Todas as cores dos componentes SwingX no módulo `swingx-flatlaf` são derivadas dinamicamente de `UIManager` (`FlatThemeColors`) — **nenhuma paleta fixa está hardcoded**. Isso garante adaptação automática inclusive para temas customizados do FlatLaf ou temas IntelliJ Themes Pack.

---

## 4. Inicialização Rápida

### Forma 1: Usando `FlatSwingXSupport` (recomendado)

```java
import javax.swing.SwingUtilities;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport.FlatTheme;

public class MinhaAplicacao {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Instala FlatLightLaf + registra automaticamente FlatLookAndFeelAddons
            FlatSwingXSupport.install(FlatTheme.LIGHT);

            new MinhaJanelaPrincipal().setVisible(true);
        });
    }
}
```

### Forma 2: Usando os atalhos diretos

```java
import javax.swing.SwingUtilities;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;

SwingUtilities.invokeLater(() -> {
    FlatSwingXSupport.installDark(); // ou installLight(), installIntelliJ(), installDarcula()
    new MinhaJanelaPrincipal().setVisible(true);
});
```

---

## 5. Troca de Tema em Tempo de Execução (sem Reiniciar)

Com `FlatSwingXSupport.switchTheme(...)`, todas as janelas abertas e todos os componentes SwingX (`JXTable`, `JXTreeTable`, `JXTaskPane`, `JXHeader`, `JXStatusBar`, `JXDatePicker`, `JXMonthView`, `JXSearchField`, `JXLoginPane`, etc.) atualizam suas cores, bordas, gradientes, zebra striping e ícones vetoriais imediatamente:

```java
import java.awt.event.ActionEvent;
import javax.swing.JComboBox;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport.FlatTheme;

JComboBox<FlatTheme> seletorTema = new JComboBox<>(FlatTheme.values());
seletorTema.setSelectedItem(FlatTheme.LIGHT);
seletorTema.addActionListener((ActionEvent e) -> {
    FlatTheme selecionado = (FlatTheme) seletorTema.getSelectedItem();
    if (selecionado != null) {
        FlatSwingXSupport.switchTheme(selecionado);
    }
});
```

Se você aplicar um tema FlatLaf customizado manualmente via `UIManager.setLookAndFeel(...)`, basta chamar:

```java
FlatSwingXSupport.updateAllWindows();
```

---

## 6. Componentes Personalizados pelo `swingx-flatlaf`

| Componente | Personalização FlatLaf |
|---|---|
| **JXTaskPane / JXTaskPaneContainer** | `FlatTaskPaneUI` com cabeçalho arredondado, efeito hover suave, ícones vetoriais HiDPI (chevron expand/collapse), borda sutil derivada de `Component.borderColor` e fundo do contêiner dinâmico. |
| **JXStatusBar** | `FlatStatusBarUI` plano com divisor superior fino e alça de redimensionamento vetorial HiDPI. |
| **JXHeader** | `FlatHeaderUI` com fundo sutil, linha separadora limpa e tipografia alinhada ao tema claro/escuro. |
| **JXMonthView / JXDatePicker** | Paleta do calendário (cabeçalho do mês, dia atual, seleção, fins de semana, dias fora do mês) totalmente adaptada aos tokens do tema ativo, preservando legibilidade no modo escuro. |
| **JXTable / JXTreeTable** | `FlatSwingXSupport.configureEnterpriseTable(table)` e `configureEnterpriseTreeTable(treeTable)` com altura de linha proporcional, controle de colunas e zebra striping reativa ao tema claro/escuro. |
| **JXMultiSplitPane** | `FlatSwingXSupport.configureMultiSplitPane(splitPane)` com divisor moderno adaptado às cores de painel e separador do tema. |
| **JXBusyLabel / JXTipOfTheDay / JXLoginPane / JXErrorPane / JXTitledPanel** | Cores de base, banners, bordas e texto derivados de `UIManager` para evitar textos escuros sobre fundos escuros. |

### Exemplo: `JXTable` com estilo corporativo adaptativo ao tema

```java
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;

JXTable table = new JXTable(meuModel);
FlatSwingXSupport.configureEnterpriseTable(table);
```

O `HighlighterFactory.createSimpleStriping()` utiliza o token `UIColorHighlighter.stripingBackground` atualizado pelo `FlatLookAndFeelAddons`, alternando automaticamente entre tons claros e escuros ao trocar o tema em tempo real.

---

## 7. Demonstrações Prontas

Execute `org.jdesktop.swingx.demos.modern.ModernShowcaseDemo` (no módulo `swingx-demos-content`) para experimentar todos os 4 temas ao vivo com:
- `JXTable` corporativa com filtros e busca via `JXSearchField`;
- `JXTreeTable` hierárquica (Plano de Contas);
- `JXDatePicker` e `JXMonthView` com `java.time.LocalDate`;
- `JXTaskPaneContainer`, `JXTaskPane`, `JXCollapsiblePane`, `JXHeader`, `JXStatusBar` e `JXBusyLabel`.
