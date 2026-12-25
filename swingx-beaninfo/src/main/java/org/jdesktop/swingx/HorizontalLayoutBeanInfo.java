package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for HorizontalLayout.
 *
 * @author Jan Stola
 */
public class HorizontalLayoutBeanInfo extends BeanInfoSupport {

	public HorizontalLayoutBeanInfo() {
		super(HorizontalLayout.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("HorizontalLayout");
		bd.setShortDescription("Layout manager arranging child components in a single horizontal row with configurable gap.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		setPreferred(true, "gap");
	}
}
