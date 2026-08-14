package io.github.veganismftw.templeehptracker;

public enum DisplayMode
{
	EHP_ONLY("EHP only"),
	XP_AND_EHP("XP and EHP");

	private final String displayName;

	DisplayMode(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
