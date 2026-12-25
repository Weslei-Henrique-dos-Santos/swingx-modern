package org.jdesktop.swingx.demos.modern;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXSearchField;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.decorator.ColorHighlighter;
import org.jdesktop.swingx.decorator.HighlightPredicate;
import org.jdesktop.swingx.decorator.Highlighter;
import org.jdesktop.swingx.decorator.HighlighterFactory;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;
import org.jdesktop.swingx.plaf.flatlaf.FlatThemeColors;

/**
 * Complete enterprise demonstration of {@link JXTable} with realistic product inventory data:
 * Código, Descrição, Categoria, Quantidade, Valor, and Situação.
 * <p>
 * Demonstrates sorting, multi-criteria filtering, instant search via {@link JXSearchField},
 * alternating row striping, conditional status highlighting, column visibility control,
 * context menu actions, and live FlatLaf theme compatibility.
 */
public class EnterpriseTableDemo extends JPanel {

	public record ProductItem(
			String codigo,
			String descricao,
			String categoria,
			int quantidade,
			BigDecimal valor,
			String situacao) {}

	private static final Locale PT_BR = new Locale("pt", "BR");

	private final ProductTableModel tableModel;
	private final JXTable table;
	private final JXSearchField searchField;
	private final JComboBox<String> categoryFilter;
	private final JComboBox<String> statusFilter;
	private final JLabel summaryLabel;
	private Highlighter stripingHighlighter;

	public EnterpriseTableDemo() {
		super(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JXHeader header = new JXHeader();
		header.setTitle("Catálogo Empresarial — JXTable");
		header.setDescription("Pesquisa instantânea, filtros combinados, ordenação, visibilidade de colunas, destaque condicional e menu de contexto.");
		add(header, BorderLayout.NORTH);

		this.tableModel = new ProductTableModel(createSampleProducts());
		this.table = new JXTable(tableModel);
		configureTable();

		// Filter toolbar
		JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		searchField = new JXSearchField("Pesquisar código ou descrição...");
		searchField.setColumns(24);
		searchField.setSearchMode(JXSearchField.SearchMode.INSTANT);
		searchField.setInstantSearchDelay(120);
		searchField.getAccessibleContext().setAccessibleName("Campo de pesquisa de produtos");
		searchField.addActionListener(e -> applyFilters());

		categoryFilter = new JComboBox<>(new String[] {
			"Todas as Categorias", "Hardware", "Periféricos", "Software", "Redes", "Serviços"
		});
		categoryFilter.getAccessibleContext().setAccessibleName("Filtro por categoria");
		categoryFilter.addActionListener(e -> applyFilters());

		statusFilter = new JComboBox<>(new String[] {"Todas as Situações", "Ativo", "Estoque Baixo", "Indisponível"});
		statusFilter.getAccessibleContext().setAccessibleName("Filtro por situação");
		statusFilter.addActionListener(e -> applyFilters());

		JCheckBox stripeToggle = new JCheckBox("Linhas alternadas", true);
		stripeToggle.addActionListener(e -> toggleStriping(stripeToggle.isSelected()));

		JButton packButton = new JButton("Ajustar Colunas");
		packButton.addActionListener(e -> table.packAll());

		JButton resetButton = new JButton("Limpar Filtros");
		resetButton.addActionListener(e -> resetFilters());

		filterBar.add(new JLabel("Busca:"));
		filterBar.add(searchField);
		filterBar.add(new JLabel("Categoria:"));
		filterBar.add(categoryFilter);
		filterBar.add(new JLabel("Situação:"));
		filterBar.add(statusFilter);
		filterBar.add(stripeToggle);
		filterBar.add(packButton);
		filterBar.add(resetButton);

		JPanel center = new JPanel(new BorderLayout(0, 6));
		center.add(filterBar, BorderLayout.NORTH);
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setPreferredSize(new Dimension(920, 420));
		center.add(scrollPane, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);

		summaryLabel = new JLabel();
		summaryLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 4));
		add(summaryLabel, BorderLayout.SOUTH);

