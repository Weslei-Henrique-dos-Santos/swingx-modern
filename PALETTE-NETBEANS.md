# NetBeans Palette & GUI Builder Guide — SwingX Modern

Este guia explica como importar, organizar e utilizar os componentes do **SwingX Modern (`2.3-SNAPSHOT`)** na **Palette do Apache NetBeans** (e no Eclipse WindowBuilder), com **100% de cobertura de `BeanInfo`**, **ícones dedicados (16×16 e 32×32 coloridos e monocromáticos transparentes)** e separação arquitetural correta entre:

- **39 componentes visuais arrastáveis** na Palette;
- **18 JavaBeans não-visuais configuráveis** na Palette (*Other Components*);
- **3 classes de nível superior / parametrizadas** (`JXDialog`, `JXFrame`, `MatteBorderExt`) que **não** são widgets arrastáveis de paleta, mas preservam integralmente suas APIs públicas, `BeanInfo` e ícones.

---

## 1. Melhorias de Compatibilidade com o NetBeans GUI Builder

1. **Zero `NoSuchMethodException` e zero ícones `?`**:
   - O manifesto `META-INF/MANIFEST.MF` de `swingx-core`, `swingx-painters` e `swingx-all` registra exclusivamente os **57 JavaBeans** que possuem construtor público sem argumentos nativo e instanciação segura em tempo de design.
   - O processador de anotações `JavaBeanProcessor` respeita `@JavaBean(false)` e impede automaticamente que classes abstratas, interfaces ou classes sem construtor público vazio sejam adicionadas ao `MANIFEST.MF`.
   - Todas as **60 classes** (`57` da Palette + `JXDialog`, `JXFrame` e `MatteBorderExt`) possuem `*BeanInfo` próprio e 4 variantes de ícone PNG transparente (`16.png`, `32.png`, `16-mono.png`, `32-mono.png`) empacotadas em `swingx-beaninfo-2.3-SNAPSHOT.jar` e `swingx-all-2.3-SNAPSHOT.jar`.
2. **Tratamento correto de janelas de nível superior (`JXDialog` e `JXFrame`)**:
   - `JXDialog` é uma janela de diálogo de nível superior (`extends JDialog`) que requer um `JComponent` de conteúdo em seus construtores originais — **não** possui construtor artificial vazio e **não** é exposta como widget arrastável comum da Palette, eliminando `NoSuchMethodException: JXDialog.<init>()` no `CreationFactory.createDefaultInstance`.
   - `JXFrame` é uma janela principal (`extends JFrame`) que não pode ser adicionada como filha dentro de um `JPanel` ou `JFrame`, portanto também é excluída dos widgets arrastáveis comuns da Palette (usada como classe base de formulário ou por código Java).
   - `MatteBorderExt` é uma borda imutável parametrizada sem setters (`extends MatteBorder`), excluída dos itens sem argumentos da Palette e usada via seus construtores originais.

---

## 2. Pré-requisito: Gerar os JARs

Execute na raiz do projeto:

- **Linux / macOS**:
  ```bash
  ./scripts/build-linux.sh
  ```
- **Windows**:
  ```bat
  scripts\build-windows.bat
  ```

Os artefatos ficam em `dist/jars/`:
- **Recomendado (JAR completo único com `BeanInfo` e todos os ícones embutidos)**: `dist/jars/swingx-all-2.3-SNAPSHOT.jar`
- **Alternativa modular**: `swingx-core-2.3-SNAPSHOT.jar` + `swingx-painters-2.3-SNAPSHOT.jar` + `swingx-beaninfo-2.3-SNAPSHOT.jar` (mais dependências transitivas).

---

## 3. Como Importar ou Atualizar a Palette no NetBeans

### 3.1. Primeira instalação
1. Abra o **Apache NetBeans** (versão 18 ou superior recomendada).
2. Acesse **Tools > Palette > Swing/AWT Components**.
3. Crie uma categoria clicando em **New Category...** (ex.: `SwingX Modern`).
4. Clique em **Add from JAR...** e selecione `dist/jars/swingx-all-2.3-SNAPSHOT.jar`.
5. Na tela **Select Components**, selecione os componentes desejados (ou `Ctrl+A` para selecionar todos os **57** componentes seguros da Palette) e clique em **Next**.
6. Escolha a categoria `SwingX Modern` e clique em **Finish**, depois **Close**.

### 3.2. Atualizando uma Palette existente (limpando `JXDialog` antigo e ícones `?`)
1. Abra **Tools > Palette > Swing/AWT Components**.
2. Remova a categoria antiga do SwingX (ou itens antigos como `JXDialog` / ícones `?`) com **Remove...**.
3. Importe novamente o novo `dist/jars/swingx-all-2.3-SNAPSHOT.jar` via **Add from JAR...**.
4. Reinicie o NetBeans caso algum ícone antigo permaneça em cache do IDE.

> **Importante**: Adicione também `swingx-all` (ou `swingx-core` / `swingx-painters`) ao `pom.xml` ou Classpath do projeto onde os formulários serão compilados.

---

## 4. Como Usar `JXDialog` com Formulários Criados no NetBeans GUI Builder

O fluxo recomendado para `JXDialog` no NetBeans GUI Builder (Matisse) é projetar o conteúdo visual em um **`JPanel Form`** e passá-lo para `JXDialog`, preservando automaticamente título, botões de ação (`execute` / `close`), `JToolBar`, `JXStatusBar`, atalhos `Enter`/`Esc` e internacionalização (`Locale`):

### Passo 1 — Crie o formulário de conteúdo no GUI Builder
1. No NetBeans: **New > JPanel Form...** (ex.: `ClienteFormPanel`).
2. Arraste normalmente os componentes SwingX da Palette (`JXTextField`, `JXDatePicker`, `JXTable`, `JXHeader`, etc.) para o painel.
3. Na janela **Properties** do painel, preencha **`name`** (ex.: `"Cadastro de Cliente"`) — o `JXDialog` usa `content.getName()` como título da janela.

