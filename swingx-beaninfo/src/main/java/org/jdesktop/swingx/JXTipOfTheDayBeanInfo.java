package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXTipOfTheDay}.
 */
public class JXTipOfTheDayBeanInfo extends BeanInfoSupport {

	public JXTipOfTheDayBeanInfo() {
		super(JXTipOfTheDay.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXTipOfTheDay");
		bd.setShortDescription("Displays helpful tips to the user with navigation between entries.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "currentTip", "model");
	}
}
