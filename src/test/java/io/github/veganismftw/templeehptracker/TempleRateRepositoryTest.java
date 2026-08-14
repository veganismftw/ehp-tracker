package io.github.veganismftw.templeehptracker;

import com.google.gson.Gson;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TempleRateRepositoryTest
{
	@Test
	public void bundledSnapshotContainsEveryTempleMode()
	{
		TempleRateRepository repository = new TempleRateRepository(new Gson());
		for (TempleGameMode mode : TempleGameMode.values())
		{
			assertFalse(repository.getLastUpdated(mode).isEmpty());
			assertFalse(repository.getLastUpdated(mode).equals("Unknown"));
		}
	}

	@Test
	public void snapshotIncludesSailingWhereTemplePublishesIt()
	{
		TempleRateRepository repository = new TempleRateRepository(new Gson());
		assertTrue(repository.getRates(TempleGameMode.MAIN, Skill.SAILING).isPresent());
		assertTrue(repository.getRates(TempleGameMode.IRON, Skill.SAILING).isPresent());
		assertFalse(repository.getRates(TempleGameMode.F2P, Skill.SAILING).isPresent());
	}

	@Test
	public void everyPublishedSkillHasALevelOneRate()
	{
		TempleRateRepository repository = new TempleRateRepository(new Gson());
		for (TempleGameMode mode : TempleGameMode.values())
		{
			for (Skill skill : Skill.values())
			{
				repository.getRates(mode, skill).ifPresent(rates ->
				{
					assertFalse(mode + " " + skill + " has no rate rows", rates.getRows().isEmpty());
					assertEquals(mode + " " + skill + " has no level-one rate",
						0, rates.getRows().get(0).getXp());
				});
			}
		}
	}
}
