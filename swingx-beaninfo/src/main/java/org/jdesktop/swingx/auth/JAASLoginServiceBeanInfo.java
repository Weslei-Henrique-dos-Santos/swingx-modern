package org.jdesktop.swingx.auth;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JAASLoginService}.
 */
public class JAASLoginServiceBeanInfo extends BeanInfoSupport {

	public JAASLoginServiceBeanInfo() {
		super(JAASLoginService.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JAASLoginService");
		bd.setShortDescription("Non-visual authentication service backed by Java Authentication and Authorization Service (JAAS).");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		setPreferred(true, "server", "synchronous");
	}
}
