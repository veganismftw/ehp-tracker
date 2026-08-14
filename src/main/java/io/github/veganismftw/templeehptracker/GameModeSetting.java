package io.github.veganismftw.templeehptracker;

public enum GameModeSetting
{
	AUTO("Auto-detect"),
	MAIN("Main"),
	IRON("Iron"),
	ULTIMATE_IRON("Ultimate Iron"),
	LEVEL_3("Level 3"),
	F2P("F2P"),
	F2P_IRON("F2P Iron"),
	F2P_LEVEL_3("F2P Level 3");

	private final String displayName;

	GameModeSetting(String displayName)
	{
		this.displayName = displayName;
	}

	TempleGameMode asTempleMode()
	{
		if (this == AUTO)
		{
			throw new IllegalStateException("AUTO must be resolved from the logged-in account");
		}
		return TempleGameMode.valueOf(name());
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
