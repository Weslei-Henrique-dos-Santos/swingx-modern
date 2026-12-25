package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.Color;
import java.awt.Font;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * Resolves colors and typography dynamically from the active FlatLaf Look and Feel
 * {@link UIManager} defaults so SwingX components adapt seamlessly across
 * {@code FlatLightLaf}, {@code FlatDarkLaf}, {@code FlatIntelliJLaf}, {@code FlatDarculaLaf},
 * and custom FlatLaf themes without hardcoded palette constants.
 */
public final class FlatThemeColors {

	private FlatThemeColors() {}

	/**
	 * Returns {@code true} if the currently active Look and Feel is a dark FlatLaf theme
	 * (or has a dark panel background luminance).
	 */
	public static boolean isDarkTheme() {
		LookAndFeel laf = UIManager.getLookAndFeel();
		if (laf != null) {
			try {
				Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLaf", false, laf.getClass().getClassLoader());
				if (flatLafClass.isInstance(laf)) {
					Object result = flatLafClass.getMethod("isLafDark").invoke(null);
					if (result instanceof Boolean b) {
						return b;
					}
				}
			} catch (Throwable ignored) {
				// Fall back to luminance heuristic when FlatLaf API is unavailable
			}
		}
		Color bg = color("Panel.background", Color.WHITE);
		return relativeLuminance(bg) < 0.45;
	}

	/**
	 * Reads the first non-null color from {@link UIManager} matching the provided keys,
	 * returning {@code fallback} if none exist.
	 */
	public static ColorUIResource color(Color fallback, String... keys) {
		for (String key : keys) {
			Color c = UIManager.getColor(key);
			if (c != null) {
				return (c instanceof ColorUIResource) ? (ColorUIResource) c : new ColorUIResource(c);
			}
		}
		return (fallback instanceof ColorUIResource) ? (ColorUIResource) fallback : new ColorUIResource(fallback);
	}

	public static ColorUIResource color(String key, Color fallback) {
		return color(fallback, key);
	}

	public static ColorUIResource panelBackground() {
		return color(Color.WHITE, "Panel.background", "control");
	}

	public static ColorUIResource panelForeground() {
		return color(Color.BLACK, "Panel.foreground", "Label.foreground", "controlText");
	}

	public static ColorUIResource mutedForeground() {
		return color(
				blend(panelForeground(), panelBackground(), 0.45f),
				"Label.disabledForeground",
				"TextField.placeholderForeground",
				"Component.disabledBorderColor");
	}

	public static ColorUIResource surfaceBackground() {
		Color bg = panelBackground();
		Color textBg = UIManager.getColor("TextField.background");
		if (textBg != null) {
			return asUIResource(blend(bg, textBg, isDarkTheme() ? 0.35f : 0.65f));
		}
		return asUIResource(adjustLuminance(bg, isDarkTheme() ? 0.06f : 0.03f));
	}

	public static ColorUIResource headerBackground() {
		Color bg = panelBackground();
		return asUIResource(blend(bg, accentColor(), isDarkTheme() ? 0.14f : 0.08f));
	}

	public static ColorUIResource borderColor() {
		return color(
				blend(panelBackground(), panelForeground(), 0.22f),
				"Component.borderColor",
				"Separator.foreground",
				"Table.gridColor");
	}

	public static ColorUIResource separatorColor() {
		return color(
				blend(panelBackground(), panelForeground(), 0.16f),
				"Separator.foreground",
				"Component.borderColor");
	}

	public static ColorUIResource accentColor() {
		return color(
				color("List.selectionBackground", new Color(56, 117, 215)),
				"Component.accentColor",
				"Component.focusColor",
				"Table.selectionBackground",
				"Button.default.background");
	}

	public static ColorUIResource focusColor() {
		return color(accentColor(), "Component.focusColor", "Component.focusedBorderColor", "Component.accentColor");
	}

	public static ColorUIResource selectionBackground() {
		return color(accentColor(), "Table.selectionBackground", "List.selectionBackground", "Component.accentColor");
	}

	public static ColorUIResource selectionForeground() {
		Color fg = UIManager.getColor("Table.selectionForeground");
		if (fg != null) {
			return asUIResource(fg);
		}
		return contrastForeground(selectionBackground());
	}

	public static ColorUIResource alternateRowBackground() {
		Color alt = UIManager.getColor("Table.alternateRowColor");
		if (alt != null) {
			return asUIResource(alt);
		}
		Color tableBg = color(panelBackground(), "Table.background", "TextField.background");
		return asUIResource(blend(tableBg, panelForeground(), isDarkTheme() ? 0.055f : 0.035f));
	}

	public static ColorUIResource hoverBackground() {
		return color(
				blend(panelBackground(), accentColor(), isDarkTheme() ? 0.22f : 0.12f),
				"Button.hoverBackground",
				"List.hoverBackground");
	}

	public static ColorUIResource dangerForeground() {
		return color(
				isDarkTheme() ? new Color(242, 139, 130) : new Color(198, 40, 40),
				"Component.error.focusedBorderColor",
				"Actions.Red");
	}

	public static FontUIResource baseFont() {
		Font f = UIManager.getFont("defaultFont");
		if (f == null) {
			f = UIManager.getFont("Label.font");
		}
		if (f == null) {
			f = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
		}
		return (f instanceof FontUIResource) ? (FontUIResource) f : new FontUIResource(f);
	}

	public static FontUIResource deriveFont(int style, float sizeDelta) {
		Font base = baseFont();
		return new FontUIResource(base.deriveFont(style, Math.max(10f, base.getSize2D() + sizeDelta)));
	}

	public static ColorUIResource contrastForeground(Color background) {
		return relativeLuminance(background) < 0.5
				? new ColorUIResource(248, 250, 252)
				: new ColorUIResource(24, 28, 36);
	}

	public static Color blend(Color a, Color b, float ratioB) {
		float r = Math.max(0f, Math.min(1f, ratioB));
		float inv = 1f - r;
		return new Color(
				Math.round(a.getRed() * inv + b.getRed() * r),
				Math.round(a.getGreen() * inv + b.getGreen() * r),
				Math.round(a.getBlue() * inv + b.getBlue() * r),
				Math.round(a.getAlpha() * inv + b.getAlpha() * r));
	}

	public static Color adjustLuminance(Color c, float delta) {
		if (delta >= 0) {
			return blend(c, Color.WHITE, delta);
		}
		return blend(c, Color.BLACK, -delta);
	}

	public static double relativeLuminance(Color c) {
		return (0.2126 * c.getRed() + 0.7152 * c.getGreen() + 0.0722 * c.getBlue()) / 255.0;
	}

	public static ColorUIResource asUIResource(Color c) {
		return (c instanceof ColorUIResource) ? (ColorUIResource) c : new ColorUIResource(c);
	}
}
