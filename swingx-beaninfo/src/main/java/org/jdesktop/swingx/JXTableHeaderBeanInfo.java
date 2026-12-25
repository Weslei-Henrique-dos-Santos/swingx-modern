package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXTableHeader}.
 */
public class JXTableHeaderBeanInfo extends BeanInfoSupport {

	public JXTableHeaderBeanInfo() {
		super(JXTableHeader.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXTableHeader");
		bd.setShortDescription("Enhanced table header supporting per-column tooltips and column packing.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "reorderingAllowed", "resizingAllowed");
	}
}