### Passo 2 — Associe ações opcionais de Executar e Fechar no painel
No construtor do `ClienteFormPanel` (após `initComponents()`):
```java
getActionMap().put(JXDialog.EXECUTE_ACTION_COMMAND, new AbstractAction("Salvar") {
    @Override
    public void actionPerformed(ActionEvent e) {
        salvarRegistro();
        SwingUtilities.getWindowAncestor(ClienteFormPanel.this).dispose();
    }
});

getActionMap().put(JXDialog.CLOSE_ACTION_COMMAND, new AbstractAction("Cancelar") {
    @Override
    public void actionPerformed(ActionEvent e) {
        SwingUtilities.getWindowAncestor(ClienteFormPanel.this).dispose();
    }
});
```

### Passo 3 — Abra o `JXDialog` com o painel do GUI Builder
```java
ClienteFormPanel formPanel = new ClienteFormPanel();
JXDialog dialog = new JXDialog(ownerFrame, formPanel); // aceita Frame, Dialog, Window ou apenas JComponent
dialog.setModal(true);
dialog.setToolBar(criarToolBar());       // opcional (JXRootPane)
dialog.setStatusBar(criarStatusBar());   // opcional (JXRootPane)
dialog.pack();
dialog.setLocationRelativeTo(ownerFrame);
dialog.setVisible(true);
```

### Usando `JXFrame` como formulário principal no NetBeans
1. Crie um **JFrame Form** normal no NetBeans GUI Builder (`MainFrame`).
2. Na aba **Source**, altere `extends javax.swing.JFrame` para `extends org.jdesktop.swingx.JXFrame` e importe `org.jdesktop.swingx.JXFrame`.
3. O GUI Builder continua editando o formulário normalmente e você ganha acesso a `setStatusBar(...)`, `setToolBar(...)`, `setWaitPane(...)` e `setStartPosition(...)`.

---

## 5. Classificação Completa dos 60 Componentes SwingX

### 5.1. Componentes Visuais na Palette — Arrastáveis (39)

| Categoria | Componentes | Contêiner? |
|---|---|---|
| **Botões e Ações (3)** | `JXButton`, `JXColorSelectionButton`, `JXHyperlink` | Não |
| **Texto e Edição (5)** | `JXTextField`, `JXFormattedTextField`, `JXTextArea`, `JXEditorPane`, `JXLabel` | Não |
| **Busca e Pesquisa (4)** | `JXSearchField`, `JXFindBar`, `JXFindPanel`, `JXSearchPanel` | Não |
| **Tabelas, Listas e Árvores (5)** | `JXTable`, `JXTableHeader`, `JXTree`, `JXTreeTable`, `JXList` | Não |
| **Seleção e Calendários (4)** | `JXComboBox`, `JXDatePicker`, `JXMonthView` (Não); `JXRadioGroup` (**Sim**) | Conforme item |
| **Painéis e Navegação (9)** | `JXPanel`, `JXTitledPanel`, `JXTaskPane`, `JXTaskPaneContainer`, `JXCollapsiblePane`, `JXMultiSplitPane`, `JXStatusBar` (**Sim**); `JXHeader`, `JXTitledSeparator` (Não) | Conforme item |
| **Painéis Especializados e RootPane (4)** | `JXLoginPane`, `JXRootPane` (**Sim**); `JXErrorPane`, `JXTipOfTheDay` (Não) | Conforme item |
| **Gráficos, Imagens e Indicadores (5)** | `JXBusyLabel`, `JXGraph`, `JXImageView`, `JXGradientChooser`, `JXMultiThumbSlider` | Não |

### 5.2. JavaBeans Não-Visuais na Palette — *Other Components* (18)

| Categoria | JavaBeans |
|---|---|
| **Gerenciadores de Layout (2)** | `HorizontalLayout`, `VerticalLayout` |
| **Autenticação (3)** | `DefaultUserNameStore`, `JAASLoginService`, `JDBCLoginService` |
| **Bordas Configuráveis (2)** | `DropShadowBorder`, `IconBorder` |
| **Painters (11)** | `AlphaPainter`, `BusyPainter`, `CheckerboardPainter`, `CompoundPainter`, `GlossPainter`, `ImagePainter`, `MattePainter`, `PinstripePainter`, `RectanglePainter`, `ShapePainter`, `TextPainter` |

### 5.3. Janelas de Nível Superior e Classes Parametrizadas — Fora da Palette Comum (3)

Estas 3 classes permanecem 100% públicas e preservam `BeanInfo` e ícones (16×16 e 32×32 coloridos e mono), mas **não** são expostas como `Java-Bean: True` para evitar falhas de instanciação arrastável na Palette:

| Classe | Classificação | Motivo / Como Usar |
|---|---|---|
| `JXDialog` | Janela de diálogo de nível superior (`JDialog`) | Exige `JComponent content` obrigatório nos construtores (`JXDialog(JComponent)`, `JXDialog(Frame, JComponent)`, `JXDialog(Dialog, JComponent)`, `JXDialog(Window, JComponent)`). Use com um `JPanel Form` do GUI Builder. |
| `JXFrame` | Janela principal de nível superior (`JFrame`) | Janela `Window` não pode ser adicionada como filha em contêineres. Use via código Java ou estendendo `JXFrame` em um `JFrame Form`. |
| `MatteBorderExt` | Borda imutável parametrizada (`MatteBorder`) | Requer `insets` e `Color`/`Icon`/`Icon[]` na construção e não possui setters mutáveis. Instancie via seus construtores originais em código Java. |
