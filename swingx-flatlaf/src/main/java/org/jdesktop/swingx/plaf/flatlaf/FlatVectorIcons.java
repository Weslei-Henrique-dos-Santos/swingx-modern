package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.plaf.UIResource;

/**
 * Vector-drawn HiDPI icons for SwingX components under FlatLaf.
 * Stroke colors are resolved dynamically from {@link FlatThemeColors} at paint time
 * so icons automatically adapt to light, dark, hover, pressed, and disabled states.
 */
public final class FlatVectorIcons {

	private FlatVectorIcons() {}

	public static Icon searchIcon(boolean hovered) {
		return new SearchIcon(hovered, false);
	}

	public static Icon searchPopupIcon(boolean hovered) {
		return new SearchIcon(hovered, true);
	}

	public static Icon clearIcon(boolean hovered, boolean pressed) {
		return new ClearIcon(hovered, pressed);
	}

	public static Icon calendarDropdownIcon() {
		return new CalendarIcon();
	}

	public static Icon monthChevronIcon(boolean forward) {
		return new ChevronIcon(forward);
	}

	private abstract static class BaseVectorIcon implements Icon, UIResource {
		private final int width;
		private final int height;

		protected BaseVectorIcon(int width, int height) {
			this.width = width;
			this.height = height;
		}

		@Override
		public int getIconWidth() {
			return width;
		}

		@Override
		public int getIconHeight() {
			return height;
		}

		@Override
		public final void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			try {
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				g2.translate(x, y);
				paintVector(c, g2);
			} finally {
				g2.dispose();
			}
		}

		protected abstract void paintVector(Component c, Graphics2D g2);
	}

	private static final class SearchIcon extends BaseVectorIcon {
		private final boolean hovered;
		private final boolean withDropdown;

		SearchIcon(boolean hovered, boolean withDropdown) {
			super(withDropdown ? 20 : 16, 16);
			this.hovered = hovered;
			this.withDropdown = withDropdown;
		}

		@Override
		protected void paintVector(Component c, Graphics2D g2) {
			Color stroke = (c != null && !c.isEnabled())
					? FlatThemeColors.mutedForeground()
					: hovered ? FlatThemeColors.accentColor() : FlatThemeColors.mutedForeground();
			g2.setColor(stroke);
			g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(new Ellipse2D.Float(2.5f, 2.5f, 8.0f, 8.0f));
			g2.draw(new Line2D.Float(9.5f, 9.5f, 13.5f, 13.5f));

			if (withDropdown) {
				Path2D arrow = new Path2D.Float();
				arrow.moveTo(14.0f, 6.5f);
				arrow.lineTo(16.5f, 9.5f);
				arrow.lineTo(19.0f, 6.5f);
				g2.draw(arrow);
			}
		}
	}

	private static final class ClearIcon extends BaseVectorIcon {
		private final boolean hovered;
		private final boolean pressed;

		ClearIcon(boolean hovered, boolean pressed) {
			super(16, 16);
			this.hovered = hovered;
			this.pressed = pressed;
		}

		@Override
		protected void paintVector(Component c, Graphics2D g2) {
			if (hovered || pressed) {
				Color badge = pressed ? FlatThemeColors.accentColor() : FlatThemeColors.hoverBackground();
				g2.setColor(badge);
				g2.fill(new Ellipse2D.Float(1.5f, 1.5f, 13.0f, 13.0f));
			}
			Color fg = pressed
					? FlatThemeColors.contrastForeground(FlatThemeColors.accentColor())
					: hovered ? FlatThemeColors.panelForeground() : FlatThemeColors.mutedForeground();
			g2.setColor(fg);
			g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(new Line2D.Float(5.0f, 5.0f, 11.0f, 11.0f));
			g2.draw(new Line2D.Float(11.0f, 5.0f, 5.0f, 11.0f));
		}
	}

	private static final class CalendarIcon extends BaseVectorIcon {
		CalendarIcon() {
			super(16, 16);
		}

		@Override
		protected void paintVector(Component c, Graphics2D g2) {
			Color fg = (c != null && !c.isEnabled())
					? FlatThemeColors.mutedForeground()
					: FlatThemeColors.panelForeground();
			g2.setColor(fg);
			g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(new RoundRectangle2D.Float(2.0f, 3.2f, 12.0f, 10.8f, 2.5f, 2.5f));
			g2.draw(new Line2D.Float(2.0f, 6.5f, 14.0f, 6.5f));
			g2.draw(new Line2D.Float(5.2f, 1.8f, 5.2f, 4.2f));
			g2.draw(new Line2D.Float(10.8f, 1.8f, 10.8f, 4.2f));

			g2.setColor(FlatThemeColors.accentColor());
			g2.fill(new RoundRectangle2D.Float(4.5f, 8.5f, 2.4f, 2.4f, 0.8f, 0.8f));
		}
	}

	private static final class ChevronIcon extends BaseVectorIcon {
		private final boolean forward;

		ChevronIcon(boolean forward) {
			super(14, 14);
			this.forward = forward;
		}

		@Override
		protected void paintVector(Component c, Graphics2D g2) {
			Color fg = (c != null && !c.isEnabled())
					? FlatThemeColors.mutedForeground()
					: FlatThemeColors.panelForeground();
			g2.setColor(fg);
			g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			Path2D path = new Path2D.Float();
			if (forward) {
				path.moveTo(5.0f, 3.0f);
				path.lineTo(9.5f, 7.0f);
				path.lineTo(5.0f, 11.0f);
			} else {
				path.moveTo(9.0f, 3.0f);
				path.lineTo(4.5f, 7.0f);
				path.lineTo(9.0f, 11.0f);
			}
			g2.draw(path);
		}
	}
}
