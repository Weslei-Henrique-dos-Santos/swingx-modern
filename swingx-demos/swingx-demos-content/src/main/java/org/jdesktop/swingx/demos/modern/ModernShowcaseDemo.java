package org.jdesktop.swingx.demos.modern;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.jdesktop.swingx.JXBusyLabel;
import org.jdesktop.swingx.JXCollapsiblePane;
import org.jdesktop.swingx.JXComboBox;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXFormattedTextField;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXList;
import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.JXMultiSplitPane;
import org.jdesktop.swingx.JXSearchField;
import org.jdesktop.swingx.JXStatusBar;
import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;
import org.jdesktop.swingx.JXTextField;
import org.jdesktop.swingx.MultiSplitLayout;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import org.jdesktop.swingx.decorator.HighlighterFactory;
import org.jdesktop.swingx.plaf.LookAndFeelAddons;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport.FlatTheme;

/**
 * Unified interactive showcase for SwingX Modern 2.3 with live FlatLaf theme switching
 * ({@code FlatLightLaf}, {@code FlatDarkLaf}, {@code FlatIntelliJLaf}, {@code FlatDarculaLaf})
 * and classic Swing Look and Feels (Metal, Nimbus).
 */
public class ModernShowcaseDemo extends JFrame {

	private final JLabel themeStatusLabel = new JLabel();
	private final JLabel addonStatusLabel = new JLabel();

	public ModernShowcaseDemo() {
		super("SwingX Modern 2.3 — Enterprise Showcase & FlatLaf Integration");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		add(createTopThemeToolbar(), BorderLayout.NORTH);

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("JXTable Empresarial", new EnterpriseTableDemo());
		tabs.addTab("JXTreeTable (Plano de Contas)", new ChartOfAccountsTreeTableDemo());
		tabs.addTab("Calendário & java.time", createCalendarPanel());
		tabs.addTab("Painéis Modernos", createPanelsShowcase());
		tabs.addTab("Pesquisa & Entrada", createSearchAndInputPanel());
		add(tabs, BorderLayout.CENTER);

		add(createStatusBar(), BorderLayout.SOUTH);

		updateStatusLabels();
		setPreferredSize(new Dimension(1100, 720));
		pack();
		setLocationRelativeTo(null);
	}

	private JToolBar createTopThemeToolbar() {
		JToolBar bar = new JToolBar();
		bar.setFloatable(false);
		bar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		bar.add(new JLabel("Tema ativo (troca sem reiniciar):  "));

		String[] themes = {
			"FlatLaf Light",
			"FlatLaf Dark",
			"FlatLaf IntelliJ",
			"FlatLaf Darcula",
			"Metal (Cross-Platform)",
			"Nimbus"
		};
		JComboBox<String> themeSelector = new JComboBox<>(themes);
		themeSelector.setMaximumSize(new Dimension(220, 30));
		themeSelector.addActionListener(e -> {
			String selected = (String) themeSelector.getSelectedItem();
			if (selected == null) {
				return;
			}
			switch (selected) {
				case "FlatLaf Light" -> FlatSwingXSupport.switchTheme(FlatTheme.LIGHT);
				case "FlatLaf Dark" -> FlatSwingXSupport.switchTheme(FlatTheme.DARK);
				case "FlatLaf IntelliJ" -> FlatSwingXSupport.switchTheme(FlatTheme.INTELLIJ);
				case "FlatLaf Darcula" -> FlatSwingXSupport.switchTheme(FlatTheme.DARCULA);
				case "Metal (Cross-Platform)" -> FlatSwingXSupport.switchLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
				case "Nimbus" -> FlatSwingXSupport.switchLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
				default -> {}
			}
			updateStatusLabels();
		});
		bar.add(themeSelector);
		return bar;
	}

