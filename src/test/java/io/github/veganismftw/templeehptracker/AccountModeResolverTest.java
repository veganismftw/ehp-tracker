package io.github.veganismftw.templeehptracker;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AccountModeResolverTest
{
	@Test
	public void autoDetectsNativeAccountTypes()
	{
		assertEquals(TempleGameMode.MAIN, AccountModeResolver.resolve(GameModeSetting.AUTO, 0, 126));
		assertEquals(TempleGameMode.LEVEL_3, AccountModeResolver.resolve(GameModeSetting.AUTO, 0, 3));
		assertEquals(TempleGameMode.IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 1, 100));
		assertEquals(TempleGameMode.ULTIMATE_IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 2, 100));
		assertEquals(TempleGameMode.IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 3, 100));
		assertEquals(TempleGameMode.IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 4, 100));
		assertEquals(TempleGameMode.IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 5, 100));
		assertEquals(TempleGameMode.IRON, AccountModeResolver.resolve(GameModeSetting.AUTO, 6, 100));
	}

	@Test
	public void explicitSettingAlwaysWins()
	{
		assertEquals(TempleGameMode.F2P_IRON,
			AccountModeResolver.resolve(GameModeSetting.F2P_IRON, 0, 3));
	}
}
