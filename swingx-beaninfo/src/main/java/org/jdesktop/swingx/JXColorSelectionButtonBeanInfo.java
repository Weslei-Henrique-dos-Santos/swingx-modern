package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXColorSelectionButton}.
 */
public class JXColorSelectionButtonBeanInfo extends BeanInfoSupport {

	public JXColorSelectionButtonBeanInfo() {
		super(JXColorSelectionButton.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXColorSelectionButton");
		bd.setShortDescription("A swatch button that opens a color chooser dialog and updates its background color.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "background", "chooser");
	}
}
