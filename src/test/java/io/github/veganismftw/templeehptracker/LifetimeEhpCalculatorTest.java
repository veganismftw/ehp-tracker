package io.github.veganismftw.templeehptracker;

import com.google.gson.Gson;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LifetimeEhpCalculatorTest
{
	private EhpCalculator ehpCalculator;
	private LifetimeEhpCalculator lifetimeCalculator;

	@Before
	public void setUp()
	{
		ehpCalculator = new EhpCalculator(new TempleRateRepository(new Gson()));
		lifetimeCalculator = new LifetimeEhpCalculator(ehpCalculator);
	}

	@Test
	public void calculatesEstimateLocallyFromBundledRates()
	{
		Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
		xp.put(Skill.AGILITY, 100_000);
		xp.put(Skill.COOKING, 37_224);
		double expected = ehpCalculator.calculate(
			TempleGameMode.MAIN, Skill.AGILITY, 0, 100_000, 0)
			+ ehpCalculator.calculate(
				TempleGameMode.MAIN, Skill.COOKING, 0, 37_224, 0);

		LifetimeEhpCalculator.LifetimeView view = lifetimeCalculator.calculate(
			TempleGameMode.MAIN, xp, 600, true);
		assertEquals(expected, view.getEstimatedEhp(), 1e-9);
	}

	@Test
	public void calculatesEfficiencyAsEhpPerPlayedHourPercent()
	{
		assertEquals(25, LifetimeEhpCalculator.efficiencyPercent(50, 12_000), 1e-9);
	}

	@Test
	public void distinguishesUnavailablePlaytimeFromZeroEfficiency()
	{
		LifetimeEhpCalculator.LifetimeView unavailable = lifetimeCalculator.calculate(
			TempleGameMode.MAIN, new EnumMap<>(Skill.class), 0, false);
		assertFalse(unavailable.isPlaytimeAvailable());

		Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
		xp.put(Skill.AGILITY, 100_000);
		LifetimeEhpCalculator.LifetimeView available = lifetimeCalculator.calculate(
			TempleGameMode.MAIN, xp, 60, true);
		assertTrue(available.isPlaytimeAvailable());
	}
}
