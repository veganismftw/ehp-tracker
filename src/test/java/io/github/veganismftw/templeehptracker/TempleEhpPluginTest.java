package io.github.veganismftw.templeehptracker;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;
import net.runelite.api.GameState;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TempleEhpPluginTest
{
	@Test
	public void worldHopsAreNotTreatedAsLogouts()
	{
		assertTrue(TempleEhpPlugin.isLoggedInForTracking(GameState.HOPPING));
		assertTrue(TempleEhpPlugin.isLoggedInForTracking(GameState.LOADING));
		assertTrue(TempleEhpPlugin.isLoggedInForTracking(GameState.LOGGED_IN));
		assertTrue(TempleEhpPlugin.isLoggedInForTracking(GameState.CONNECTION_LOST));
	}

	@Test
	public void loginStatesAreTreatedAsLoggedOut()
	{
		assertFalse(TempleEhpPlugin.isLoggedInForTracking(GameState.LOGIN_SCREEN));
		assertFalse(TempleEhpPlugin.isLoggedInForTracking(GameState.LOGIN_SCREEN_AUTHENTICATOR));
		assertFalse(TempleEhpPlugin.isLoggedInForTracking(GameState.LOGGING_IN));
	}

	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(TempleEhpPlugin.class);
		RuneLite.main(args);
	}
}
