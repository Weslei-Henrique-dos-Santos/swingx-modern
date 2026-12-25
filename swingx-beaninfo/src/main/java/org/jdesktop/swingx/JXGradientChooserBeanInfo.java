package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXGradientChooser}.
 */
public class JXGradientChooserBeanInfo extends BeanInfoSupport {

	public JXGradientChooserBeanInfo() {
		super(JXGradientChooser.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXGradientChooser");
		bd.setShortDescription("Interactive multi-stop gradient color chooser component.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "gradient");
	}
}
