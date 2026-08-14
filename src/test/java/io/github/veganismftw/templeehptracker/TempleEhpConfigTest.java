package io.github.veganismftw.templeehptracker;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TempleEhpConfigTest
{
	private final TempleEhpConfig config = new TempleEhpConfig()
	{
	};

	@Test
	public void canvasDefaultsMatchXpTrackerStyleLayout()
	{
		assertEquals(CanvasMetric.EHP_GAINED, config.canvasPrimaryMetric());
		assertEquals(CanvasMetric.EHP_PER_HOUR, config.canvasSecondaryMetric());
		assertTrue(config.showCanvasProgressBar());
		assertTrue(config.showCanvasActiveTime());
	}

	@Test
	public void sidebarSkillActiveTimeIsHiddenByDefault()
	{
		assertFalse(config.showSidebarActiveTime());
	}
}
