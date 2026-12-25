package org.jdesktop.swingx;

import java.beans.BeanDescriptor;

public class JXFormattedTextFieldBeanInfo extends JXPromptBeanInfo {
	public JXFormattedTextFieldBeanInfo() {
		super(JXFormattedTextField.class);
	}

	@Override
	protected void initialize() {
		super.initialize();
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXFormattedTextField");
		bd.setShortDescription("A formatted text input field with prompt text support.");
		bd.setValue("isContainer", Boolean.FALSE);
	}
}
