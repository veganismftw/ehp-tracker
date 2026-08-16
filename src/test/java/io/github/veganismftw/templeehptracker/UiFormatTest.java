package io.github.veganismftw.templeehptracker;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UiFormatTest
{
	@Test
	public void ehpValuesAlwaysUseTwoDecimalPlaces()
	{
		assertEquals("0.00", UiFormat.ehp(0));
		assertEquals("1.23", UiFormat.ehp(1.234));
		assertEquals("12.35", UiFormat.ehpRate(12.3451));
	}

	@Test
	public void playedTimeUsesDaysAfterTwentyFourHours()
	{
		assertEquals("23h 05m", UiFormat.playedTime(23 * 60 + 5));
		assertEquals("1d 0h 00m", UiFormat.playedTime(24 * 60));
		assertEquals("10d 2h 14m", UiFormat.playedTime(10 * 24 * 60 + 2 * 60 + 14));
	}

	@Test
	public void goalTimeMatchesXpTrackerStyle()
	{
		assertEquals("∞", UiFormat.timeTillGoal(1_000, 0));
		assertEquals("0:30:00", UiFormat.timeTillGoal(500, 1_000));
		assertEquals("9:22:21", UiFormat.timeTillGoal(33_741, 3_600));
		assertEquals("26:00:00", UiFormat.timeTillGoal(26_000, 1_000));
	}
}
