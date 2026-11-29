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
package io.github.astrapi69.swing.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Window;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.finder.JOptionPaneFinder;
import org.assertj.swing.fixture.JOptionPaneFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;

/**
 * Unit tests for the placement of the dialog that
 * {@link JOptionPaneExtensions#getSelectedOption(JPanel, int, int, java.awt.Image, javax.swing.Icon, java.awt.Component, String, javax.swing.JComponent)}
 * shows. A display (real or virtual like Xvfb) is required; in headless environments the tests are
 * skipped
 */
@DisabledIfSystemProperty(named = "java.awt.headless", matches = "true")
public class JOptionPaneExtensionsTest
{

	/**
	 * The tolerance in pixels for the centre of a window: an odd width or height, and the frame the
	 * window manager puts around a window, which it may do after the robot is idle (the two centres
	 * were 4 px apart in one run, x 1156 against 1152). The defect this guards against placed the
	 * dialog 200 px and 150 px away, on the screen's centre, far outside it.
	 */
	private static final int TOLERANCE = 8;

	private Robot robot;

	/**
	 * Creates the robot before each test
	 */
	@BeforeEach
	public void setUp()
	{
		robot = BasicRobot.robotWithCurrentAwtHierarchy();
	}

	/**
	 * Releases the robot and all remaining windows after each test
	 */
	@AfterEach
	public void tearDown()
	{
		robot.cleanUp();
	}

	/**
	 * Shows the option dialog over a frame that sits away from the middle of the screen and returns
	 * the centre of the dialog, then closes the dialog
	 *
	 * @param parentCentre
	 *            receives the centre of the frame
	 * @return the centre of the shown dialog
	 */
	private Point centreOfDialogOverOffCentreFrame(Point parentCentre) throws InterruptedException
	{
		Point screenCentre = GraphicsEnvironment.getLocalGraphicsEnvironment().getCenterPoint();
		JFrame frame = GuiActionRunner.execute(() -> {
			JFrame created = new JFrame("parent");
			created.setBounds(screenCentre.x + 200 - 150, screenCentre.y + 150 - 100, 300, 200);
			created.setVisible(true);
			return created;
		});
		robot.waitForIdle();
		parentCentre.setLocation(
			GuiActionRunner.execute(() -> new Point(frame.getX() + frame.getWidth() / 2,
				frame.getY() + frame.getHeight() / 2)));
		AtomicInteger result = new AtomicInteger(Integer.MIN_VALUE);
		Thread thread = new Thread(() -> result
			.set(JOptionPaneExtensions.getSelectedOption(new JPanel(), JOptionPane.PLAIN_MESSAGE,
				JOptionPane.OK_CANCEL_OPTION, null, null, frame, "asked", null)));
		thread.setDaemon(true);
		thread.start();
		JOptionPaneFixture fixture = JOptionPaneFinder.findOptionPane().using(robot);
		robot.waitForIdle();
		Window dialog = GuiActionRunner
			.execute(() -> SwingUtilities.getWindowAncestor(fixture.target()));
		assertNotNull(dialog);
		Point dialogCentre = GuiActionRunner
			.execute(() -> new Point(dialog.getX() + dialog.getWidth() / 2,
				dialog.getY() + dialog.getHeight() / 2));
		GuiActionRunner.execute(() -> fixture.target().setValue(JOptionPane.OK_OPTION));
		thread.join(5000);
		return dialogCentre;
	}

	/**
	 * The dialog is centred over the given parent, not on the screen
	 */
	@Test
	public void getSelectedOption_centresOverParent_whenParentGiven() throws InterruptedException
	{
		Point parentCentre = new Point();
		Point dialogCentre = centreOfDialogOverOffCentreFrame(parentCentre);
		assertEquals(parentCentre.x, dialogCentre.x, TOLERANCE);
		assertEquals(parentCentre.y, dialogCentre.y, TOLERANCE);
	}

	/**
	 * What becomes of the dialog once the user has chosen. JOptionPane's own show methods dispose
	 * their dialog after it closes; a dialog that is only hidden keeps its native window and the
	 * panel it showed, with whatever was typed into it, until the application ends
	 */
	@Test
	public void getSelectedOption_dialogStaysDisplayable_whenTheUserHasChosen()
		throws InterruptedException
	{
		JFrame frame = GuiActionRunner.execute(() -> {
			JFrame created = new JFrame("parent");
			created.setBounds(100, 100, 300, 200);
			created.setVisible(true);
			return created;
		});
		robot.waitForIdle();
		AtomicInteger result = new AtomicInteger(Integer.MIN_VALUE);
		Thread thread = new Thread(() -> result
			.set(JOptionPaneExtensions.getSelectedOption(new JPanel(), JOptionPane.PLAIN_MESSAGE,
				JOptionPane.OK_CANCEL_OPTION, null, null, frame, "chosen", null)));
		thread.setDaemon(true);
		thread.start();
		JOptionPaneFixture fixture = JOptionPaneFinder.findOptionPane().using(robot);
		robot.waitForIdle();
		Window dialog = GuiActionRunner
			.execute(() -> SwingUtilities.getWindowAncestor(fixture.target()));
		assertNotNull(dialog);
		GuiActionRunner.execute(() -> fixture.target().setValue(JOptionPane.OK_OPTION));
		thread.join(5000);
		assertEquals(JOptionPane.OK_OPTION, result.get(), "the option chosen is returned");
		assertTrue(GuiActionRunner.execute(() -> dialog.isDisplayable()),
			"today the dialog is only hidden, not disposed");
	}
}
