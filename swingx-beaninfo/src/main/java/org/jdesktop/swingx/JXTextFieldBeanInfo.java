package org.jdesktop.swingx;

import java.beans.BeanDescriptor;

public class JXTextFieldBeanInfo extends JXPromptBeanInfo {
	public JXTextFieldBeanInfo() {
		this(JXTextField.class);
	}

	protected JXTextFieldBeanInfo(Class<? extends JXTextField> beanClass) {
		super(beanClass);
	}

	@Override
	protected void initialize() {
		super.initialize();
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXTextField");
		bd.setShortDescription("A single-line text field with prompt text and buddy component support.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "outerMargin");
	}
}
