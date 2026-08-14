package io.github.veganismftw.templeehptracker;

final class AccountModeResolver
{
	// Values published for Varbits.ACCOUNT_TYPE by RuneLite's API.
	private static final int NORMAL = 0;
	private static final int IRONMAN = 1;
	private static final int ULTIMATE_IRONMAN = 2;
	private static final int HARDCORE_IRONMAN = 3;
	private static final int GROUP_IRONMAN = 4;
	private static final int HARDCORE_GROUP_IRONMAN = 5;
	private static final int UNRANKED_GROUP_IRONMAN = 6;

	private AccountModeResolver()
	{
	}

	static TempleGameMode resolve(GameModeSetting setting, int accountType, int combatLevel)
	{
		if (setting != GameModeSetting.AUTO)
		{
			return setting.asTempleMode();
		}

		switch (accountType)
		{
			case ULTIMATE_IRONMAN:
				return TempleGameMode.ULTIMATE_IRON;
			case IRONMAN:
			case HARDCORE_IRONMAN:
			case GROUP_IRONMAN:
			case HARDCORE_GROUP_IRONMAN:
			case UNRANKED_GROUP_IRONMAN:
				return TempleGameMode.IRON;
			case NORMAL:
			default:
				return combatLevel == 3 ? TempleGameMode.LEVEL_3 : TempleGameMode.MAIN;
		}
	}
}
