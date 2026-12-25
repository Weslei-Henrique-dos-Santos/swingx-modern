package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.Color;
import java.awt.Font;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.InsetsUIResource;
import org.jdesktop.swingx.JXBusyLabel;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.JXMonthView;
import org.jdesktop.swingx.JXSearchField.LayoutStyle;
import org.jdesktop.swingx.JXStatusBar;
import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.JXTaskPaneContainer;
import org.jdesktop.swingx.JXTitledPanel;
import org.jdesktop.swingx.painter.MattePainter;
import org.jdesktop.swingx.plaf.LookAndFeelAddons;
import org.jdesktop.swingx.plaf.PainterUIResource;
import org.jdesktop.swingx.plaf.ShapeUIResource;
import org.jdesktop.swingx.plaf.basic.BasicLookAndFeelAddons;
import org.kohsuke.MetaInfServices;

/**
 * {@link LookAndFeelAddons} implementation for FlatLaf themes
 * ({@code FlatLightLaf}, {@code FlatDarkLaf}, {@code FlatIntelliJLaf}, {@code FlatDarculaLaf},
 * and any custom {@code com.formdev.flatlaf.FlatLaf} subclass).
 * <p>
 * Registered via {@code META-INF/services/org.jdesktop.swingx.plaf.LookAndFeelAddons}
 * so SwingX automatically discovers and activates it whenever a FlatLaf Look and Feel is active,
 * while remaining completely optional when FlatLaf is not used.
 */
@MetaInfServices(LookAndFeelAddons.class)
public class FlatLookAndFeelAddons extends BasicLookAndFeelAddons {

	@Override
	protected boolean matches() {
		return isFlatLaf(UIManager.getLookAndFeel());
	}

	/**
	 * Safely detects whether the provided {@link LookAndFeel} is a FlatLaf theme
	 * without requiring FlatLaf classes to be present on the classpath.
	 */
	public static boolean isFlatLaf(LookAndFeel laf) {
		if (laf == null) {
			return false;
		}
		Class<?> c = laf.getClass();
		while (c != null) {
			if ("com.formdev.flatlaf.FlatLaf".equals(c.getName())) {
				return true;
			}
			c = c.getSuperclass();
		}
		return false;
	}

	@Override
	public void initialize() {
		// Install FlatLaf theme-aware defaults first so ComponentAddons calling loadDefaults(...)
		// preserve these values without overwriting them with legacy fallback colors.
		installFlatDefaults();
		super.initialize();
	}

