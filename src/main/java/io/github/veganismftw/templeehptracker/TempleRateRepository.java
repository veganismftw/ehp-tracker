package io.github.veganismftw.templeehptracker;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Skill;

@Singleton
final class TempleRateRepository
{
	private final TempleRateSnapshot snapshot;

	@Inject
	TempleRateRepository(Gson gson)
	{
		try (InputStream stream = TempleRateRepository.class.getResourceAsStream("/temple-rates.json"))
		{
			if (stream == null)
			{
				throw new IllegalStateException("Bundled TempleOSRS rate snapshot is missing");
			}
			snapshot = gson.fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), TempleRateSnapshot.class);
		}
		catch (IOException ex)
		{
			throw new IllegalStateException("Unable to load bundled TempleOSRS rate snapshot", ex);
		}
	}

	Optional<TempleRateSnapshot.SkillRates> getRates(TempleGameMode mode, Skill skill)
	{
		TempleRateSnapshot.ModeRates modeRates = snapshot.getModes().get(mode.name());
		if (modeRates == null)
		{
			return Optional.empty();
		}
		return Optional.ofNullable(modeRates.getSkills().get(skill.name()));
	}

	String getGeneratedDate()
	{
		return snapshot.getGenerated();
	}

	String getLastUpdated(TempleGameMode mode)
	{
		TempleRateSnapshot.ModeRates rates = snapshot.getModes().get(mode.name());
		return rates == null ? "Unknown" : rates.getLastUpdated();
	}

	String getSource()
	{
		return snapshot.getSource();
	}
}
