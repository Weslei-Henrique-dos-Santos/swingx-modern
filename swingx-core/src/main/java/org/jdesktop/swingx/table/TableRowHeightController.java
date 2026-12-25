/*
 * $Id$
 *
 * Copyright 2009 Sun Microsystems, Inc., 4150 Network Circle,
 * Santa Clara, California 95054, U.S.A. All rights reserved.
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 *
 */
package org.jdesktop.swingx.table;

import static org.jdesktop.swingx.table.TableUtilities.isDataChanged;
import static org.jdesktop.swingx.table.TableUtilities.isInsert;
import static org.jdesktop.swingx.table.TableUtilities.isStructureChanged;
import static org.jdesktop.swingx.table.TableUtilities.isUpdate;
import static org.jdesktop.swingx.table.TableUtilities.setPreferredRowHeight;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.logging.Logger;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SwingUtilities;
import javax.swing.event.RowSorterEvent;
import javax.swing.event.RowSorterListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;

/**
 * A controller to adjust JTable rowHeight based on sizing requirements of its renderers.
 *
 * @author Jeanette Winzenburg, Berlin
 */
public class TableRowHeightController {

	private JTable table;
	private TableModel installedModel;
	private RowSorter<?> installedRowSorter;
	private TableModelListener tableModelListener;
	private PropertyChangeListener tablePropertyListener;
	private RowSorterListener rowSorterListener;

	/**
	 * Instantiates an unbound TableRowHeightController.
	 */
	public TableRowHeightController() {
		this(null);
	}

	/**
	 * Instantiates a TableRowHeightController and installs itself to the given table.
	 * The row heights of all visible rows are automatically adjusted on model changes.
	 *
	 * @param table the table to control.
	 */
	public TableRowHeightController(JTable table) {
		install(table);
	}

	/**
	 * Installs this controller on the given table. Releases control from previously
	 * installed table, if any.
	 * @param table the table to install upon.
	 */
	public void install(JTable table) {
		release();
		if (table != null) {
			this.table = table;
			installListeners();
			updatePreferredRowHeights();
		}
	}

	/**
	 * Release this controller from its table. Does nothing if no table installed.
	 *
	 */
	public void release() {
		if (table == null) return;
		uninstallListeners();
		installedModel = null;
		installedRowSorter = null;
		table = null;
	}

	/**
	 * Sets the row heights of the rows in the range of first- to lastRow, inclusive.
	 * The coordinates are model indices.
	 *
	 * @param firstRow the first row in model coordinates
	 * @param lastRow the last row in model coordinates
	 */
	protected void updatePreferredRowHeights(int firstRow, int lastRow) {
		if (table == null) return;
		TableModel model = table.getModel();
		if (model == null) return;
		int modelRowCount = model.getRowCount();
		int viewRowCount = table.getRowCount();
		if (modelRowCount <= 0 || viewRowCount <= 0) return;

		int start = Math.max(0, firstRow);
		int end = Math.min(lastRow, modelRowCount - 1);
		for (int row = start; row <= end; row++) {
			int viewRow = table.convertRowIndexToView(row);
			if (viewRow >= 0 && viewRow < viewRowCount) {
				setPreferredRowHeight(table, viewRow);
			}
		}
	}

	/**
	 * Sets the row heights of all rows.
	 */
	protected void updatePreferredRowHeights() {
		if (table == null) return;
		TableModel model = table.getModel();
		if (model == null || table.getRowCount() == 0 || model.getRowCount() == 0) return;
		updatePreferredRowHeights(0, model.getRowCount() - 1);
	}

	/**
	 * Rewires the {@link TableModelListener} from the previous model to the current table model
	 * without leaving stale or duplicate listeners, and recalculates preferred row heights.
	 *
	 * @param oldValue the previous table model, may be {@code null}
	 */
	protected void updateModel(TableModel oldValue) {
		TableModelListener listener = getTableModelListener();
		if (oldValue != null) {
			oldValue.removeTableModelListener(listener);
		}
		if (installedModel != null && installedModel != oldValue) {
			installedModel.removeTableModelListener(listener);
		}
		if (table == null) {
			installedModel = null;
			return;
		}
		TableModel currentModel = table.getModel();
		if (currentModel != null) {
			// Guard against duplicate registrations if updateModel is invoked multiple times
			currentModel.removeTableModelListener(listener);
			currentModel.addTableModelListener(listener);
		}
		installedModel = currentModel;
		updatePreferredRowHeights();
	}

	/**
	 * Rewires the {@link RowSorterListener} from the previous row sorter to the current table row
	 * sorter and recalculates preferred row heights.
	 * <p>
	 * Both {@link JTable#setModel(TableModel)} (when {@code autoCreateRowSorter} is enabled) and
	 * {@link org.jdesktop.swingx.JXTable#setModel(TableModel)} invoke
	 * {@link JTable#setRowSorter(RowSorter)} <em>after</em> firing the {@code "model"} property
	 * change, which clears {@code JTable}'s internal per-row height map ({@code rowModel = null}).
	 * Handling {@code "rowSorter"} ensures row heights are always recomputed after that reset.
	 *
	 * @param oldValue the previous row sorter, may be {@code null}
	 */
	protected void updateRowSorter(RowSorter<?> oldValue) {
		RowSorterListener listener = getRowSorterListener();
		if (oldValue != null) {
			oldValue.removeRowSorterListener(listener);
		}
		if (installedRowSorter != null && installedRowSorter != oldValue) {
			installedRowSorter.removeRowSorterListener(listener);
		}
		if (table == null) {
			installedRowSorter = null;
			return;
		}
		RowSorter<?> currentSorter = table.getRowSorter();
		if (currentSorter != null) {
			currentSorter.removeRowSorterListener(listener);
			currentSorter.addRowSorterListener(listener);
		}
		installedRowSorter = currentSorter;
		updatePreferredRowHeights();
	}

