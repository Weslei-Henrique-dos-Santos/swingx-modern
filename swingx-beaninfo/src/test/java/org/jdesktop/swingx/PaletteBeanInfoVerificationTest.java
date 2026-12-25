package org.jdesktop.swingx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.beans.BeanDescriptor;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.SimpleBeanInfo;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import org.jdesktop.swingx.auth.DefaultUserNameStore;
import org.jdesktop.swingx.auth.JAASLoginService;
import org.jdesktop.swingx.auth.JDBCLoginService;
import org.jdesktop.swingx.border.DropShadowBorder;
import org.jdesktop.swingx.border.IconBorder;
import org.jdesktop.swingx.border.MatteBorderExt;
import org.jdesktop.swingx.painter.AlphaPainter;
import org.jdesktop.swingx.painter.BusyPainter;
import org.jdesktop.swingx.painter.CheckerboardPainter;
import org.jdesktop.swingx.painter.CompoundPainter;
import org.jdesktop.swingx.painter.GlossPainter;
import org.jdesktop.swingx.painter.ImagePainter;
import org.jdesktop.swingx.painter.MattePainter;
import org.jdesktop.swingx.painter.PinstripePainter;
import org.jdesktop.swingx.painter.RectanglePainter;
import org.jdesktop.swingx.painter.ShapePainter;
import org.jdesktop.swingx.painter.TextPainter;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive verification of NetBeans Palette &amp; GUI Builder (and Eclipse WindowBuilder)
 * compatibility across all 60 SwingX Modern BeanInfo-backed classes:
 * <ul>
 *   <li>39 draggable visual Swing components registered in Palette manifests.</li>
 *   <li>18 configurable non-visual JavaBeans registered in Palette manifests.</li>
 *   <li>3 top-level window / parameterized classes ({@link JXDialog}, {@link JXFrame},
 *       {@link MatteBorderExt}) intentionally excluded from draggable Palette entries while
 *       preserving their BeanInfo metadata, icons, and original constructors.</li>
 * </ul>
 */
class PaletteBeanInfoVerificationTest {

	/** 39 concrete JComponent subclasses safe for drag-and-drop in NetBeans GUI Builder. */
	private static final List<Class<?>> PALETTE_VISUAL_COMPONENTS = List.of(
			// Buttons & Actions (3)
			JXButton.class,
			JXColorSelectionButton.class,
			JXHyperlink.class,
			// Text & Labels (5)
			JXTextField.class,
			JXFormattedTextField.class,
			JXTextArea.class,
			JXEditorPane.class,
			JXLabel.class,
			// Search & Find (4)
			JXSearchField.class,
			JXFindBar.class,
			JXFindPanel.class,
			JXSearchPanel.class,
			// Tables, Lists & Trees (5)
			JXTable.class,
			JXTableHeader.class,
			JXTree.class,
			JXTreeTable.class,
			JXList.class,
			// Selection & Calendars (4)
			JXComboBox.class,
			JXRadioGroup.class,
			JXDatePicker.class,
			JXMonthView.class,
			// Panels, Containers & Navigation (9)
			JXPanel.class,
			JXTitledPanel.class,
			JXTaskPane.class,
			JXTaskPaneContainer.class,
			JXCollapsiblePane.class,
			JXMultiSplitPane.class,
			JXStatusBar.class,
			JXHeader.class,
			JXTitledSeparator.class,
			// Specialized Dialog Panes & RootPane (4)
			JXRootPane.class,
			JXLoginPane.class,
			JXErrorPane.class,
			JXTipOfTheDay.class,
			// Graphics, Media & Indicators (5)
			JXBusyLabel.class,
			JXGraph.class,
			JXImageView.class,
			JXGradientChooser.class,
			JXMultiThumbSlider.class);

	/** 18 concrete non-visual JavaBeans with genuine no-arg constructors for Palette "Other Components". */
	private static final List<Class<?>> PALETTE_NON_VISUAL_BEANS = List.of(
			// Layouts (2)
			HorizontalLayout.class,
			VerticalLayout.class,
			// Authentication (3)
			DefaultUserNameStore.class,
			JAASLoginService.class,
			JDBCLoginService.class,
			// Configurable Borders (2)
			DropShadowBorder.class,
			IconBorder.class,
			// Painters (11)
			AlphaPainter.class,
			BusyPainter.class,
			CheckerboardPainter.class,
			CompoundPainter.class,
			GlossPainter.class,
			ImagePainter.class,
			MattePainter.class,
			PinstripePainter.class,
			RectanglePainter.class,
			ShapePainter.class,
			TextPainter.class);

	/**
	 * 3 top-level windows / immutable parameterized classes excluded from draggable Palette manifests
	 * while retaining full BeanInfo metadata, icons, and original public constructors.
	 */
	private static final List<Class<?>> TOP_LEVEL_AND_PARAMETERIZED_CLASSES = List.of(
			JXDialog.class,
			JXFrame.class,
			MatteBorderExt.class);

