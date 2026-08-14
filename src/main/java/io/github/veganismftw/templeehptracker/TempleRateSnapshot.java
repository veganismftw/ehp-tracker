package io.github.veganismftw.templeehptracker;

import java.util.Collections;
import java.util.List;
import java.util.Map;

final class TempleRateSnapshot
{
	private String source;
	private String generated;
	private Map<String, ModeRates> modes;

	String getSource()
	{
		return source;
	}

	String getGenerated()
	{
		return generated;
	}

	Map<String, ModeRates> getModes()
	{
		return modes == null ? Collections.emptyMap() : modes;
	}

	static final class ModeRates
	{
		private String lastUpdated;
		private Map<String, SkillRates> skills;

		String getLastUpdated()
		{
			return lastUpdated;
		}

		Map<String, SkillRates> getSkills()
		{
			return skills == null ? Collections.emptyMap() : skills;
		}
	}

	static final class SkillRates
	{
		private boolean interpolate;
		private List<RateRow> rows;

		boolean isInterpolate()
		{
			return interpolate;
		}

		List<RateRow> getRows()
		{
			return rows == null ? Collections.emptyList() : rows;
		}
	}

	static final class RateRow
	{
		private int xp;
		private double rate;
		private String method;
		private boolean direct;

		int getXp()
		{
			return xp;
		}

		double getRate()
		{
			return rate;
		}

		String getMethod()
		{
			return method;
		}

		boolean isDirect()
		{
			return direct;
		}
	}
}
