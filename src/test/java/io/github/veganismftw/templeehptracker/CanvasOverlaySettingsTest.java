package io.github.veganismftw.templeehptracker;

import net.runelite.client.events.ConfigChanged;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CanvasOverlaySettingsTest
{
	@Test
	public void secondarySelectionIsAppliedDirectlyFromConfigEvent()
	{
		CanvasOverlaySettings settings = new CanvasOverlaySettings();
		ConfigChanged event = change(
			TempleEhpConfig.CANVAS_SECONDARY_KEY, CanvasSecondaryMetric.EHP_LEFT.name());

		assertTrue(settings.apply(event));
		assertEquals(CanvasSecondaryMetric.EHP_LEFT, settings.getSecondary());
	}

	@Test
	public void noneAndCompactTogglesAreAppliedWithoutWaitingForSessionRefresh()
	{
		CanvasOverlaySettings settings = new CanvasOverlaySettings();
		assertTrue(settings.apply(change(
			TempleEhpConfig.CANVAS_SECONDARY_KEY, CanvasSecondaryMetric.NONE.name())));
		assertTrue(settings.apply(change(TempleEhpConfig.CANVAS_ICON_KEY, "false")));
		assertTrue(settings.apply(change(TempleEhpConfig.CANVAS_PROGRESS_KEY, "false")));

		assertEquals(CanvasSecondaryMetric.NONE, settings.getSecondary());
		assertFalse(settings.isShowIcon());
		assertFalse(settings.isShowProgress());
	}

	private static ConfigChanged change(String key, String value)
	{
		ConfigChanged event = new ConfigChanged();
		event.setGroup(TempleEhpConfig.GROUP);
		event.setKey(key);
		event.setNewValue(value);
		return event;
	}
}
