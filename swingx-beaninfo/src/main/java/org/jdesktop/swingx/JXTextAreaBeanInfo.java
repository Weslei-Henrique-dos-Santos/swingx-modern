package org.jdesktop.swingx;

import java.beans.BeanDescriptor;

public class JXTextAreaBeanInfo extends JXPromptBeanInfo {
	public JXTextAreaBeanInfo() {
		super(JXTextArea.class);
	}

	@Override
	protected void initialize() {
		super.initialize();
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXTextArea");
		bd.setShortDescription("A multi-line text area with built-in prompt text support.");
		bd.setValue("isContainer", Boolean.FALSE);
	}
}
