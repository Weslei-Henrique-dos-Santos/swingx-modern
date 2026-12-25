package org.jdesktop.swingx.plaf.flatlaf;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.jdesktop.swingx.JXBusyLabel;
import org.jdesktop.swingx.JXCollapsiblePane;
import org.jdesktop.swingx.JXComboBox;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.JXMultiSplitPane;
import org.jdesktop.swingx.JXSearchField;
import org.jdesktop.swingx.JXStatusBar;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;
import org.jdesktop.swingx.JXTreeTable;
import org.jdesktop.swingx.plaf.LookAndFeelAddons;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport.FlatTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FlatLafIntegrationTest {

	@AfterEach
	void restoreCrossPlatformLookAndFeel() {
		FlatSwingXSupport.switchLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
	}

	@ParameterizedTest
	@EnumSource(FlatTheme.class)
	void shouldInstallFlatThemeAndConstructAllModernComponents(FlatTheme theme) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			assertThat(FlatSwingXSupport.install(theme)).isTrue();
			assertThat(FlatSwingXSupport.isFlatLafActive()).isTrue();
			assertThat(LookAndFeelAddons.getAddon()).isInstanceOf(FlatLookAndFeelAddons.class);

			boolean expectDark = theme == FlatTheme.DARK || theme == FlatTheme.DARCULA;
			assertThat(FlatSwingXSupport.isDarkTheme()).isEqualTo(expectDark);

			JXTable table = new JXTable(4, 3);
			FlatSwingXSupport.configureEnterpriseTable(table);
			assertThat(table.isColumnControlVisible()).isTrue();
			assertThat(table.getRowHeight()).isGreaterThanOrEqualTo(26);

			JXTreeTable treeTable = new JXTreeTable();
			FlatSwingXSupport.configureEnterpriseTreeTable(treeTable);
			assertThat(treeTable.isColumnControlVisible()).isTrue();

			JXDatePicker datePicker = new JXDatePicker();
			JXMonthView monthView = new JXMonthView();
			JXTaskPane taskPane = new JXTaskPane();
			JXTaskPaneContainer taskPaneContainer = new JXTaskPaneContainer();
			taskPaneContainer.add(taskPane);
			JXCollapsiblePane collapsiblePane = new JXCollapsiblePane();
			JXSearchField searchField = new JXSearchField("Search...");
			JXStatusBar statusBar = new JXStatusBar();
			JXComboBox<String> comboBox = new JXComboBox<>(new String[] {"A", "B"});
			JXHeader header = new JXHeader("Title", "Description");
			JXBusyLabel busyLabel = new JXBusyLabel();
			JXMultiSplitPane multiSplitPane = new JXMultiSplitPane();
			FlatSwingXSupport.configureMultiSplitPane(multiSplitPane);

			assertThat(taskPane.getUI()).isInstanceOf(FlatTaskPaneUI.class);
			assertThat(statusBar.getUI()).isInstanceOf(FlatStatusBarUI.class);
			assertThat(header.getUI()).isInstanceOf(FlatHeaderUI.class);
			assertThat(datePicker.getUI()).isNotNull();
			assertThat(monthView.getUI()).isNotNull();
			assertThat(collapsiblePane).isNotNull();
			assertThat(searchField.getFindButton()).isNotNull();
			assertThat(comboBox.getItemCount()).isEqualTo(2);
			assertThat(busyLabel.getBusyPainter()).isNotNull();
			assertThat(multiSplitPane.getDividerSize()).isEqualTo(6);
		});
	}

	@Test
	void shouldSwitchThemesAtRuntimeAndPreserveClassicLookAndFeelCompatibility() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			JXTaskPane taskPane = new JXTaskPane();
			JXStatusBar statusBar = new JXStatusBar();
			JXHeader header = new JXHeader("Enterprise", "Live theme switch");

			assertThat(FlatSwingXSupport.switchTheme(FlatTheme.LIGHT)).isTrue();
			Color lightBg = UIManager.getColor("TaskPane.background");
			assertThat(FlatThemeColors.isDarkTheme()).isFalse();

			assertThat(FlatSwingXSupport.switchTheme(FlatTheme.DARK)).isTrue();
			Color darkBg = UIManager.getColor("TaskPane.background");
			assertThat(FlatThemeColors.isDarkTheme()).isTrue();
			assertThat(darkBg).isNotEqualTo(lightBg);

			SwingUtilities.updateComponentTreeUI(taskPane);
			SwingUtilities.updateComponentTreeUI(statusBar);
			SwingUtilities.updateComponentTreeUI(header);
			assertThat(taskPane.getUI()).isInstanceOf(FlatTaskPaneUI.class);
			assertThat(statusBar.getUI()).isInstanceOf(FlatStatusBarUI.class);
			assertThat(header.getUI()).isInstanceOf(FlatHeaderUI.class);

			// Switch to IntelliJ and Darcula live
			assertThat(FlatSwingXSupport.switchTheme(FlatTheme.INTELLIJ)).isTrue();
			assertThat(FlatSwingXSupport.isDarkTheme()).isFalse();
			assertThat(FlatSwingXSupport.switchTheme(FlatTheme.DARCULA)).isTrue();
			assertThat(FlatSwingXSupport.isDarkTheme()).isTrue();

			// Switch back to classic cross-platform Metal LAF
			assertThat(FlatSwingXSupport.switchLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName())).isTrue();
			assertThat(FlatSwingXSupport.isFlatLafActive()).isFalse();
			assertThat(LookAndFeelAddons.getAddon()).isNotInstanceOf(FlatLookAndFeelAddons.class);

			SwingUtilities.updateComponentTreeUI(taskPane);
			assertThat(taskPane.getUI()).isNotInstanceOf(FlatTaskPaneUI.class);
		});
	}
}
