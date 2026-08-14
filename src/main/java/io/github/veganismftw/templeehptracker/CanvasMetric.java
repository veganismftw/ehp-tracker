package io.github.veganismftw.templeehptracker;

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

	@Override
	public String toString()
	{
		return label;
	}
}