	private JPanel createCalendarPanel() {
		JPanel panel = new JPanel(new BorderLayout(12, 12));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JXHeader header = new JXHeader();
		header.setTitle("Calendários Modernizados — JXDatePicker & JXMonthView");
		header.setDescription("Sincronização bidirecional usando java.time.LocalDate mantendo total compatibilidade com java.util.Date.");
		panel.add(header, BorderLayout.NORTH);

		JPanel content = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.anchor = GridBagConstraints.WEST;

		JXDatePicker datePicker = new JXDatePicker();
		datePicker.setLocalDate(LocalDate.now());
		datePicker.getAccessibleContext().setAccessibleName("Seletor de data principal");

		JXMonthView monthView = new JXMonthView();
		monthView.setTraversable(true);
		monthView.setShowingWeekNumber(true);
		monthView.setShowingLeadingDays(true);
		monthView.setShowingTrailingDays(true);
		monthView.setSelectionLocalDate(LocalDate.now());

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
		JLabel selectedLabel = new JLabel("LocalDate selecionada: " + datePicker.getLocalDate().format(fmt));

		datePicker.addActionListener(e -> {
			LocalDate ld = datePicker.getLocalDate();
			if (ld != null) {
				monthView.setSelectionLocalDate(ld);
				selectedLabel.setText("LocalDate selecionada: " + ld.format(fmt));
			}
		});

		monthView.addActionListener(e -> {
			LocalDate ld = monthView.getSelectionLocalDate();
			if (ld != null) {
				datePicker.setLocalDate(ld);
				selectedLabel.setText("LocalDate selecionada: " + ld.format(fmt));
			}
		});

		JButton todayBtn = new JButton("Ir para Hoje");
		todayBtn.addActionListener(e -> {
			LocalDate today = LocalDate.now();
			datePicker.setLocalDate(today);
			monthView.setSelectionLocalDate(today);
			selectedLabel.setText("LocalDate selecionada: " + today.format(fmt));
		});

		gbc.gridx = 0;
		gbc.gridy = 0;
		content.add(new JLabel("Data (JXDatePicker):"), gbc);
		gbc.gridx = 1;
		content.add(datePicker, gbc);
		gbc.gridx = 2;
		content.add(todayBtn, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.gridwidth = 3;
		content.add(selectedLabel, gbc);

		gbc.gridy = 2;
		content.add(monthView, gbc);

		panel.add(content, BorderLayout.CENTER);
		return panel;
	}

	private JPanel createPanelsShowcase() {
		JPanel root = new JPanel(new BorderLayout(10, 10));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JXHeader header = new JXHeader();
		header.setTitle("Painéis Corporativos — JXTaskPane, JXCollapsiblePane, JXMultiSplitPane & JXBusyLabel");
		header.setDescription("Bordas consistentes, espaçamento responsivo e adaptação automática aos tokens do Look and Feel.");
		root.add(header, BorderLayout.NORTH);

		JXTaskPaneContainer taskContainer = new JXTaskPaneContainer();
		JXTaskPane navPane = new JXTaskPane();
		navPane.setTitle("Navegação Rápida");
		navPane.setSpecial(true);
		navPane.add(new JButton("Painel Financeiro"));
		navPane.add(new JButton("Relatórios Fiscais"));
		navPane.add(new JButton("Auditoria de Acessos"));

		JXTaskPane toolsPane = new JXTaskPane();
		toolsPane.setTitle("Ferramentas");
		toolsPane.add(new JButton("Exportar Planilha"));
		toolsPane.add(new JButton("Importar XML"));

		taskContainer.add(navPane);
		taskContainer.add(toolsPane);

		// Right side with JXCollapsiblePane and JXBusyLabel
		JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
		rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JXCollapsiblePane collapsible = new JXCollapsiblePane();
		collapsible.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
		collapsible.add(new JLabel("Conteúdo expansível sem bloqueio da Event Dispatch Thread."));
		JXBusyLabel busyLabel = new JXBusyLabel();
		busyLabel.setText("Processando lote em segundo plano...");
		busyLabel.setBusy(true);
		collapsible.add(busyLabel);

		JPanel toggleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		JButton toggleCollapse = new JButton("Alternar Painel Expansível");
		toggleCollapse.addActionListener(e -> collapsible.setCollapsed(!collapsible.isCollapsed()));
		JButton toggleBusy = new JButton("Pausar / Retomar JXBusyLabel");
		toggleBusy.addActionListener(e -> busyLabel.setBusy(!busyLabel.isBusy()));
		toggleBar.add(toggleCollapse);
		toggleBar.add(toggleBusy);

		rightPanel.add(toggleBar, BorderLayout.NORTH);
		rightPanel.add(collapsible, BorderLayout.CENTER);

		JXMultiSplitPane multiSplit = new JXMultiSplitPane();
		String layoutDef = "(ROW (LEAF name=left weight=0.32) (LEAF name=right weight=0.68))";
		multiSplit.getMultiSplitLayout().setModel(MultiSplitLayout.parseModel(layoutDef));
		multiSplit.add(new JScrollPane(taskContainer), "left");
		multiSplit.add(rightPanel, "right");
		FlatSwingXSupport.configureMultiSplitPane(multiSplit);

		root.add(multiSplit, BorderLayout.CENTER);
		return root;
	}

	private JPanel createSearchAndInputPanel() {
		JPanel root = new JPanel(new BorderLayout(10, 10));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JXHeader header = new JXHeader();
		header.setTitle("Pesquisa e Entrada de Dados — JXSearchField, JXComboBox, JXTextField & JXList");
		header.setDescription("Autocompletar, limpeza rápida via Escape, pesquisa instantânea e lista filtrável.");
		root.add(header, BorderLayout.NORTH);

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 0.0;

		JXSearchField searchList = new JXSearchField("Filtrar módulos SwingX...");
		searchList.setSearchMode(JXSearchField.SearchMode.INSTANT);
		searchList.setColumns(24);

		JXComboBox<String> combo = new JXComboBox<>(new String[] {
			"São Paulo - SP", "Rio de Janeiro - RJ", "Belo Horizonte - MG",
			"Curitiba - PR", "Porto Alegre - RS", "Florianópolis - SC", "Brasília - DF"
		});
		combo.setEditable(true);
		AutoCompleteDecorator.decorate(combo);

		JXTextField promptField = new JXTextField("Digite o nome completo do responsável...");
		JXFormattedTextField currencyField = new JXFormattedTextField("0,00");
		currencyField.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(
				new javax.swing.text.NumberFormatter(NumberFormat.getCurrencyInstance(new Locale("pt", "BR")))));
		currencyField.setValue(1250.50);

		DefaultListModel<String> listModel = new DefaultListModel<>();
		for (String mod : new String[] {
			"swingx-common", "swingx-action", "swingx-autocomplete", "swingx-painters",
			"swingx-graphics", "swingx-plaf", "swingx-core", "swingx-traversal",
			"swingx-beaninfo", "swingx-flatlaf", "swingx-all"
		}) {
			listModel.addElement(mod);
		}
		JXList<String> list = new JXList<>(listModel);
		list.setAutoCreateRowSorter(true);
		list.setRolloverEnabled(true);
		list.addHighlighter(HighlighterFactory.createSimpleStriping());

		searchList.addActionListener(e -> {
			String q = searchList.getText() == null ? "" : searchList.getText().trim();
			list.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
		});

		gbc.gridx = 0;
		gbc.gridy = 0;
		form.add(new JLabel("JXComboBox (AutoComplete):"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 1.0;
		form.add(combo, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0.0;
		form.add(new JLabel("JXTextField (Prompt):"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 1.0;
		form.add(promptField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0.0;
		form.add(new JLabel("JXFormattedTextField (Moeda):"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 1.0;
		form.add(currencyField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.weightx = 0.0;
		form.add(new JLabel("Filtrar JXList (JXSearchField):"), gbc);
		gbc.gridx = 1;
		gbc.weightx = 1.0;
		form.add(searchList, gbc);

		gbc.gridx = 0;
		gbc.gridy = 4;
		gbc.gridwidth = 2;
		gbc.weighty = 1.0;
		gbc.fill = GridBagConstraints.BOTH;
		form.add(new JScrollPane(list), gbc);

		root.add(form, BorderLayout.CENTER);
		return root;
	}

	private JXStatusBar createStatusBar() {
		JXStatusBar statusBar = new JXStatusBar();
		statusBar.setResizeHandleEnabled(true);
		statusBar.add(themeStatusLabel, new JXStatusBar.Constraint(JXStatusBar.Constraint.ResizeBehavior.FILL));
		statusBar.add(addonStatusLabel, new JXStatusBar.Constraint(JXStatusBar.Constraint.ResizeBehavior.FIXED));
		return statusBar;
	}

	private void updateStatusLabels() {
		String lafName = UIManager.getLookAndFeel() != null ? UIManager.getLookAndFeel().getName() : "N/A";
		LookAndFeelAddons addon = LookAndFeelAddons.getAddon();
		String addonName = addon != null ? addon.getClass().getSimpleName() : "None";
		themeStatusLabel.setText("Look and Feel: " + lafName + "  |  Java " + System.getProperty("java.version"));
		addonStatusLabel.setText("SwingX Addon: " + addonName);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			FlatSwingXSupport.installLight();
			new ModernShowcaseDemo().setVisible(true);
		});
	}
}
