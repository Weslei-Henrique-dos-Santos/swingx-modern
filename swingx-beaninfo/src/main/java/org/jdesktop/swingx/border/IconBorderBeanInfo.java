package org.jdesktop.swingx.border;

import java.beans.BeanDescriptor;
import javax.swing.SwingConstants;
import org.jdesktop.beans.BeanInfoSupport;
import org.jdesktop.beans.EnumerationValue;

/**
 * BeanInfo class for IconBorder.
 *
 * @author Jan Stola
 */
public class IconBorderBeanInfo extends BeanInfoSupport {

	public IconBorderBeanInfo() {
		super(IconBorder.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("IconBorder");
		bd.setShortDescription("Non-visual border rendering an icon at a configurable horizontal position.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class", "borderOpaque");
		setEnumerationValues(
				new EnumerationValue[] {
					new EnumerationValue("Leading", SwingConstants.LEADING, "SwingConstants.LEADING"),
					new EnumerationValue("Trailing", SwingConstants.TRAILING, "SwingConstants.TRAILING"),
					new EnumerationValue("East", SwingConstants.EAST, "SwingConstants.EAST"),
					new EnumerationValue("West", SwingConstants.WEST, "SwingConstants.WEST")
				},
				"iconPosition");
	}
}
