package io.github.veganismftw.templeehptracker;

import net.runelite.api.Skill;

public enum CanvasMetric
{
	EHP_GAINED("EHP gained")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.ehp(view.getEhpGained());
		}
	},
	EHP_PER_HOUR("EHP/h")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.ehp(view.getEhpPerHour());
		}
	},
	EHP_LEFT("EHP left")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.ehp(view.getEhpLeft());
		}
	},
	XP_GAINED("XP gained")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.integer(view.getXpGained());
		}
	},
	XP_PER_HOUR("XP/h")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.integer(view.getXpPerHour());
		}
	},
	XP_LEFT("XP left")
	{
		@Override
		String format(EhpSession.SkillView view)
		{
			return UiFormat.integer(Math.max(0, view.getGoal().getEndXp() - view.getCurrentXp()));
		}
	};

	private final String label;

	CanvasMetric(String label)
	{
		this.label = label;
	}

	String getLabel()
	{
		return label;
	}

	abstract String format(EhpSession.SkillView view);

	String format(EhpSession.SessionView view)
	{
		switch (this)
		{
			case EHP_GAINED:
				return UiFormat.ehp(view.getEhpGained());
			case EHP_PER_HOUR:
				return UiFormat.ehpRate(view.getEhpPerHour());
			case EHP_LEFT:
				double ehpLeft = 0;
				for (EhpSession.SkillView skillView : view.getSkills())
				{
					if (skillView.getSkill() != Skill.OVERALL)
					{
						ehpLeft += skillView.getEhpLeft();
					}
				}
				return UiFormat.ehp(ehpLeft);
			case XP_GAINED:
				return UiFormat.integer(view.getXpGained());
			case XP_PER_HOUR:
				return UiFormat.integer(view.getXpPerHour());
			case XP_LEFT:
				long xpLeft = 0;
				for (EhpSession.SkillView skillView : view.getSkills())
				{
					if (skillView.getSkill() != Skill.OVERALL)
					{
						xpLeft += Math.max(0,
							skillView.getGoal().getEndXp() - skillView.getCurrentXp());
					}
				}
				return UiFormat.integer(xpLeft);
			default:
				throw new IllegalStateException("Unhandled canvas metric " + this);
		}
	}

	@Override
	public String toString()
	{
		return label;
	}
}
