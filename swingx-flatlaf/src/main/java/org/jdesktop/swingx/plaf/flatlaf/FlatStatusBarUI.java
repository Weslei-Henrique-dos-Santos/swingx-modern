package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ComponentUI;
import org.jdesktop.swingx.JXStatusBar;
import org.jdesktop.swingx.plaf.basic.BasicStatusBarUI;

/**
 * Modern FlatLaf UI delegate for {@link JXStatusBar}.
 * Renders a crisp top hairline separator, clean surface fill, and HiDPI-aware resize grip.
 */
public class FlatStatusBarUI extends BasicStatusBarUI {

	public static ComponentUI createUI(JComponent c) {
		return new FlatStatusBarUI();
	}

	@Override
	protected void installDefaults(JXStatusBar sb) {
		super.installDefaults(sb);
		if (sb.getBorder() == null || sb.getBorder() instanceof javax.swing.plaf.UIResource) {
			sb.setBorder(new BorderUIResource(BorderFactory.createEmptyBorder(4, 10, 4, 10)));
		}
		if (sb.getBackground() == null || sb.getBackground() instanceof javax.swing.plaf.UIResource) {
			sb.setBackground(FlatThemeColors.surfaceBackground());
		}
	}

	@Override
	protected void paintBackground(Graphics2D g, JXStatusBar bar) {
		int w = bar.getWidth();
		int h = bar.getHeight();
		g.setColor(bar.getBackground() != null ? bar.getBackground() : FlatThemeColors.surfaceBackground());
		g.fillRect(0, 0, w, h);

		// Crisp top separator hairline
		g.setColor(FlatThemeColors.separatorColor());
		g.drawLine(0, 0, w - 1, 0);

		// Subtle vector resize grip when enabled
		if (bar.isResizeHandleEnabled()) {
			Graphics2D g2 = (Graphics2D) g.create();
			try {
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				Color grip = FlatThemeColors.mutedForeground();
				g2.setColor(new Color(grip.getRed(), grip.getGreen(), grip.getBlue(), 140));
				g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				int offset = 4;
				for (int i = 0; i < 3; i++) {
					int span = 3 + i * 4;
					g2.drawLine(w - offset - span, h - offset, w - offset, h - offset - span);
				}
			} finally {
				g2.dispose();
			}
		}
	}

	@Override
	protected void paintSeparator(Graphics2D g, JXStatusBar bar, int x, int y, int w, int h) {
		int midX = x + w / 2;
		g.setColor(FlatThemeColors.separatorColor());
		g.drawLine(midX, y + 3, midX, y + Math.max(4, h - 4));
	}

	@Override
	protected Insets getSeparatorInsets(Insets insets) {
		if (insets == null) {
			return new Insets(0, 6, 0, 6);
		}
		insets.set(0, 6, 0, 6);
		return insets;
	}

	@Override
	protected int getSeparatorWidth() {
		return 13;
	}
}
