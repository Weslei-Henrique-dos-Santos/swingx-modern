package org.jdesktop.swingx;

import static org.assertj.core.api.Assertions.assertThat;

import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.DefaultListModel;
import javax.swing.RowFilter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import org.jdesktop.swingx.calendar.JavaTimeDateAdapter;
import org.jdesktop.swingx.table.TableColumnExt;
import org.jdesktop.swingx.treetable.DefaultMutableTreeTableNode;
import org.jdesktop.swingx.treetable.DefaultTreeTableModel;
import org.junit.jupiter.api.Test;

/**
 * Automated JUnit 5 regression tests verifying SwingX Modern component construction,
 * no-arg JavaBeans constructors, JXTable sorting/filtering/column visibility,
 * JXTreeTable hierarchy, java.time calendar adapters, and collapsible panels.
 */
class ModernComponentsRegressionTest {

	@Test
	void shouldConstructAllPaletteComponentsWithNoArgConstructors() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			assertThat(new JXTable()).isNotNull();
			assertThat(new JXTreeTable()).isNotNull();
			assertThat(new JXDatePicker()).isNotNull();
			assertThat(new JXMonthView()).isNotNull();
			assertThat(new JXTaskPane()).isNotNull();
			assertThat(new JXTaskPaneContainer()).isNotNull();
			assertThat(new JXCollapsiblePane()).isNotNull();
			assertThat(new JXSearchField()).isNotNull();
			assertThat(new JXStatusBar()).isNotNull();
			assertThat(new JXComboBox<>()).isNotNull();
			assertThat(new JXList<>()).isNotNull();
			assertThat(new JXHeader()).isNotNull();
			assertThat(new JXBusyLabel()).isNotNull();
			assertThat(new JXLoginPane()).isNotNull();
			assertThat(new JXMultiSplitPane()).isNotNull();
			assertThat(new JXTextField()).isNotNull();
			assertThat(new JXFormattedTextField()).isNotNull();
		});
	}

	@Test
	void shouldSortFilterSelectAndToggleColumnsInJXTable() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			DefaultTableModel model = new DefaultTableModel(
					new Object[][] {
						{"PRD-003", "Monitor 4K", "Periféricos", 10},
						{"PRD-001", "Workstation", "Hardware", 5},
						{"PRD-002", "Switch 24P", "Redes", 2}
					},
					new Object[] {"Código", "Descrição", "Categoria", "Quantidade"});
			JXTable table = new JXTable(model);
			table.setColumnControlVisible(true);

			// Sorting ascending by Código
			table.setSortOrder(0, SortOrder.ASCENDING);
			assertThat(table.getValueAt(0, 0)).isEqualTo("PRD-001");
			assertThat(table.getValueAt(2, 0)).isEqualTo("PRD-003");

			// Filtering by Categoria
			table.setRowFilter(RowFilter.regexFilter("^Hardware$", 2));
			assertThat(table.getRowCount()).isEqualTo(1);
			assertThat(table.getValueAt(0, 1)).isEqualTo("Workstation");

			// Selection
			table.setRowSelectionInterval(0, 0);
			assertThat(table.getSelectedRow()).isEqualTo(0);

			// Column visibility via TableColumnExt
			TableColumnExt qtyColumn = table.getColumnExt("Quantidade");
			assertThat(qtyColumn.isVisible()).isTrue();
			qtyColumn.setVisible(false);
			assertThat(table.getColumnCount()).isEqualTo(3);
			qtyColumn.setVisible(true);
			assertThat(table.getColumnCount()).isEqualTo(4);
		});
	}

	@Test
	void shouldExpandCollapseAndReadValuesInJXTreeTable() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			DefaultMutableTreeTableNode root = new DefaultMutableTreeTableNode("Plano de Contas");
			DefaultMutableTreeTableNode ativo = new DefaultMutableTreeTableNode("1 - Ativo");
			DefaultMutableTreeTableNode caixa = new DefaultMutableTreeTableNode("1.1 - Caixa");
			ativo.add(caixa);
			root.add(ativo);

			DefaultTreeTableModel model = new DefaultTreeTableModel(root, List.of("Conta"));
			JXTreeTable treeTable = new JXTreeTable(model);
			treeTable.setRootVisible(false);

			assertThat(treeTable.getRowCount()).isEqualTo(1);
			treeTable.expandAll();
			assertThat(treeTable.getRowCount()).isEqualTo(2);
			treeTable.collapseAll();
			assertThat(treeTable.getRowCount()).isEqualTo(1);
		});
	}

	@Test
	void shouldSupportJavaTimeLocalDateAndLocalDateTimeOnCalendars() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			JXDatePicker picker = new JXDatePicker();
			picker.setTimeZone(TimeZone.getTimeZone("UTC"));

			AtomicBoolean dateEventFired = new AtomicBoolean(false);
			PropertyChangeListener listener = evt -> {
				if ("date".equals(evt.getPropertyName())) {
					dateEventFired.set(true);
				}
			};
			picker.addPropertyChangeListener(listener);

			LocalDate expectedDate = LocalDate.of(2026, 12, 13);
			picker.setLocalDate(expectedDate);
			assertThat(dateEventFired.get()).isTrue();
			assertThat(picker.getDate()).isNotNull();
			assertThat(picker.getLocalDate()).isEqualTo(expectedDate);

			LocalDateTime expectedDateTime = LocalDateTime.of(2026, 12, 13, 14, 30);
			java.time.ZoneId utc = java.time.ZoneId.of("UTC");
			assertThat(JavaTimeDateAdapter.toLocalDateTime(
							JavaTimeDateAdapter.toDate(expectedDateTime, utc), utc))
					.isEqualTo(expectedDateTime);
			picker.setLocalDateTime(expectedDateTime);
			assertThat(picker.getLocalDateTime()).isNotNull();
			assertThat(picker.getLocalDateTime().toLocalDate()).isEqualTo(expectedDate);

			picker.setLocalDate(null);
			assertThat(picker.getDate()).isNull();
			assertThat(picker.getLocalDate()).isNull();

			JXMonthView monthView = new JXMonthView();
			monthView.setTimeZone(TimeZone.getTimeZone("UTC"));
			monthView.setSelectionLocalDate(expectedDate);
			assertThat(monthView.getSelectionLocalDate()).isEqualTo(expectedDate);
			assertThat(monthView.getSelectionLocalDates()).containsExactly(expectedDate);

			assertThat(JavaTimeDateAdapter.toDate((LocalDate) null)).isNull();
			assertThat(JavaTimeDateAdapter.toLocalDate(null)).isNull();
		});
	}

	@Test
	void shouldToggleCollapsibleAndTaskPaneStatesAndFilterJXList() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			JXCollapsiblePane collapsible = new JXCollapsiblePane();
			collapsible.setAnimated(false);
			assertThat(collapsible.isCollapsed()).isFalse();
			collapsible.setCollapsed(true);
			assertThat(collapsible.isCollapsed()).isTrue();

			JXTaskPane taskPane = new JXTaskPane();
			taskPane.setAnimated(false);
			taskPane.setTitle("Financeiro");
			assertThat(taskPane.getTitle()).isEqualTo("Financeiro");
			taskPane.setCollapsed(true);
			assertThat(taskPane.isCollapsed()).isTrue();

			DefaultListModel<String> listModel = new DefaultListModel<>();
			listModel.addElement("Alpha");
			listModel.addElement("Beta");
			listModel.addElement("Gamma");
			JXList<String> list = new JXList<>(listModel);
			list.setAutoCreateRowSorter(true);
			list.setRowFilter(RowFilter.regexFilter("Beta"));
			assertThat(list.getElementCount()).isEqualTo(1);
			assertThat(list.getElementAt(0)).isEqualTo("Beta");
		});
	}
}
