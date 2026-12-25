package org.jdesktop.swingx.border;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for DropShadowBorder.
 *
 * @author Jan Stola
 */
public class DropShadowBorderBeanInfo extends BeanInfoSupport {

	public DropShadowBorderBeanInfo() {
		super(DropShadowBorder.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("DropShadowBorder");
		bd.setShortDescription("A non-visual border painting a configurable drop shadow around Swing components.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class");
		String iconName = "/org/jdesktop/swingx/resources/DropShadowBorder";
		setSmallColorIconName(iconName + "16.png");
		setSmallMonoIconName(iconName + "16-mono.png");
		setColorIconName(iconName + "32.png");
		setMonoIconName(iconName + "32-mono.png");
	}
}
