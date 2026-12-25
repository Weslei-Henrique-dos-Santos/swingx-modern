package org.jdesktop.swingx.plaf.flatlaf;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import org.jdesktop.swingx.JXHeader;
import org.jdesktop.swingx.painter.AbstractPainter;
import org.jdesktop.swingx.painter.Painter;
import org.jdesktop.swingx.plaf.PainterUIResource;
import org.jdesktop.swingx.plaf.basic.BasicHeaderUI;

/**
 * Modern FlatLaf UI delegate for {@link JXHeader}.
 * Provides an elevated theme-aware header surface, subtle bottom divider,
 * and balanced enterprise padding and typography.
 */
public class FlatHeaderUI extends BasicHeaderUI {

	public static ComponentUI createUI(JComponent c) {
		return new FlatHeaderUI();
	}

	@Override
	protected void installDefaults(JXHeader header) {
		super.installDefaults(header);
		if (header.getBorder() == null || header.getBorder() instanceof UIResource) {
			header.setBorder(new BorderUIResource(BorderFactory.createCompoundBorder(
					BorderFactory.createMatteBorder(0, 0, 1, 0, FlatThemeColors.separatorColor()),
					BorderFactory.createEmptyBorder(8, 12, 8, 12))));
		}
	}

	@Override
	protected Painter<?> createBackgroundPainter() {
		return new PainterUIResource<JXHeader>(new FlatHeaderBackgroundPainter());
	}

	private static final class FlatHeaderBackgroundPainter extends AbstractPainter<JXHeader> {
		@Override
		protected void doPaint(Graphics2D g, JXHeader object, int width, int height) {
			Color start = FlatThemeColors.surfaceBackground();
			Color end = FlatThemeColors.headerBackground();
			g.setPaint(new GradientPaint(0f, 0f, start, width, height, end));
			g.fillRect(0, 0, width, height);
		}
	}
}
