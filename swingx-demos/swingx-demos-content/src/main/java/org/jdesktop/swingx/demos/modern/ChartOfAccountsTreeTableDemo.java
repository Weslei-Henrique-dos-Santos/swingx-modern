package org.jdesktop.swingx.demos.modern;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXTreeTable;
import org.jdesktop.swingx.decorator.HighlighterFactory;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;
import org.jdesktop.swingx.treetable.AbstractMutableTreeTableNode;
import org.jdesktop.swingx.treetable.DefaultTreeTableModel;
import org.jdesktop.swingx.treetable.TreeTableNode;

/**
 * Hierarchical Chart of Accounts (Plano de Contas) demonstration using {@link JXTreeTable}.
 * Demonstrates multi-level hierarchy expansion/collapse, inline editing of leaf balances,
 * automatic parent balance roll-up, keyboard navigation, and FlatLaf integration.
 */
public class ChartOfAccountsTreeTableDemo extends JPanel {

	private static final Locale PT_BR = new Locale("pt", "BR");

	private final JXTreeTable treeTable;
	private final ChartOfAccountsModel model;
	private final JLabel statusLabel;

	public ChartOfAccountsTreeTableDemo() {
		super(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JXHeader header = new JXHeader();
		header.setTitle("Plano de Contas Hierárquico — JXTreeTable");
		header.setDescription("Navegação hierárquica pelo teclado, expansão/recolhimento, edição de saldos analíticos com recálculo automático dos grupos sintéticos.");
		add(header, BorderLayout.NORTH);

		AccountNode root = buildSampleChartOfAccounts();
		this.model = new ChartOfAccountsModel(root);
		this.treeTable = new JXTreeTable(model);
		configureTreeTable();

		JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
		JButton expandAll = new JButton("Expandir Tudo");
		expandAll.addActionListener(e -> treeTable.expandAll());

		JButton collapseAll = new JButton("Recolher Tudo");
		collapseAll.addActionListener(e -> treeTable.collapseAll());

		JButton packAll = new JButton("Ajustar Colunas");
		packAll.addActionListener(e -> treeTable.packAll());

		toolbar.add(expandAll);
		toolbar.add(collapseAll);
		toolbar.add(packAll);
		toolbar.add(new JLabel("   Dica: clique duas vezes no saldo de uma conta Analítica para editar."));

		JPanel center = new JPanel(new BorderLayout(0, 6));
		center.add(toolbar, BorderLayout.NORTH);
		JScrollPane scrollPane = new JScrollPane(treeTable);
		scrollPane.setPreferredSize(new Dimension(920, 420));
		center.add(scrollPane, BorderLayout.CENTER);
		add(center, BorderLayout.CENTER);

		statusLabel = new JLabel("Selecione uma conta para ver detalhes.");
		statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 4));
		add(statusLabel, BorderLayout.SOUTH);

		treeTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int row = treeTable.getSelectedRow();
				if (row >= 0) {
					Object node = treeTable.getPathForRow(row).getLastPathComponent();
					if (node instanceof AccountNode acc) {
						NumberFormat nf = NumberFormat.getCurrencyInstance(PT_BR);
						statusLabel.setText(String.format(
								"Conta selecionada: %s — %s (%s / %s) | Saldo: %s",
								acc.getCode(), acc.getName(), acc.getType(), acc.getNature(), nf.format(acc.getComputedBalance())));
					}
				}
			}
		});

		treeTable.expandAll();
		treeTable.packAll();
	}

	private void configureTreeTable() {
		treeTable.setName("chartOfAccountsTreeTable");
		treeTable.getAccessibleContext().setAccessibleName("Tabela Hierárquica de Plano de Contas");
		treeTable.setRootVisible(false);
		treeTable.setShowsRootHandles(true);
		treeTable.setRowHeight(28);
		treeTable.setColumnControlVisible(true);
		treeTable.setFillsViewportHeight(true);
		treeTable.setShowGrid(true, false);
		treeTable.addHighlighter(HighlighterFactory.createSimpleStriping());

		NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(PT_BR);
		DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
			@Override
			protected void setValue(Object value) {
				setText(value instanceof BigDecimal bd ? currencyFmt.format(bd) : "");
			}
		};
		currencyRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
		treeTable.getColumnModel().getColumn(4).setCellRenderer(currencyRenderer);
	}

	public JXTreeTable getTreeTable() {
		return treeTable;
	}

	public static AccountNode buildSampleChartOfAccounts() {
		AccountNode root = new AccountNode("0", "Plano de Contas", "Raiz", "-", BigDecimal.ZERO);

		AccountNode ativo = new AccountNode("1", "ATIVO", "Sintética", "Devedora", BigDecimal.ZERO);
		AccountNode ativoCirc = new AccountNode("1.1", "Ativo Circulante", "Sintética", "Devedora", BigDecimal.ZERO);
		ativoCirc.add(new AccountNode("1.1.01", "Caixa Geral", "Analítica", "Devedora", new BigDecimal("48500.00")));
		ativoCirc.add(new AccountNode("1.1.02", "Bancos Conta Movimento", "Analítica", "Devedora", new BigDecimal("312400.75")));
		ativoCirc.add(new AccountNode("1.1.03", "Contas a Receber de Clientes", "Analítica", "Devedora", new BigDecimal("185920.00")));
		ativoCirc.add(new AccountNode("1.1.04", "Estoques de Mercadorias", "Analítica", "Devedora", new BigDecimal("246300.50")));
		ativo.add(ativoCirc);

		AccountNode ativoNaoCirc = new AccountNode("1.2", "Ativo Não Circulante", "Sintética", "Devedora", BigDecimal.ZERO);
		ativoNaoCirc.add(new AccountNode("1.2.01", "Equipamentos de TI", "Analítica", "Devedora", new BigDecimal("164000.00")));
		ativoNaoCirc.add(new AccountNode("1.2.02", "Licenças e Softwares", "Analítica", "Devedora", new BigDecimal("58200.00")));
		ativo.add(ativoNaoCirc);

		AccountNode passivo = new AccountNode("2", "PASSIVO", "Sintética", "Credora", BigDecimal.ZERO);
		AccountNode passivoCirc = new AccountNode("2.1", "Passivo Circulante", "Sintética", "Credora", BigDecimal.ZERO);
		passivoCirc.add(new AccountNode("2.1.01", "Fornecedores Nacionais", "Analítica", "Credora", new BigDecimal("128750.00")));
		passivoCirc.add(new AccountNode("2.1.02", "Obrigações Trabalhistas", "Analítica", "Credora", new BigDecimal("74320.25")));
		passivoCirc.add(new AccountNode("2.1.03", "Impostos a Recolher", "Analítica", "Credora", new BigDecimal("41680.00")));
		passivo.add(passivoCirc);

		AccountNode pl = new AccountNode("3", "PATRIMÔNIO LÍQUIDO", "Sintética", "Credora", BigDecimal.ZERO);
		pl.add(new AccountNode("3.1.01", "Capital Social Integralizado", "Analítica", "Credora", new BigDecimal("500000.00")));
		pl.add(new AccountNode("3.1.02", "Reservas de Lucros", "Analítica", "Credora", new BigDecimal("270571.00")));

		AccountNode receitas = new AccountNode("4", "RECEITAS OPERACIONAIS", "Sintética", "Credora", BigDecimal.ZERO);
		receitas.add(new AccountNode("4.1.01", "Venda de Produtos", "Analítica", "Credora", new BigDecimal("428900.00")));
		receitas.add(new AccountNode("4.1.02", "Prestação de Serviços", "Analítica", "Credora", new BigDecimal("196400.00")));

		AccountNode despesas = new AccountNode("5", "DESPESAS OPERACIONAIS", "Sintética", "Devedora", BigDecimal.ZERO);
		despesas.add(new AccountNode("5.1.01", "Folha de Pagamento", "Analítica", "Devedora", new BigDecimal("215000.00")));
		despesas.add(new AccountNode("5.1.02", "Infraestrutura e Cloud", "Analítica", "Devedora", new BigDecimal("48900.00")));
		despesas.add(new AccountNode("5.1.03", "Despesas Administrativas", "Analítica", "Devedora", new BigDecimal("32150.00")));

		root.add(ativo);
		root.add(passivo);
		root.add(pl);
		root.add(receitas);
		root.add(despesas);
		return root;
	}

	public static class AccountNode extends AbstractMutableTreeTableNode {
		private final String code;
		private final String name;
		private final String type;
		private final String nature;
		private BigDecimal balance;

		public AccountNode(String code, String name, String type, String nature, BigDecimal balance) {
			super(code + " - " + name);
			this.code = code;
			this.name = name;
			this.type = type;
			this.nature = nature;
			this.balance = balance != null ? balance : BigDecimal.ZERO;
		}

		public String getCode() {
			return code;
		}

		public String getName() {
			return name;
		}

		public String getType() {
			return type;
		}

		public String getNature() {
			return nature;
		}

		public BigDecimal getComputedBalance() {
			if (getChildCount() == 0) {
				return balance;
			}
			BigDecimal sum = BigDecimal.ZERO;
			for (int i = 0; i < getChildCount(); i++) {
				TreeTableNode child = getChildAt(i);
				if (child instanceof AccountNode acc) {
					sum = sum.add(acc.getComputedBalance());
				}
			}
			return sum;
		}

		@Override
		public int getColumnCount() {
			return 5;
		}

		@Override
		public Object getValueAt(int column) {
			return switch (column) {
				case 0 -> code;
				case 1 -> name;
				case 2 -> type;
				case 3 -> nature;
				case 4 -> getComputedBalance();
				default -> "";
			};
		}

		@Override
		public boolean isEditable(int column) {
			return column == 4 && getChildCount() == 0;
		}

		@Override
		public void setValueAt(Object aValue, int column) {
			if (column == 4 && getChildCount() == 0 && aValue != null) {
				try {
					if (aValue instanceof BigDecimal bd) {
						this.balance = bd;
					} else {
						String normalized = aValue.toString().replaceAll("[^0-9,.-]", "").replace(",", ".");
						if (!normalized.isBlank()) {
							this.balance = new BigDecimal(normalized);
						}
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
	}

	public static class ChartOfAccountsModel extends DefaultTreeTableModel {
		private static final List<String> COLUMNS = List.of("Código", "Conta Contábil", "Tipo", "Natureza", "Saldo (R$)");

		public ChartOfAccountsModel(AccountNode root) {
			super(root, COLUMNS);
		}

		@Override
		public Class<?> getColumnClass(int column) {
			return column == 4 ? BigDecimal.class : String.class;
		}

		@Override
		public void setValueAt(Object value, Object node, int column) {
			super.setValueAt(value, node, column);
			// Notify ancestor nodes so parent totals repaint immediately
			if (node instanceof AccountNode acc) {
				TreeTableNode parent = acc.getParent();
				while (parent != null && parent != getRoot()) {
					modelSupport.firePathChanged(new javax.swing.tree.TreePath(getPathToRoot(parent)));
					parent = parent.getParent();
				}
			}
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			FlatSwingXSupport.installLight();
			JFrame frame = new JFrame("SwingX Modern — JXTreeTable Plano de Contas");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setContentPane(new ChartOfAccountsTreeTableDemo());
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
		});
	}
}
