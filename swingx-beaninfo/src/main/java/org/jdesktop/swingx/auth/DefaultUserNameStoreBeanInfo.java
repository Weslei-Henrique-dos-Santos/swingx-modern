package org.jdesktop.swingx.auth;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link DefaultUserNameStore}.
 */
public class DefaultUserNameStoreBeanInfo extends BeanInfoSupport {

	public DefaultUserNameStoreBeanInfo() {
		super(DefaultUserNameStore.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("DefaultUserNameStore");
		bd.setShortDescription("Preferences-backed non-visual store for persisting remembered user names.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		setPreferred(true, "preferences", "userNames");
	}
}
