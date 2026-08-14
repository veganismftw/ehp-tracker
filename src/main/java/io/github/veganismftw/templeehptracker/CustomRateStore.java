package io.github.veganismftw.templeehptracker;

import java.util.Locale;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Skill;
import net.runelite.client.config.ConfigManager;

@Singleton
final class CustomRateStore
{
	private static final String ENABLED_PREFIX = "customEnabled.";
	private static final String RATE_PREFIX = "customRate.";
	private final ConfigManager configManager;

	@Inject
	CustomRateStore(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	boolean isEnabled(Skill skill)
	{
		return Boolean.parseBoolean(configManager.getConfiguration(
			TempleEhpConfig.GROUP, ENABLED_PREFIX + key(skill)));
	}

	double getRate(Skill skill)
	{
		String value = configManager.getConfiguration(TempleEhpConfig.GROUP, RATE_PREFIX + key(skill));
		if (value == null)
		{
			return 0;
		}
		try
		{
			double rate = Double.parseDouble(value);
			return rate > 0 ? rate : 0;
		}
		catch (NumberFormatException ignored)
		{
			return 0;
		}
	}

	double getActiveRate(Skill skill)
	{
		return isEnabled(skill) ? getRate(skill) : 0;
	}

	void setEnabled(Skill skill, boolean enabled)
	{
		configManager.setConfiguration(TempleEhpConfig.GROUP, ENABLED_PREFIX + key(skill), enabled);
	}

	void setRate(Skill skill, double rate)
	{
		if (rate > 0)
		{
			configManager.setConfiguration(TempleEhpConfig.GROUP, RATE_PREFIX + key(skill), rate);
		}
	}

	void reset(Skill skill)
	{
		configManager.unsetConfiguration(TempleEhpConfig.GROUP, ENABLED_PREFIX + key(skill));
		configManager.unsetConfiguration(TempleEhpConfig.GROUP, RATE_PREFIX + key(skill));
	}

	private static String key(Skill skill)
	{
		return skill.name().toLowerCase(Locale.ENGLISH);
	}
}
