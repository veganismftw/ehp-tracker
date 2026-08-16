package io.github.veganismftw.templeehptracker;

import net.runelite.api.Skill;

final class OverallCanvasProgress
{
	private final int totalLevel;
	private final int maximumTotalLevel;
	private final double progress;

	private OverallCanvasProgress(int totalLevel, int maximumTotalLevel, double progress)
	{
		this.totalLevel = totalLevel;
		this.maximumTotalLevel = maximumTotalLevel;
		this.progress = progress;
	}

	static OverallCanvasProgress from(EhpSession.SessionView view)
	{
		int totalLevel = 0;
		int skillCount = 0;
		double fractionalLevels = 0;
		for (EhpSession.SkillView skillView : view.getSkills())
		{
			if (skillView.getSkill() == Skill.OVERALL)
			{
				continue;
			}
			int level = Math.min(99, skillView.getGoal().getStartLevel());
			totalLevel += level;
			skillCount++;
			fractionalLevels += level;
			if (level < 99)
			{
				fractionalLevels += skillView.getGoal().getProgress() / 100D;
			}
		}

		int maximumTotalLevel = skillCount * 99;
		double progress = maximumTotalLevel <= 0
			? 0 : fractionalLevels * 100D / maximumTotalLevel;
		return new OverallCanvasProgress(totalLevel, maximumTotalLevel,
			Math.max(0, Math.min(100, progress)));
	}

	int getTotalLevel()
	{
		return totalLevel;
	}

	int getMaximumTotalLevel()
	{
		return maximumTotalLevel;
	}

	double getProgress()
	{
		return progress;
	}
}
