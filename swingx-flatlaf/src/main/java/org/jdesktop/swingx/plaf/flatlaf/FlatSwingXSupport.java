package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.Dimension;
import java.awt.Window;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import org.jdesktop.swingx.JXMultiSplitPane;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.JXTreeTable;
import org.jdesktop.swingx.decorator.HighlighterFactory;
import org.jdesktop.swingx.plaf.LookAndFeelAddons;

/**
 * Convenience entry point for installing and live-switching FlatLaf themes
 * ({@link FlatTheme#LIGHT}, {@link FlatTheme#DARK}, {@link FlatTheme#INTELLIJ},
 * {@link FlatTheme#DARCULA}) together with SwingX components.
 * <p>
 * FlatLaf remains an optional dependency of SwingX; applications that do not use FlatLaf
 * can continue using SwingX with Metal, Nimbus, Windows, macOS, or GTK Look and Feels.
 */
public final class FlatSwingXSupport {

	/**
	 * Built-in FlatLaf themes officially supported by {@code swingx-flatlaf}.
	 */
	public enum FlatTheme {
		LIGHT("FlatLaf Light", "com.formdev.flatlaf.FlatLightLaf"),
		DARK("FlatLaf Dark", "com.formdev.flatlaf.FlatDarkLaf"),
		INTELLIJ("FlatLaf IntelliJ", "com.formdev.flatlaf.FlatIntelliJLaf"),
		DARCULA("FlatLaf Darcula", "com.formdev.flatlaf.FlatDarculaLaf");

		private final String displayName;
		private final String lafClassName;

		FlatTheme(String displayName, String lafClassName) {
			this.displayName = displayName;
			this.lafClassName = lafClassName;
		}

		public String getDisplayName() {
			return displayName;
		}

		public String getLafClassName() {
			return lafClassName;
		}

		@Override
		public String toString() {
			return displayName;
		}
	}

	private FlatSwingXSupport() {}

	/**
	 * Installs the requested FlatLaf theme and activates {@link FlatLookAndFeelAddons}.
	 *
	 * @param theme the FlatLaf theme to install
	 * @return {@code true} if installed successfully; {@code false} if FlatLaf is unavailable
	 */
	public static boolean install(FlatTheme theme) {
		if (theme == null) {
			throw new IllegalArgumentException("theme must not be null");
		}
		return switchLookAndFeel(theme.getLafClassName());
	}

	public static boolean installLight() {
		return install(FlatTheme.LIGHT);
	}

	public static boolean installDark() {
		return install(FlatTheme.DARK);
	}

	public static boolean installIntelliJ() {
		return install(FlatTheme.INTELLIJ);
	}

	public static boolean installDarcula() {
		return install(FlatTheme.DARCULA);
	}

	/**
	 * Switches to the specified FlatLaf theme at runtime without restarting the application,
	 * refreshing {@link LookAndFeelAddons} and updating all open Swing windows.
	 *
	 * @param theme the target FlatLaf theme
	 * @return {@code true} if the theme switch succeeded
	 */
	public static boolean switchTheme(FlatTheme theme) {
		return install(theme);
	}

	/**
	 * Switches to any Look and Feel (FlatLaf or classic Swing LAF) at runtime,
	 * reinitializing {@link LookAndFeelAddons} and updating all open windows.
	 *
	 * @param lafClassName fully qualified LookAndFeel class name
	 * @return {@code true} if the Look and Feel was installed successfully
	 */
	public static boolean switchLookAndFeel(String lafClassName) {
		if (lafClassName == null || lafClassName.isBlank()) {
			return false;
		}
		try {
			LookAndFeelAddons.setTrackingLookAndFeelChanges(true);
			UIManager.setLookAndFeel(lafClassName);
			// Ensure addon is synchronized even if the LAF class switched between two FlatLaf themes
			String bestAddon = LookAndFeelAddons.getBestMatchAddonClassName();
			LookAndFeelAddons.setAddon(bestAddon);
			updateAllWindows();
			return true;
		} catch (ClassNotFoundException
				| InstantiationException
				| IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			return false;
		}
	}