	private void installFlatDefaults() {
		boolean dark = FlatThemeColors.isDarkTheme();
		ColorUIResource panelBg = FlatThemeColors.panelBackground();
		ColorUIResource panelFg = FlatThemeColors.panelForeground();
		ColorUIResource surfaceBg = FlatThemeColors.surfaceBackground();
		ColorUIResource mutedFg = FlatThemeColors.mutedForeground();
		ColorUIResource borderColor = FlatThemeColors.borderColor();
		ColorUIResource accent = FlatThemeColors.accentColor();
		ColorUIResource accentFg = FlatThemeColors.contrastForeground(accent);
		ColorUIResource selectionBg = FlatThemeColors.selectionBackground();
		ColorUIResource altRow = FlatThemeColors.alternateRowBackground();

		ColorUIResource taskHeaderBg = FlatThemeColors.asUIResource(
				FlatThemeColors.blend(surfaceBg, panelFg, dark ? 0.06f : 0.04f));
		ColorUIResource taskHeaderEnd = FlatThemeColors.asUIResource(
				FlatThemeColors.blend(surfaceBg, panelFg, dark ? 0.09f : 0.06f));
		ColorUIResource monthHeaderBg = FlatThemeColors.asUIResource(
				FlatThemeColors.blend(surfaceBg, accent, dark ? 0.28f : 0.16f));
		ColorUIResource monthSelectedBg = FlatThemeColors.asUIResource(
				FlatThemeColors.blend(surfaceBg, accent, dark ? 0.45f : 0.28f));

		Object[] defaults = new Object[] {
			// --- JXTable / JXTreeTable striping ---
			"UIColorHighlighter.stripingBackground", altRow,

			// --- JXTaskPane ---
			JXTaskPane.uiClassID, FlatTaskPaneUI.class.getName(),
			"TaskPane.font", FlatThemeColors.deriveFont(Font.BOLD, 0f),
			"TaskPane.background", surfaceBg,
			"TaskPane.titleForeground", panelFg,
			"TaskPane.titleOver", accent,
			"TaskPane.titleBackgroundGradientStart", taskHeaderBg,
			"TaskPane.titleBackgroundGradientEnd", taskHeaderEnd,
			"TaskPane.specialTitleBackground", accent,
			"TaskPane.specialTitleForeground", accentFg,
			"TaskPane.specialTitleOver", FlatThemeColors.asUIResource(
					FlatThemeColors.blend(accentFg, accent, 0.15f)),
			"TaskPane.borderColor", borderColor,
			"TaskPane.animate", Boolean.TRUE,

			// --- JXTaskPaneContainer ---
			"TaskPaneContainer.useGradient", Boolean.FALSE,
			"TaskPaneContainer.background", panelBg,
			"TaskPaneContainer.backgroundPainter", new PainterUIResource<>(new MattePainter(panelBg)),
			"TaskPaneContainer.border", new BorderUIResource(BorderFactory.createEmptyBorder(10, 10, 10, 10)),

			// --- JXStatusBar ---
			JXStatusBar.uiClassID, FlatStatusBarUI.class.getName(),

			// --- JXHeader ---
			JXHeader.uiClassID, FlatHeaderUI.class.getName(),
			"JXHeader.titleFont", FlatThemeColors.deriveFont(Font.BOLD, 3f),
			"JXHeader.titleForeground", panelFg,
			"JXHeader.descriptionFont", FlatThemeColors.deriveFont(Font.PLAIN, 0f),
			"JXHeader.descriptionForeground", mutedFg,
			"JXHeader.background", FlatThemeColors.headerBackground(),
			"JXHeader.startBackground", surfaceBg,

			// --- JXTitledPanel ---
			"JXTitledPanel.titleFont", FlatThemeColors.deriveFont(Font.BOLD, 0f),
			"JXTitledPanel.titleForeground", panelFg,
			"JXTitledPanel.titlePainter", new PainterUIResource<>(new MattePainter(taskHeaderBg)),
			"JXTitledPanel.captionInsets", new InsetsUIResource(6, 12, 6, 12),

			// --- JXDatePicker ---
			"JXDatePicker.border", new BorderUIResource(BorderFactory.createEmptyBorder()),
			"JXDatePicker.arrowIcon", FlatVectorIcons.calendarDropdownIcon(),

			// --- JXMonthView ---
			"JXMonthView.background", surfaceBg,
			"JXMonthView.foreground", panelFg,
			"JXMonthView.monthStringBackground", monthHeaderBg,
			"JXMonthView.monthStringForeground", panelFg,
			"JXMonthView.daysOfTheWeekForeground", mutedFg,
			"JXMonthView.weekOfTheYearForeground", mutedFg,
			"JXMonthView.selectedBackground", monthSelectedBg,
			"JXMonthView.selectedForeground", panelFg,
			"JXMonthView.todayBackground", accent,
			"JXMonthView.flaggedDayForeground", accent,
			"JXMonthView.unselectableDayForeground", FlatThemeColors.dangerForeground(),
			"JXMonthView.leadingDayForeground", mutedFg,
			"JXMonthView.trailingDayForeground", mutedFg,
			"JXMonthView.font", FlatThemeColors.baseFont(),
			"JXMonthView.monthDownFileName", FlatVectorIcons.monthChevronIcon(false),
			"JXMonthView.monthUpFileName", FlatVectorIcons.monthChevronIcon(true),
			"JXMonthView.boxPaddingX", 5,
			"JXMonthView.boxPaddingY", 4,

			// --- JXSearchField ---
			"SearchField.layoutStyle", LayoutStyle.MAC,
			"SearchField.icon", FlatVectorIcons.searchIcon(false),
			"SearchField.rolloverIcon", FlatVectorIcons.searchIcon(true),
			"SearchField.pressedIcon", FlatVectorIcons.searchIcon(true),
			"SearchField.popupIcon", FlatVectorIcons.searchPopupIcon(false),
			"SearchField.popupRolloverIcon", FlatVectorIcons.searchPopupIcon(true),
			"SearchField.popupPressedIcon", FlatVectorIcons.searchPopupIcon(true),
			"SearchField.clearIcon", FlatVectorIcons.clearIcon(false, false),
			"SearchField.clearRolloverIcon", FlatVectorIcons.clearIcon(true, false),
			"SearchField.clearPressedIcon", FlatVectorIcons.clearIcon(true, true),
			"SearchField.buttonMargin", new InsetsUIResource(0, 2, 0, 2),
			"SearchField.promptFontStyle", Font.PLAIN,

			// --- JXBusyLabel ---
			"JXBusyLabel.delay", 85,
			"JXBusyLabel.baseColor", FlatThemeColors.asUIResource(
					FlatThemeColors.blend(panelBg, panelFg, dark ? 0.25f : 0.20f)),
			"JXBusyLabel.highlightColor", accent,
			"JXBusyLabel.pointShape", new ShapeUIResource(new RoundRectangle2D.Float(0, 0, 7f, 3f, 3f, 3f)),
			"JXBusyLabel.trajectoryShape", new ShapeUIResource(new Ellipse2D.Float(3.5f, 3.5f, 17f, 17f)),

			// --- JXMultiSplitPane divider hint ---
			"JXMultiSplitPane.dividerColor", FlatThemeColors.separatorColor(),
			"JXMultiSplitPane.dividerSize", 6,

			// --- JXHyperlink ---
			"Hyperlink.linkColor", accent,
			"Hyperlink.visitedColor", FlatThemeColors.asUIResource(
					FlatThemeColors.blend(accent, panelFg, 0.35f)),
			"Hyperlink.activeColor", selectionBg
		};

		// Populate LookAndFeelDefaults directly so live switches between Light/Dark/IntelliJ/Darcula
		// always replace previous theme values.
		for (int i = 0; i < defaults.length; i += 2) {
			UIManager.getLookAndFeelDefaults().put(defaults[i], defaults[i + 1]);
		}
	}
}
