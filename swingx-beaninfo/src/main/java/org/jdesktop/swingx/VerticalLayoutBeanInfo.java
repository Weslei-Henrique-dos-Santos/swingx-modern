package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for VerticalLayout.
 *
 * @author Jan Stola
 */
public class VerticalLayoutBeanInfo extends BeanInfoSupport {

	public VerticalLayoutBeanInfo() {
		super(VerticalLayout.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("VerticalLayout");
		bd.setShortDescription("Layout manager stacking child components vertically with configurable gap.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		setPreferred(true, "gap");
	}
}