	/**
	 * @return
	 */
	protected PropertyChangeListener createTablePropertyListener() {
		PropertyChangeListener l = new PropertyChangeListener() {

			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				invokedPropertyChanged(evt);
			}

			/**
			 * @param evt
			 */
			private void invokedPropertyChanged(final PropertyChangeEvent evt) {
				final String propertyName = evt.getPropertyName();
				if (!"model".equals(propertyName)
						&& !"rowSorter".equals(propertyName)
						&& !"font".equals(propertyName)) {
					return;
				}
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						if (table == null) return;
						if ("model".equals(propertyName)) {
							updateModel((TableModel) evt.getOldValue());
						} else if ("rowSorter".equals(propertyName)) {
							updateRowSorter((RowSorter<?>) evt.getOldValue());
						} else if ("font".equals(propertyName)) {
							updatePreferredRowHeights();
						}
					}
				});
			}
		};
		return l;
	}

	protected TableModelListener createTableModelListener() {
		TableModelListener l = new TableModelListener() {
			@Override
			public void tableChanged(final TableModelEvent e) {
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						invokedTableChanged(e);
					}
				});
			}

			private void invokedTableChanged(TableModelEvent e) {
				if (table == null) return;
				if (e != null && e.getSource() != table.getModel()) {
					// Ignore stale events originating from a previously detached model
					return;
				}
				if (isStructureChanged(e) || isDataChanged(e)) {
					updatePreferredRowHeights();
				} else if (isUpdate(e) || isInsert(e)) {
					updatePreferredRowHeights(e.getFirstRow(), e.getLastRow());
				}
				// do nothing on delete
			}
		};
		return l;
	}

	/**
	 * Creates the {@link RowSorterListener} that keeps row heights aligned with renderer
	 * requirements when rows are sorted or filtered.
	 *
	 * @return the created {@link RowSorterListener}
	 */
	protected RowSorterListener createRowSorterListener() {
		return new RowSorterListener() {
			@Override
			public void sorterChanged(final RowSorterEvent e) {
				if (e == null || e.getType() != RowSorterEvent.Type.SORTED) {
					return;
				}
				SwingUtilities.invokeLater(new Runnable() {
					@Override
					public void run() {
						if (table == null || e.getSource() != table.getRowSorter()) {
							return;
						}
						updatePreferredRowHeights();
					}
				});
			}
		};
	}

	/**
	 *
	 */
	private void uninstallListeners() {
		table.removePropertyChangeListener(getPropertyChangeListener());
		TableModelListener modelListener = getTableModelListener();
		if (installedModel != null) {
			installedModel.removeTableModelListener(modelListener);
		}
		TableModel currentModel = table.getModel();
		if (currentModel != null && currentModel != installedModel) {
			currentModel.removeTableModelListener(modelListener);
		}
		RowSorterListener sorterListener = getRowSorterListener();
		if (installedRowSorter != null) {
			installedRowSorter.removeRowSorterListener(sorterListener);
		}
		RowSorter<?> currentSorter = table.getRowSorter();
		if (currentSorter != null && currentSorter != installedRowSorter) {
			currentSorter.removeRowSorterListener(sorterListener);
		}
	}

	private void installListeners() {
		PropertyChangeListener propListener = getPropertyChangeListener();
		table.removePropertyChangeListener(propListener);
		table.addPropertyChangeListener(propListener);

		TableModelListener modelListener = getTableModelListener();
		TableModel currentModel = table.getModel();
		if (currentModel != null) {
			currentModel.removeTableModelListener(modelListener);
			currentModel.addTableModelListener(modelListener);
		}
		installedModel = currentModel;

		RowSorterListener sorterListener = getRowSorterListener();
		RowSorter<?> currentSorter = table.getRowSorter();
		if (currentSorter != null) {
			currentSorter.removeRowSorterListener(sorterListener);
			currentSorter.addRowSorterListener(sorterListener);
		}
		installedRowSorter = currentSorter;
	}

	/**
	 * @return
	 */
	protected TableModelListener getTableModelListener() {
		if (tableModelListener == null) {
			tableModelListener = createTableModelListener();
		}
		return tableModelListener;
	}

	/**
	 * @return
	 */
	protected PropertyChangeListener getPropertyChangeListener() {
		if (tablePropertyListener == null) {
			tablePropertyListener = createTablePropertyListener();
		}
		return tablePropertyListener;
	}

	/**
	 * Returns the lazily created {@link RowSorterListener}.
	 *
	 * @return the {@link RowSorterListener}
	 */
	protected RowSorterListener getRowSorterListener() {
		if (rowSorterListener == null) {
			rowSorterListener = createRowSorterListener();
		}
		return rowSorterListener;
	}

	@SuppressWarnings("unused")
	private static final Logger LOG = Logger.getLogger(TableRowHeightController.class.getName());
}