		updateSummary();
	}

	private void configureTable() {
		table.setName("enterpriseProductsTable");
		table.getAccessibleContext().setAccessibleName("Tabela de Produtos Empresariais");
		table.setSortable(true);
		table.setAutoCreateRowSorter(true);
		table.setColumnControlVisible(true);
		table.setRolloverEnabled(true);
		table.setFillsViewportHeight(true);
		table.setRowHeight(28);
		table.setShowVerticalLines(false);
		table.setShowHorizontalLines(true);

		stripingHighlighter = HighlighterFactory.createSimpleStriping();
		table.addHighlighter(stripingHighlighter);

		// Conditional highlight for low stock / unavailable rows
		HighlightPredicate unavailablePredicate = (renderer, adapter) -> {
			int modelRow = adapter.convertRowIndexToModel(adapter.row);
			return "Indisponível".equals(tableModel.getValueAt(modelRow, 5));
		};
		table.addHighlighter(new ColorHighlighter(unavailablePredicate, null, new Color(198, 40, 40)));

		// Custom renderers for Quantity, Currency, and Status
		DefaultTableCellRenderer rightIntRenderer = new DefaultTableCellRenderer();
		rightIntRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
		table.getColumnModel().getColumn(3).setCellRenderer(rightIntRenderer);

		NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(PT_BR);
		DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
			@Override
			protected void setValue(Object value) {
				setText(value instanceof BigDecimal bd ? currencyFmt.format(bd) : "");
			}
		};
		currencyRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
		table.getColumnModel().getColumn(4).setCellRenderer(currencyRenderer);

		table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

		// Context menu
		JPopupMenu popup = new JPopupMenu();
		JMenuItem copyCell = new JMenuItem("Copiar valor da célula");
		copyCell.addActionListener(e -> copySelectedCell());
		JMenuItem packAll = new JMenuItem("Ajustar largura de todas as colunas");
		packAll.addActionListener(e -> table.packAll());
		JMenuItem resetSort = new JMenuItem("Restaurar ordenação padrão");
		resetSort.addActionListener(e -> table.resetSortOrder());
		popup.add(copyCell);
		popup.addSeparator();
		popup.add(packAll);
		popup.add(resetSort);
		table.setComponentPopupMenu(popup);

		table.packAll();
	}

	private void copySelectedCell() {
		int r = table.getSelectedRow();
		int c = table.getSelectedColumn();
		if (r >= 0 && c >= 0) {
			Object val = table.getValueAt(r, c);
			String text = val == null ? "" : val.toString();
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
		}
	}

	private void toggleStriping(boolean enabled) {
		if (enabled) {
			table.addHighlighter(stripingHighlighter);
		} else {
			table.removeHighlighter(stripingHighlighter);
		}
	}

	private void resetFilters() {
		searchField.setText("");
		categoryFilter.setSelectedIndex(0);
		statusFilter.setSelectedIndex(0);
		table.setRowFilter(null);
		table.resetSortOrder();
		updateSummary();
	}

	private void applyFilters() {
		String query = searchField.getText() == null ? "" : searchField.getText().trim();
		String selectedCategory = (String) categoryFilter.getSelectedItem();
		String selectedStatus = (String) statusFilter.getSelectedItem();

		List<RowFilter<Object, Object>> filters = new ArrayList<>();
		if (!query.isEmpty()) {
			filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query), 0, 1, 2));
		}
		if (selectedCategory != null && !selectedCategory.startsWith("Todas")) {
			filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedCategory) + "$", 2));
		}
		if (selectedStatus != null && !selectedStatus.startsWith("Todas")) {
			filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedStatus) + "$", 5));
		}

		table.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
		updateSummary();
	}

	private void updateSummary() {
		int visibleRows = table.getRowCount();
		int totalQty = 0;
		BigDecimal totalValue = BigDecimal.ZERO;
		for (int i = 0; i < visibleRows; i++) {
			int modelRow = table.convertRowIndexToModel(i);
			ProductItem item = tableModel.getItem(modelRow);
			totalQty += item.quantidade();
			totalValue = totalValue.add(item.valor().multiply(BigDecimal.valueOf(item.quantidade())));
		}
		NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(PT_BR);
		summaryLabel.setText(String.format(
				"Registros exibidos: %d / %d   |   Quantidade total: %d   |   Valor total em estoque: %s",
				visibleRows, tableModel.getRowCount(), totalQty, currencyFmt.format(totalValue)));
	}

	public JXTable getTable() {
		return table;
	}

	public static List<ProductItem> createSampleProducts() {
		return List.of(
				new ProductItem("PRD-1001", "Workstation Xeon 32GB ECC", "Hardware", 14, new BigDecimal("8490.00"), "Ativo"),
				new ProductItem("PRD-1002", "Monitor 27\" 4K IPS USB-C", "Periféricos", 28, new BigDecimal("2650.00"), "Ativo"),
				new ProductItem("PRD-1003", "Switch Gerenciável 24 Portas PoE+", "Redes", 4, new BigDecimal("3190.50"), "Estoque Baixo"),
				new ProductItem("PRD-1004", "Licença ERP Corporativo (Anual)", "Software", 120, new BigDecimal("490.00"), "Ativo"),
				new ProductItem("PRD-1005", "SSD NVMe Enterprise 2TB", "Hardware", 35, new BigDecimal("1180.00"), "Ativo"),
				new ProductItem("PRD-1006", "Teclado Mecânico ABNT2 Silencioso", "Periféricos", 3, new BigDecimal("420.00"), "Estoque Baixo"),
				new ProductItem("PRD-1007", "Firewall UTM Appliance Rack 1U", "Redes", 0, new BigDecimal("6890.00"), "Indisponível"),
				new ProductItem("PRD-1008", "Suporte Técnico SLA 24x7", "Serviços", 50, new BigDecimal("950.00"), "Ativo"),
				new ProductItem("PRD-1009", "Nobreak Senoidal 3000VA", "Hardware", 9, new BigDecimal("2190.00"), "Ativo"),
				new ProductItem("PRD-1010", "Mouse Ergonômico Sem Fio", "Periféricos", 42, new BigDecimal("289.90"), "Ativo"),
				new ProductItem("PRD-1011", "Módulo BI & Relatórios Avançados", "Software", 18, new BigDecimal("1250.00"), "Ativo"),
				new ProductItem("PRD-1012", "Access Point Wi-Fi 6E Corporativo", "Redes", 2, new BigDecimal("1490.00"), "Estoque Baixo"));
	}

	public static class ProductTableModel extends AbstractTableModel {
		private static final String[] COLUMNS = {"Código", "Descrição", "Categoria", "Quantidade", "Valor", "Situação"};
		private final List<ProductItem> items;

		public ProductTableModel(List<ProductItem> items) {
			this.items = new ArrayList<>(items);
		}

		public ProductItem getItem(int rowIndex) {
			return items.get(rowIndex);
		}

		@Override
		public int getRowCount() {
			return items.size();
		}

		@Override
		public int getColumnCount() {
			return COLUMNS.length;
		}

		@Override
		public String getColumnName(int column) {
			return COLUMNS[column];
		}

		@Override
		public Class<?> getColumnClass(int columnIndex) {
			return switch (columnIndex) {
				case 3 -> Integer.class;
				case 4 -> BigDecimal.class;
				default -> String.class;
			};
		}

		@Override
		public Object getValueAt(int rowIndex, int columnIndex) {
			ProductItem p = items.get(rowIndex);
			return switch (columnIndex) {
				case 0 -> p.codigo();
				case 1 -> p.descricao();
				case 2 -> p.categoria();
				case 3 -> p.quantidade();
				case 4 -> p.valor();
				case 5 -> p.situacao();
				default -> "";
			};
		}
	}

	private static class StatusCellRenderer extends DefaultTableCellRenderer {
		@Override
		public Component getTableCellRendererComponent(
				javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(SwingConstants.CENTER);
			setFont(getFont().deriveFont(Font.BOLD));
			if (!isSelected && value != null) {
				boolean dark = FlatThemeColors.isDarkTheme();
				switch (value.toString()) {
					case "Ativo" -> setForeground(dark ? new Color(129, 199, 132) : new Color(27, 94, 32));
					case "Estoque Baixo" -> setForeground(dark ? new Color(255, 213, 79) : new Color(230, 81, 0));
					case "Indisponível" -> setForeground(dark ? new Color(239, 154, 154) : new Color(183, 28, 28));
					default -> setForeground(table.getForeground());
				}
			}
			return this;
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			FlatSwingXSupport.installLight();
			JFrame frame = new JFrame("SwingX Modern — JXTable Empresarial");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setContentPane(new EnterpriseTableDemo());
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
		});
	}
}
