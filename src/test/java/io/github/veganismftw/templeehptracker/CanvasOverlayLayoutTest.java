package io.github.veganismftw.templeehptracker;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CanvasOverlayLayoutTest
{
	@Test
	public void removingIconShrinksOverlayByIconAndGap()
	{
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			int withoutIcon = CanvasOverlayLayout.preferredWidth(
				graphics, 0, 0, "EHP gained", "12.34", "EHP/h", "0.56");
			int withIcon = CanvasOverlayLayout.preferredWidth(
				graphics, 21, 0, "EHP gained", "12.34", "EHP/h", "0.56");
			assertEquals(25, withIcon - withoutIcon);
			assertTrue(withoutIcon < withIcon);
		}
		finally
		{
			graphics.dispose();
		}
	}

	@Test
	public void progressBarMinimumIsRespected()
	{
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			int width = CanvasOverlayLayout.preferredWidth(
				graphics, 0, CanvasOverlayLayout.PROGRESS_BAR_MINIMUM_WIDTH, "XP/h", "1");
			assertTrue(width >= CanvasOverlayLayout.PROGRESS_BAR_MINIMUM_WIDTH);
		}
		finally
		{
			graphics.dispose();
		}
	}

	@Test
	public void manuallySizedOverlayAlsoShrinksWhenIconIsHidden()
	{
		Dimension hidden = CanvasOverlayLayout.resizeUserWidth(
			new Dimension(140, 70), 125, 100);
		assertEquals(new Dimension(115, 70), hidden);
		Dimension shownAgain = CanvasOverlayLayout.resizeUserWidth(hidden, 100, 125);
		assertEquals(new Dimension(140, 70), shownAgain);
	}

	@Test
	public void removingSecondaryRowPreservesOnlyTheUsersExtraWidth()
	{
		Dimension compact = CanvasOverlayLayout.resizeUserWidth(
			new Dimension(150, 50), 130, 90);
		assertEquals(new Dimension(110, 50), compact);
	}
}
