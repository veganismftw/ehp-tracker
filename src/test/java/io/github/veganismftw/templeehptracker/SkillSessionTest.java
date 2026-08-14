package io.github.veganismftw.templeehptracker;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SkillSessionTest
{
	@Test
	public void pausesAtTheConfiguredIdleBoundary()
	{
		SkillSession session = new SkillSession();
		session.initialize(1_000);
		session.update(1_100, 10_000);
		session.update(1_200, 20_000);
		session.applyIdlePause(90_000, 60_000);

		assertEquals(70_000, session.getActiveMillis(90_000, 60_000));
		assertEquals(200, session.getXpGained());
		assertFalse(session.isActive());
	}

	@Test
	public void excludesXpGainedDuringLogout()
	{
		SkillSession session = new SkillSession();
		session.initialize(1_000);
		session.update(1_100, 10_000);
		session.pause(20_000, 60_000);
		session.reconcile(1_500);

		assertEquals(100, session.getXpGained());
		assertEquals(1_500, session.getCurrentXp());
	}

	@Test
	public void disabledAutoPauseKeepsTimerRunning()
	{
		SkillSession session = new SkillSession();
		session.initialize(1_000);
		session.update(1_100, 10_000);
		session.applyIdlePause(3_610_000, -1);

		assertEquals(3_600_000, session.getActiveMillis(3_610_000, -1));
		assertTrue(session.isActive());
	}
}
