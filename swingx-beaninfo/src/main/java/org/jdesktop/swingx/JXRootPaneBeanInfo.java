package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXRootPane}.
 */
public class JXRootPaneBeanInfo extends BeanInfoSupport {

	public JXRootPaneBeanInfo() {
		super(JXRootPane.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXRootPane");
		bd.setShortDescription("An enhanced JRootPane with integrated toolbar, status bar, and cancel button support.");
		bd.setValue("isContainer", Boolean.TRUE);
		bd.setValue("containerDelegate", "getContentPane");
		setPreferred(true, "statusBar", "toolBar", "cancelButton");
	}
}
