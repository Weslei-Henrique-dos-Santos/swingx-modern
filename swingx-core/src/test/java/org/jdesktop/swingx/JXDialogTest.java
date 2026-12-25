package org.jdesktop.swingx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link JXDialog} constructor contracts, top-level dialog classification,
 * exclusion from draggable Palette manifests, GUI Builder {@link JPanel} content
 * integration, action wiring ({@code execute}/{@code close}), toolbar/status bar,
 * and localization.
 */
class JXDialogTest {

	@Test
	void shouldPreserveAllFourOriginalParameterizedConstructorsAndNotExposeArtificialNoArgConstructor()
			throws Exception {
		assertTrue(JDialog.class.isAssignableFrom(JXDialog.class), "JXDialog must remain a JDialog subclass");
		assertFalse(
				JComponent.class.isAssignableFrom(JXDialog.class),
				"JXDialog is a top-level Window, not a draggable JComponent");

		assertThrows(
				NoSuchMethodException.class,
				() -> JXDialog.class.getDeclaredConstructor(),
				"JXDialog must not define an artificial no-arg constructor that breaks content initialization");

		Constructor<?>[] expected = {
			JXDialog.class.getConstructor(JComponent.class),
			JXDialog.class.getConstructor(Frame.class, JComponent.class),
			JXDialog.class.getConstructor(Dialog.class, JComponent.class),
			JXDialog.class.getConstructor(Window.class, JComponent.class)
		};
		for (Constructor<?> ctor : expected) {
			assertTrue(Modifier.isPublic(ctor.getModifiers()), "Expected public constructor: " + ctor);
		}
		assertEquals(4, JXDialog.class.getConstructors().length, "Expected exactly the 4 original public constructors");

		assertEquals("execute", JXDialog.EXECUTE_ACTION_COMMAND);
		assertEquals("close", JXDialog.CLOSE_ACTION_COMMAND);
		assertEquals("XDialog.", JXDialog.UIPREFIX);
	}

	@Test
	void shouldExcludeJXDialogJXFrameAndMatteBorderExtFromGeneratedCoreJavaBeanManifest() throws Exception {
		Path generatedManifest = Path.of("target", "generated-sources", "annotations", "META-INF", "MANIFEST.MF");
		if (!Files.exists(generatedManifest)) {
			generatedManifest = Path.of("swingx-core", "target", "generated-sources", "annotations", "META-INF", "MANIFEST.MF");
		}
		assertTrue(Files.exists(generatedManifest), "Expected generated swingx-core MANIFEST.MF at " + generatedManifest);

		Manifest manifest;
		try (InputStream in = Files.newInputStream(generatedManifest)) {
			manifest = new Manifest(in);
		}
		Map<String, Attributes> entries = manifest.getEntries();

		assertNull(
				entries.get("org/jdesktop/swingx/JXDialog.class"),
				"JXDialog must not be listed as Java-Bean: True in swingx-core MANIFEST.MF");
		assertNull(
				entries.get("org/jdesktop/swingx/JXFrame.class"),
				"JXFrame must not be listed as Java-Bean: True in swingx-core MANIFEST.MF");
		assertNull(
				entries.get("org/jdesktop/swingx/border/MatteBorderExt.class"),
				"MatteBorderExt must not be listed as Java-Bean: True in swingx-core MANIFEST.MF");
		assertNotNull(
				entries.get("org/jdesktop/swingx/JXTable.class"),
				"Standard draggable SwingX components must remain registered in swingx-core MANIFEST.MF");
	}

	@Test
	void shouldInitializeAllConstructorsWithGuiBuilderPanelContentActionsToolbarStatusBarAndLocaleWhenDisplayAvailable()
			throws Exception {
		if (GraphicsEnvironment.isHeadless()) {
			// Verify JXRootPane (used by JXDialog for toolbar, statusBar, default/cancel buttons) works in headless mode
			SwingUtilities.invokeAndWait(() -> {
				JXRootPane rootPane = new JXRootPane();
				JToolBar toolBar = new JToolBar();
				JXStatusBar statusBar = new JXStatusBar();
				rootPane.setToolBar(toolBar);
				rootPane.setStatusBar(statusBar);
				assertSame(toolBar, rootPane.getToolBar());
				assertSame(statusBar, rootPane.getStatusBar());
			});
			return;
		}

		SwingUtilities.invokeAndWait(() -> {
			// Null content must fail fast
			assertThrows(NullPointerException.class, () -> new JXDialog((JComponent) null));

			// Simulate a NetBeans GUI Builder JPanel Form with custom execute & close actions
			JPanel formPanel = new JPanel();
			formPanel.setName("Cadastro de Cliente");
			AtomicBoolean executed = new AtomicBoolean(false);
			AtomicBoolean closed = new AtomicBoolean(false);
			Action executeAction = new AbstractAction("Salvar") {
				@Override
				public void actionPerformed(ActionEvent e) {
					executed.set(true);
				}
			};
			Action closeAction = new AbstractAction("Cancelar") {
				@Override
				public void actionPerformed(ActionEvent e) {
					closed.set(true);
				}
			};
			formPanel.getActionMap().put(JXDialog.EXECUTE_ACTION_COMMAND, executeAction);
			formPanel.getActionMap().put(JXDialog.CLOSE_ACTION_COMMAND, closeAction);

			// Test JXDialog(Window, JComponent) specifically (ensuring setContent is invoked)
			JXDialog dialog = new JXDialog((Window) null, formPanel);
			try {
				assertEquals("Cadastro de Cliente", dialog.getTitle());
				assertSame(formPanel, dialog.content);
				assertSame(executeAction, dialog.getRootPane().getActionMap().get(JXDialog.EXECUTE_ACTION_COMMAND));
				assertSame(closeAction, dialog.getRootPane().getActionMap().get(JXDialog.CLOSE_ACTION_COMMAND));
				assertNotNull(dialog.getRootPane().getDefaultButton());
				assertNotNull(dialog.getRootPane().getCancelButton());

				JToolBar toolBar = new JToolBar();
				JXStatusBar statusBar = new JXStatusBar();
				dialog.setToolBar(toolBar);
				dialog.setStatusBar(statusBar);
				assertSame(toolBar, dialog.getToolBar());
				assertSame(statusBar, dialog.getStatusBar());

				dialog.setLocale(Locale.GERMAN);
				assertEquals(Locale.GERMAN, formPanel.getLocale());

				dialog.getRootPane().getDefaultButton().doClick();
				dialog.getRootPane().getCancelButton().doClick();
				assertTrue(executed.get(), "Execute action should fire from default button");
				assertTrue(closed.get(), "Close action should fire from cancel button");
			} finally {
				dialog.doClose();
			}

			// Verify remaining 3 constructors cleanly initialize default actions and close callback
			for (JXDialog d : new JXDialog[] {
				new JXDialog(new JPanel()),
				new JXDialog((Frame) null, new JPanel()),
				new JXDialog((Dialog) null, new JPanel())
			}) {
				try {
					assertNotNull(d.content);
					assertNotNull(d.getRootPane().getActionMap().get(JXDialog.EXECUTE_ACTION_COMMAND));
					assertNotNull(d.getRootPane().getActionMap().get(JXDialog.CLOSE_ACTION_COMMAND));
					assertNotNull(d.getRootPane().getDefaultButton());
				} finally {
					d.doClose();
				}
			}
		});
	}
}
