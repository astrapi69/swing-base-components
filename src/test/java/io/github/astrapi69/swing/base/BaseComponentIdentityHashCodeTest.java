/**
 * The MIT License
 *
 * Copyright (C) 2026 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.swing.base;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import javax.swing.GroupLayout;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import io.github.astrapi69.model.BaseModel;

/**
 * Tests that the base components use the identity equality and the identity hash code of
 * {@link Object}, as {@link java.awt.Component} and {@link javax.swing.JComponent} do. Swing and
 * AWT keep components as keys of hash based maps ({@link GroupLayout} in its component infos, the
 * keyboard manager by the top level container), and the contract of {@link Object#hashCode()} asks
 * that the hash code stays the same while the object is in such a map. A hash code over the state
 * of the component breaks that as soon as the state changes.
 */
public class BaseComponentIdentityHashCodeTest
{

	/**
	 * The components that carried a generated equals and hash code before
	 *
	 * @return the classes
	 */
	static Stream<Class<?>> components()
	{
		return Stream.of(AbstractApplicationFrame.class, BaseCardLayoutPanel.class,
			BaseDialog.class, BaseFrame.class, BasePanel.class, BaseWindow.class,
			PanelDialog.class);
	}

	/**
	 * Tests that every component inherits the hash code of {@link Object}
	 *
	 * @param componentClass
	 *            the component class
	 * @throws NoSuchMethodException
	 *             is thrown if the method cannot be found
	 */
	@ParameterizedTest(name = "{0} inherits hashCode")
	@MethodSource("components")
	public void testHashCodeIsInherited(final Class<?> componentClass) throws NoSuchMethodException
	{
		assertEquals(Object.class, componentClass.getMethod("hashCode").getDeclaringClass());
	}

	/**
	 * Tests that every component inherits the equals method of {@link Object}
	 *
	 * @param componentClass
	 *            the component class
	 * @throws NoSuchMethodException
	 *             is thrown if the method cannot be found
	 */
	@ParameterizedTest(name = "{0} inherits equals")
	@MethodSource("components")
	public void testEqualsIsInherited(final Class<?> componentClass) throws NoSuchMethodException
	{
		assertEquals(Object.class,
			componentClass.getMethod("equals", Object.class).getDeclaringClass());
	}

	/**
	 * Tests that the hash code of a base panel stays the same when its model changes
	 */
	@Test
	public void testHashCodeOfBasePanelStaysAfterModelChange()
	{
		BasePanel<String> panel = new BasePanel<>();
		int hashCodeBefore = panel.hashCode();

		panel.setModel(BaseModel.of("model"));

		assertEquals(hashCodeBefore, panel.hashCode());
	}

	/**
	 * Tests that a base panel stays findable in a hash map after its model changed
	 */
	@Test
	public void testBasePanelIsFoundInHashMapAfterModelChange()
	{
		BasePanel<String> panel = new BasePanel<>();
		Map<Object, String> map = new HashMap<>();
		map.put(panel, "panel");

		panel.setModel(BaseModel.of("model"));

		assertEquals("panel", map.get(panel));
	}

	/**
	 * Tests that a group layout holding a base panel lays out after the model changed
	 */
	@Test
	public void testGroupLayoutLaysOutAfterModelChange()
	{
		JPanel container = new JPanel();
		GroupLayout layout = new GroupLayout(container);
		container.setLayout(layout);
		BasePanel<String> panel = new BasePanel<>();
		container.add(panel);
		layout.setHorizontalGroup(layout.createParallelGroup().addComponent(panel));
		layout.setVerticalGroup(layout.createSequentialGroup().addComponent(panel));

		panel.setModel(BaseModel.of("model"));

		assertDoesNotThrow(() -> layout.layoutContainer(container));
		assertDoesNotThrow(() -> layout.preferredLayoutSize(container));
	}
}
