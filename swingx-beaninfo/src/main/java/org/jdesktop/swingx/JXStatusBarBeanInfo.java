package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXStatusBar}.
 */
public class JXStatusBarBeanInfo extends BeanInfoSupport {

	public JXStatusBarBeanInfo() {
		super(JXStatusBar.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXStatusBar");
		bd.setShortDescription("A flexible enterprise status bar container with constraints and optional resize handle.");
		bd.setValue("isContainer", Boolean.TRUE);
		setPreferred(true, "resizeHandleEnabled");
		setPreferred(false, "background", "border", "foreground");
	}
}