	/**
	 * Returns {@code true} if any FlatLaf Look and Feel is currently active.
	 */
	public static boolean isFlatLafActive() {
		return FlatLookAndFeelAddons.isFlatLaf(UIManager.getLookAndFeel());
	}

	/**
	 * Returns {@code true} if the currently active theme is dark.
	 */
	public static boolean isDarkTheme() {
		return FlatThemeColors.isDarkTheme();
	}

	/**
	 * Updates the UI tree of all open Swing windows (invoking {@code FlatLaf.updateUI()} when
	 * available, or {@link SwingUtilities#updateComponentTreeUI} otherwise).
	 */
	public static void updateAllWindows() {
		Runnable task = () -> {
			try {
				if (isFlatLafActive()) {
					LookAndFeel laf = UIManager.getLookAndFeel();
					Class<?> flatLafClass = Class.forName(
							"com.formdev.flatlaf.FlatLaf", false, laf.getClass().getClassLoader());
					flatLafClass.getMethod("updateUI").invoke(null);
					return;
				}
			} catch (Throwable ignored) {
				// Fallback to standard Swing tree refresh
			}
			for (Window window : Window.getWindows()) {
				SwingUtilities.updateComponentTreeUI(window);
			}
		};
		if (SwingUtilities.isEventDispatchThread()) {
			task.run();
		} else {
			try {
				SwingUtilities.invokeAndWait(task);
			} catch (Exception ignored) {
				SwingUtilities.invokeLater(task);
			}
		}
	}

	/**
	 * Applies modern enterprise defaults to a {@link JXTable}: DPI-scaled row height,
	 * LAF-aware alternating row striping, column control visibility, and crisp grid spacing.
	 */
	public static void configureEnterpriseTable(JXTable table) {
		if (table == null) {
			return;
		}
		int fontHeight = table.getFont() != null ? table.getFont().getSize() : 13;
		table.setRowHeight(Math.max(26, fontHeight + 14));
		table.setIntercellSpacing(new Dimension(0, 1));
		table.setShowVerticalLines(false);
		table.setShowHorizontalLines(true);
		table.setColumnControlVisible(true);
		table.setRolloverEnabled(true);
		table.setFillsViewportHeight(true);
		table.addHighlighter(HighlighterFactory.createSimpleStriping());
	}

	/**
	 * Applies modern enterprise defaults to a {@link JXTreeTable} while preserving tree expansion,
	 * keyboard navigation, and custom renderers.
	 */
	public static void configureEnterpriseTreeTable(JXTreeTable treeTable) {
		if (treeTable == null) {
			return;
		}
		int fontHeight = treeTable.getFont() != null ? treeTable.getFont().getSize() : 13;
		treeTable.setRowHeight(Math.max(26, fontHeight + 14));
		treeTable.setShowGrid(true, false);
		treeTable.setColumnControlVisible(true);
		treeTable.setFillsViewportHeight(true);
		treeTable.addHighlighter(HighlighterFactory.createSimpleStriping());
	}

	/**
	 * Configures a {@link JXMultiSplitPane} with a theme-aware modern divider painter.
	 */
	public static void configureMultiSplitPane(JXMultiSplitPane splitPane) {
		if (splitPane == null) {
			return;
		}
		splitPane.setDividerSize(6);
		splitPane.setDividerPainter(new JXMultiSplitPane.DividerPainter() {
			@Override
			protected void doPaint(
					java.awt.Graphics2D g,
					org.jdesktop.swingx.MultiSplitLayout.Divider divider,
					int width,
					int height) {
				g.setColor(FlatThemeColors.panelBackground());
				g.fillRect(0, 0, width, height);
				g.setColor(FlatThemeColors.separatorColor());
				if (divider.isVertical()) {
					int x = width / 2;
					g.drawLine(x, 0, x, height);
				} else {
					int y = height / 2;
					g.drawLine(0, y, width, y);
				}
			}
		});
	}
}
