package io.github.veganismftw.templeehptracker;

import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Skill;

/**
 * Produces an offline lifetime estimate from the bundled rate snapshot.
 *
 * <p>This deliberately ignores custom rates. Until the bundled model includes
 * every TempleOSRS BXP and special-function rule, callers must label the result
 * as an estimate rather than canonical Temple EHP.</p>
 */
@Singleton
final class LifetimeEhpCalculator
{
	private final EhpCalculator calculator;

	@Inject
	LifetimeEhpCalculator(EhpCalculator calculator)
	{
		this.calculator = calculator;
	}

	LifetimeView calculate(TempleGameMode mode, Map<Skill, Integer> currentXp,
		int playtimeMinutes, boolean playtimeAvailable)
	{
		double estimatedEhp = 0;
		for (Map.Entry<Skill, Integer> entry : currentXp.entrySet())
		{
			estimatedEhp += calculator.calculate(
				mode,
				entry.getKey(),
				0,
				Math.max(0, entry.getValue()),
				0);
		}

		boolean hasPlaytime = playtimeAvailable && playtimeMinutes > 0;
		double efficiency = hasPlaytime
			? efficiencyPercent(estimatedEhp, playtimeMinutes)
			: 0;
		return new LifetimeView(estimatedEhp, playtimeMinutes, hasPlaytime, efficiency);
	}

	static double efficiencyPercent(double totalEhp, int playtimeMinutes)
	{
		if (totalEhp < 0 || playtimeMinutes <= 0)
		{
			return 0;
		}
		return totalEhp * 60D * 100D / playtimeMinutes;
	}

	static final class LifetimeView
	{
		private final double estimatedEhp;
		private final int playtimeMinutes;
		private final boolean playtimeAvailable;
		private final double efficiencyPercent;

		private LifetimeView(double estimatedEhp, int playtimeMinutes,
			boolean playtimeAvailable, double efficiencyPercent)
		{
			this.estimatedEhp = estimatedEhp;
			this.playtimeMinutes = playtimeMinutes;
			this.playtimeAvailable = playtimeAvailable;
			this.efficiencyPercent = efficiencyPercent;
		}

		double getEstimatedEhp()
		{
			return estimatedEhp;
		}

		int getPlaytimeMinutes()
		{
			return playtimeMinutes;
		}

		boolean isPlaytimeAvailable()
		{
			return playtimeAvailable;
		}

		double getEfficiencyPercent()
		{
			return efficiencyPercent;
		}
	}
}