	private static final int[] ALL_ICON_KINDS = {
		BeanInfo.ICON_COLOR_16x16,
		BeanInfo.ICON_COLOR_32x32,
		BeanInfo.ICON_MONO_16x16,
		BeanInfo.ICON_MONO_32x32
	};

	private static List<Class<?>> allPaletteSafeBeans() {
		List<Class<?>> all = new ArrayList<>(PALETTE_VISUAL_COMPONENTS.size() + PALETTE_NON_VISUAL_BEANS.size());
		all.addAll(PALETTE_VISUAL_COMPONENTS);
		all.addAll(PALETTE_NON_VISUAL_BEANS);
		return all;
	}

	private static List<Class<?>> allBeanInfoBackedClasses() {
		List<Class<?>> all = new ArrayList<>(60);
		all.addAll(PALETTE_VISUAL_COMPONENTS);
		all.addAll(PALETTE_NON_VISUAL_BEANS);
		all.addAll(TOP_LEVEL_AND_PARAMETERIZED_CLASSES);
		return all;
	}

	@Test
	void shouldDiscoverDedicatedBeanInfoAndAllFourIconsWithExactDimensionsForAll60Classes() throws Exception {
		List<Class<?>> allClasses = allBeanInfoBackedClasses();
		assertEquals(60, allClasses.size(), "Expected complete catalog of 60 BeanInfo-backed SwingX classes");

		Map<String, String> color16Hashes = new LinkedHashMap<>();

		for (Class<?> beanClass : allClasses) {
			String name = beanClass.getSimpleName();
			assertFalse(Modifier.isAbstract(beanClass.getModifiers()), name + " must be a concrete class");
			assertFalse(beanClass.isInterface(), name + " must not be an interface");

			// 1. Dedicated *BeanInfo class extending SimpleBeanInfo
			Class<?> beanInfoClass = Class.forName(beanClass.getName() + "BeanInfo");
			assertTrue(
					SimpleBeanInfo.class.isAssignableFrom(beanInfoClass),
					beanInfoClass.getName() + " must extend java.beans.SimpleBeanInfo");

			// 2. Standard JavaBeans introspection
			BeanInfo info = Introspector.getBeanInfo(beanClass);
			assertNotNull(info, "Introspector returned null BeanInfo for " + name);

			BeanDescriptor bd = info.getBeanDescriptor();
			assertNotNull(bd, "Missing BeanDescriptor for " + name);
			assertNotNull(bd.getDisplayName(), "Missing displayName for " + name);
			assertFalse(bd.getDisplayName().isBlank(), "Blank displayName for " + name);
			assertNotNull(bd.getShortDescription(), "Missing shortDescription for " + name);
			assertFalse(bd.getShortDescription().isBlank(), "Blank shortDescription for " + name);

			// 3. All 4 icon kinds must resolve to valid non-null images of exact dimensions
			for (int kind : ALL_ICON_KINDS) {
				Image icon = info.getIcon(kind);
				assertNotNull(icon, "Missing icon kind " + kind + " for " + name);
				int expectedSize = (kind == BeanInfo.ICON_COLOR_16x16 || kind == BeanInfo.ICON_MONO_16x16) ? 16 : 32;
				assertEquals(expectedSize, icon.getWidth(null), "Wrong width for " + name + " icon kind " + kind);
				assertEquals(expectedSize, icon.getHeight(null), "Wrong height for " + name + " icon kind " + kind);
			}

			// 4. Verify underlying PNG resources on classpath are readable, transparent, and distinct
			for (String suffix : List.of("16.png", "32.png", "16-mono.png", "32-mono.png")) {
				String resourcePath = resolveIconResourcePath(beanClass, suffix);
				try (InputStream in = beanInfoClass.getResourceAsStream(resourcePath)) {
					assertNotNull(in, "Missing icon PNG resource " + resourcePath + " for " + name);
					byte[] bytes = in.readAllBytes();
					assertTrue(bytes.length > 0, "Empty icon PNG resource " + resourcePath);
					BufferedImage bi = ImageIO.read(new ByteArrayInputStream(bytes));
					assertNotNull(bi, "Unreadable PNG resource " + resourcePath);
					int expectedSize = suffix.startsWith("16") ? 16 : 32;
					assertEquals(expectedSize, bi.getWidth(), "Wrong PNG width for " + resourcePath);
					assertEquals(expectedSize, bi.getHeight(), "Wrong PNG height for " + resourcePath);
					assertTrue(
							bi.getColorModel().hasAlpha(),
							"PNG icon must support alpha transparency: " + resourcePath);

					if ("16.png".equals(suffix)) {
						String sha256 = HexFormat.of().formatHex(
								MessageDigest.getInstance("SHA-256").digest(bytes));
						String existingOwner = color16Hashes.putIfAbsent(sha256, name);
						assertNull(
								existingOwner,
								"Duplicate 16x16 color icon detected between " + existingOwner + " and " + name);
					}
				}
			}

			// 5. Preserve editable properties and Swing events
			assertTrue(
					info.getPropertyDescriptors().length > 0,
					"Expected properties for " + name);
			if (JComponent.class.isAssignableFrom(beanClass)) {
				assertTrue(
						info.getEventSetDescriptors().length > 0,
						"Expected Swing events for visual component " + name);
			}
		}
	}

