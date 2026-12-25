package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXLoginPane}.
 */
public class JXLoginPaneBeanInfo extends BeanInfoSupport {

	public JXLoginPaneBeanInfo() {
		super(JXLoginPane.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXLoginPane");
		bd.setShortDescription("A standard authentication panel supporting user name, password, servers, and login services.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "bannerText", "message", "userName", "saveMode");
	}
}
