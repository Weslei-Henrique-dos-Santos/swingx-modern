package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for JXFindPanel.
 *
 * @author Jan Stola
 */
public class JXFindPanelBeanInfo extends BeanInfoSupport {

	public JXFindPanelBeanInfo() {
		super(JXFindPanel.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXFindPanel");
		bd.setShortDescription("Interactive find panel with match options for searching SwingX components.");
		bd.setValue("isContainer", Boolean.FALSE);
	}
}
