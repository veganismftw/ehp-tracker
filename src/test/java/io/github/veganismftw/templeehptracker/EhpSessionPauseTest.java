package io.github.veganismftw.templeehptracker;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EhpSessionPauseTest
{
	@Test
	public void logoutTransitionIsDeduplicatedAndResumesOnLogin() throws Exception
	{
		EhpSession session = new EhpSession(null, null);
		Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
		xp.put(Skill.ATTACK, 1_000);
		session.initialize(xp);
		session.update(Skill.ATTACK, 1_100, 10_000);

		// Match XP Tracker's once-per-second login-state transition handling.
		session.tickLogout(true, true, 15_000, -1);
		session.tickLogout(true, false, 30_000, -1);
		session.tickLogout(true, false, 60_000, -1);
		session.tickLogout(true, true, 100_000, -1);

		SkillSession attack = skillSession(session, Skill.ATTACK);
		assertEquals(50_000, attack.getActiveMillis(130_000, -1));
		assertTrue(attack.isActive());
	}

	@Test
	public void continuouslyLoggedInStateIncludesWorldHopTime() throws Exception
	{
		EhpSession session = new EhpSession(null, null);
		Map<Skill, Integer> xp = new EnumMap<>(Skill.class);
		xp.put(Skill.ATTACK, 1_000);
		session.initialize(xp);
		session.update(Skill.ATTACK, 1_100, 10_000);

		session.tickLogout(true, true, 15_000, -1);
		session.tickLogout(true, true, 30_000, -1);
		session.tickLogout(true, true, 60_000, -1);

		SkillSession attack = skillSession(session, Skill.ATTACK);
		assertEquals(50_000, attack.getActiveMillis(60_000, -1));
		assertTrue(attack.isActive());
	}

	@SuppressWarnings("unchecked")
	private static SkillSession skillSession(EhpSession session, Skill skill) throws Exception
	{
		Field sessionsField = EhpSession.class.getDeclaredField("sessions");
		sessionsField.setAccessible(true);
		return ((Map<Skill, SkillSession>) sessionsField.get(session)).get(skill);
	}
}
