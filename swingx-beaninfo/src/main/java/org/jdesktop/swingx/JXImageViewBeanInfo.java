/*
 * JXImageViewBeanInfo.java
 *
 * Created on May 3, 2007, 5:20:50 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package org.jdesktop.swingx;

import java.beans.BeanDescriptor;
import org.jdesktop.beans.BeanInfoSupport;

/**
 * BeanInfo class for {@link JXImageView}.
 *
 * @author joshy
 */
public class JXImageViewBeanInfo extends BeanInfoSupport {

	public JXImageViewBeanInfo() {
		super(JXImageView.class);
	}

	@Override
	protected void initialize() {
		BeanDescriptor bd = getBeanDescriptor();
		bd.setDisplayName("JXImageView");
		bd.setShortDescription("An interactive image viewer supporting pan, zoom, drag-and-drop, and URL loading.");
		bd.setValue("isContainer", Boolean.FALSE);
		setPreferred(true, "dragEnabled", "imageString", "imageURL", "image", "scale");
	}
}
