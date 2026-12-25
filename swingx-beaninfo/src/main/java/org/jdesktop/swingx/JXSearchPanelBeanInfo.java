package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for JXSearchPanel.
 *
 * @author Jan Stola
 */
public class JXSearchPanelBeanInfo extends BeanInfoSupport {

	public JXSearchPanelBeanInfo() {
		super(JXSearchPanel.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXSearchPanel");
		bd.setShortDescription("Pattern-based search panel with match rule selection for filtering SwingX views.");
		bd.setValue("isContainer", Boolean.FALSE);
	}
}
