package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.border.Border;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import org.jdesktop.swingx.JXTaskPane;
import org.jdesktop.swingx.plaf.basic.BasicTaskPaneUI;

/**
 * Modern FlatLaf UI delegate for {@link JXTaskPane}.
 * Features rounded card geometry, HiDPI vector chevrons, crisp focus rings,
 * and automatic light/dark palette integration derived from {@link FlatThemeColors}.
 */
public class FlatTaskPaneUI extends BasicTaskPaneUI {

	private static final int ARC = 10;

	public static ComponentUI createUI(JComponent c) {
		return new FlatTaskPaneUI();
	}

	@Override
	protected void installDefaults() {
		super.installDefaults();
		roundHeight = ARC;
	}

	@Override
	protected Border createPaneBorder() {
		return new FlatPaneBorder();
	}

	@Override
	protected Border createContentPaneBorder() {
		Color border = FlatThemeColors.borderColor();
		return new ContentPaneBorder(border);
	}

	@Override
	public void update(Graphics g, JComponent c) {
		if (c.isOpaque() && c.getParent() != null) {
			g.setColor(c.getParent().getBackground());
			g.fillRect(0, 0, c.getWidth(), c.getHeight());
		}
		paint(g, c);
	}

	protected class FlatPaneBorder extends PaneBorder {

		@Override
		public Insets getBorderInsets(java.awt.Component c) {
			return new Insets(getTitleHeight(c), 0, 0, 0);
		}

		@Override
		protected void paintTitleBackground(JXTaskPane group, Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			try {
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int w = group.getWidth();
				int h = getTitleHeight(group);

				Color fill;
				if (group.isSpecial()) {
					fill = mouseOver
							? FlatThemeColors.blend(specialTitleBackground, Color.WHITE, 0.08f)
							: specialTitleBackground;
				} else {
					fill = mouseOver
							? FlatThemeColors.hoverBackground()
							: titleBackgroundGradientStart;
				}

				g2.setColor(fill);
				if (group.isCollapsed()) {
					g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, ARC, ARC));
				} else {
					g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h + ARC, ARC, ARC));
					g2.setClip(0, 0, w, h);
				}

				Color stroke = group.hasFocus() ? FlatThemeColors.focusColor() : borderColor;
				g2.setColor(stroke);
				g2.setStroke(new BasicStroke(group.hasFocus() ? 1.5f : 1.0f));
				if (group.isCollapsed()) {
					g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.5f, h - 1.5f, ARC, ARC));
				} else {
					g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.5f, h + ARC, ARC, ARC));
					g2.setColor(borderColor);
					g2.setStroke(new BasicStroke(1.0f));
					g2.drawLine(1, h - 1, w - 2, h - 1);
				}
			} finally {
				g2.dispose();
			}
		}

		@Override
		protected void paintExpandedControls(JXTaskPane group, Graphics g, int x, int y, int width, int height) {
			Graphics2D g2 = (Graphics2D) g.create();
			try {
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				g2.setColor(getPaintColor(group));
				g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

				float cx = x + width / 2.0f;
				float cy = y + height / 2.0f;
				Path2D chevron = new Path2D.Float();
				if (group.isCollapsed()) {
					// Down chevron (expand)
					chevron.moveTo(cx - 4.0f, cy - 2.0f);
					chevron.lineTo(cx, cy + 2.5f);
					chevron.lineTo(cx + 4.0f, cy - 2.0f);
				} else {
					// Up chevron (collapse)
					chevron.moveTo(cx - 4.0f, cy + 2.0f);
					chevron.lineTo(cx, cy - 2.5f);
					chevron.lineTo(cx + 4.0f, cy + 2.0f);
				}
				g2.draw(chevron);
			} finally {
				g2.dispose();
			}
		}

		@Override
		protected void paintTitle(JXTaskPane group, Graphics g, Color textColor, int x, int y, int width, int height) {
			configureLabel(group);
			label.setForeground(new Color(textColor.getRGB()));
			if (group.getFont() != null && !(group.getFont() instanceof FontUIResource)) {
				label.setFont(group.getFont());
			}
			g.translate(x, y);
			label.setBounds(0, 0, width, height);
			label.paint(g);
			g.translate(-x, -y);
		}

		@Override
		protected void paintFocus(Graphics g, Color paintColor, int x, int y, int width, int height) {
			// Focus border is cleanly drawn around the title card in paintTitleBackground
		}

		@Override
		protected boolean isMouseOverBorder() {
			return true;
		}
	}
}
