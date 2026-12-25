package org.jdesktop.swingx.border;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link MatteBorderExt}.
 */
public class MatteBorderExtBeanInfo extends BeanInfoSupport {

	public MatteBorderExtBeanInfo() {
		super(MatteBorderExt.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("MatteBorderExt");
		bd.setShortDescription("Extended matte border supporting specialized corner and side tile icons.");
		bd.setValue("isContainer", Boolean.FALSE);
		setHidden(true, "class", "borderOpaque");
		setPreferred(true, "matteColor", "tileIcon", "tileIcons");
	}
}
