package io.github.veganismftw.templeehptracker;

public enum TempleGameMode
{
	MAIN("Main"),
	IRON("Iron"),
	ULTIMATE_IRON("Ultimate Iron"),
	LEVEL_3("Level 3"),
	F2P("F2P"),
	F2P_IRON("F2P Iron"),
	F2P_LEVEL_3("F2P Level 3");

	private final String displayName;

	TempleGameMode(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
