package io.github.veganismftw.templeehptracker;

import java.util.EnumSet;
import net.runelite.client.config.ConfigItem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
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
		assertEquals(CanvasSecondaryMetric.EHP_PER_HOUR, config.canvasSecondaryMeasurement());
		assertTrue(config.showCanvasSkillIcon());
		assertTrue(config.showCanvasProgressBar());
		assertTrue(config.showCanvasActiveTime());
	}

	@Test
	public void canvasSelectorsExposeSixPrimaryAndSevenSecondaryChoices()
	{
		assertEquals(6, CanvasMetric.values().length);
		assertEquals(7, CanvasSecondaryMetric.values().length);
		assertNull(CanvasSecondaryMetric.NONE.getMetric());
		EnumSet<CanvasMetric> mappedMetrics = EnumSet.noneOf(CanvasMetric.class);
		for (CanvasSecondaryMetric metric : CanvasSecondaryMetric.values())
		{
			if (metric.getMetric() != null)
			{
				mappedMetrics.add(metric.getMetric());
			}
		}
		assertEquals(EnumSet.allOf(CanvasMetric.class), mappedMetrics);
	}

	@Test
	public void secondarySelectorUsesFreshCompatibleConfigKey() throws Exception
	{
		ConfigItem item = TempleEhpConfig.class
			.getMethod("canvasSecondaryMeasurement")
			.getAnnotation(ConfigItem.class);
		assertEquals("canvasSecondaryMeasurement", item.keyName());
	}

	@Test
	public void sidebarSkillActiveTimeIsHiddenByDefault()
	{
		assertFalse(config.showSidebarActiveTime());
	}

	@Test
	public void lifetimeSummaryIsOptIn()
	{
		assertFalse(config.showLifetimeSummary());
	}
}
