package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXMultiThumbSlider}.
 */
public class JXMultiThumbSliderBeanInfo extends BeanInfoSupport {

	public JXMultiThumbSliderBeanInfo() {
		super(JXMultiThumbSlider.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXMultiThumbSlider");
		bd.setShortDescription("A slider component supporting multiple draggable thumbs.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "minimumValue", "maximumValue", "model");
	}
}
