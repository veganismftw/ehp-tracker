package io.github.veganismftw.templeehptracker;

import java.awt.Rectangle;
import net.runelite.api.Point;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TempleEhpPluginMenuTest
{
	@Test
	public void recognizesPointInsideWidgetBounds()
	{
		Rectangle bounds = new Rectangle(50, 60, 100, 20);
		assertTrue(TempleEhpPlugin.containsPoint(bounds, new Point(100, 70)));
		assertFalse(TempleEhpPlugin.containsPoint(bounds, new Point(49, 70)));
		assertFalse(TempleEhpPlugin.containsPoint(bounds, new Point(100, 80)));
	}

	@Test
	public void rejectsMissingBoundsOrMousePosition()
	{
		assertFalse(TempleEhpPlugin.containsPoint(null, new Point(100, 70)));
		assertFalse(TempleEhpPlugin.containsPoint(new Rectangle(50, 60, 100, 20), null));
	}
}
