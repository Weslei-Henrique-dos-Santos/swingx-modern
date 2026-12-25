package org.jdesktop.swingx;

import javax.swing.JPanel;
import org.jdesktop.beans.AbstractBeanInfoTest;
import org.junit.jupiter.api.Disabled;

/**
 * AbstractBeanInfoTest for {@link JXDialog}, using its real parameterized
 * {@link JXDialog#JXDialog(javax.swing.JComponent)} constructor rather than an
 * artificial no-arg constructor.
 */
@Disabled("Top-level JDialog requires a graphical display and inherits AWT Window bound properties")
public class JXDialogBeanInfoTest extends AbstractBeanInfoTest<JXDialog> {
	@Override
	protected JXDialog createInstance() {
		return new JXDialog(new JPanel());
	}
}
