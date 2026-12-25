package org.jdesktop.swingx.auth;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JDBCLoginService}.
 */
public class JDBCLoginServiceBeanInfo extends BeanInfoSupport {

	public JDBCLoginServiceBeanInfo() {
		super(JDBCLoginService.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JDBCLoginService");
		bd.setShortDescription("Non-visual authentication service connecting via JDBC or JNDI DataSource.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		setPreferred(true, "url", "properties", "synchronous");
	}
}
