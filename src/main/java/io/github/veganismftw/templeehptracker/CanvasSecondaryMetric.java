package io.github.veganismftw.templeehptracker;

public enum CanvasSecondaryMetric
{
	NONE("None", null),
	EHP_GAINED("EHP gained", CanvasMetric.EHP_GAINED),
	EHP_PER_HOUR("EHP/h", CanvasMetric.EHP_PER_HOUR),
	EHP_LEFT("EHP left", CanvasMetric.EHP_LEFT),
	XP_GAINED("XP gained", CanvasMetric.XP_GAINED),
	XP_PER_HOUR("XP/h", CanvasMetric.XP_PER_HOUR),
	XP_LEFT("XP left", CanvasMetric.XP_LEFT);

	private final String label;
	private final CanvasMetric metric;

	CanvasSecondaryMetric(String label, CanvasMetric metric)
	{
		this.label = label;
		this.metric = metric;
	}

	CanvasMetric getMetric()
	{
		return metric;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