	@Test
	void shouldInstantiateAll57PaletteSafeComponentsSafelyOnEdtWithoutWindowsOrParameterizedClasses() throws Exception {
		List<Class<?>> paletteBeans = allPaletteSafeBeans();
		assertEquals(57, paletteBeans.size(), "Expected 39 visual + 18 non-visual Palette-safe beans");

		SwingUtilities.invokeAndWait(() -> {
			for (Class<?> beanClass : paletteBeans) {
				try {
					assertFalse(
							Window.class.isAssignableFrom(beanClass),
							"Top-level Window must not be in common draggable Palette: " + beanClass.getSimpleName());

					Constructor<?> ctor = beanClass.getDeclaredConstructor();
					assertTrue(
							Modifier.isPublic(ctor.getModifiers()),
							beanClass.getSimpleName() + " no-arg constructor must be public");

					Object instance = ctor.newInstance();
					assertNotNull(instance, "Failed no-arg construction for " + beanClass.getSimpleName());
				} catch (Exception e) {
					throw new AssertionError(
							"GUI Builder instantiation failed for " + beanClass.getName(), e);
				}
			}
		});
	}

	@Test
	void shouldPreserveParameterizedConstructorsAndExcludeTopLevelOrImmutableClassesFromPaletteManifests()
			throws Exception {
		// 1. JXDialog: top-level dialog requiring JComponent content (no artificial empty ctor)
		assertTrue(Window.class.isAssignableFrom(JXDialog.class));
		assertThrows(NoSuchMethodException.class, () -> JXDialog.class.getDeclaredConstructor());
		assertNotNull(JXDialog.class.getConstructor(JComponent.class));
		assertNotNull(JXDialog.class.getConstructor(Frame.class, JComponent.class));
		assertNotNull(JXDialog.class.getConstructor(Dialog.class, JComponent.class));
		assertNotNull(JXDialog.class.getConstructor(Window.class, JComponent.class));

		// 2. MatteBorderExt: immutable parameterized border (no artificial empty ctor)
		assertThrows(NoSuchMethodException.class, () -> MatteBorderExt.class.getDeclaredConstructor());
		MatteBorderExt border = new MatteBorderExt(1, 2, 3, 4, Color.GRAY);
		assertNotNull(border);
		assertEquals(Color.GRAY, border.getMatteColor());

		// 3. JXFrame: top-level application frame
		assertTrue(Window.class.isAssignableFrom(JXFrame.class));
		assertNotNull(JXFrame.class.getConstructor());

		// 4. Verify swingx-all MANIFEST.MF lists ONLY the 57 Palette-safe JavaBeans
		Path manifestPath = Path.of("..", "swingx-all", "src", "main", "manifest", "MANIFEST.MF");
		if (!Files.exists(manifestPath)) {
			manifestPath = Path.of("swingx-all", "src", "main", "manifest", "MANIFEST.MF");
		}
		assertTrue(Files.exists(manifestPath), "Expected swingx-all MANIFEST.MF at " + manifestPath);

		Manifest manifest;
		try (InputStream in = Files.newInputStream(manifestPath)) {
			manifest = new Manifest(in);
		}
		Map<String, Attributes> entries = manifest.getEntries();
		List<Class<?>> paletteBeans = allPaletteSafeBeans();
		assertEquals(
				paletteBeans.size(),
				entries.size(),
				"swingx-all MANIFEST.MF entry count must match the 57 Palette-safe JavaBeans");

		for (Class<?> beanClass : paletteBeans) {
			String entryKey = beanClass.getName().replace('.', '/') + ".class";
			Attributes attrs = entries.get(entryKey);
			assertNotNull(attrs, "Missing MANIFEST.MF entry for " + entryKey);
			assertEquals("True", attrs.getValue("Java-Bean"), "Expected Java-Bean: True for " + entryKey);
		}

		for (Class<?> excluded : TOP_LEVEL_AND_PARAMETERIZED_CLASSES) {
			String entryKey = excluded.getName().replace('.', '/') + ".class";
			assertNull(
					entries.get(entryKey),
					"Top-level or parameterized class must not be exposed in Palette MANIFEST.MF: " + entryKey);
		}
	}

	private static String resolveIconResourcePath(Class<?> beanClass, String suffix) {
		if (beanClass == DropShadowBorder.class) {
			return "/org/jdesktop/swingx/resources/DropShadowBorder" + suffix;
		}
		String pkgPath = "/" + beanClass.getPackageName().replace('.', '/') + "/resources/";
		return pkgPath + beanClass.getSimpleName() + suffix;
	}
}
