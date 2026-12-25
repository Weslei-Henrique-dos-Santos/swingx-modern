package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXComboBox}.
 */
public class JXComboBoxBeanInfo extends BeanInfoSupport {

	public JXComboBoxBeanInfo() {
		super(JXComboBox.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXComboBox");
		bd.setShortDescription("An enhanced JComboBox with Highlighter support and AutoComplete integration.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "editable", "model", "selectedIndex", "selectedItem", "useHighlightersForCurrentValue");
	}
}
