package io.github.veganismftw.templeehptracker;

import net.runelite.api.Experience;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EhpSkillGoalTest
{
	@Test
	public void levelOneUsesLevelTwoAsTheGoal()
	{
		EhpSkillGoal goal = EhpSkillGoal.forXp(0);
		assertEquals(1, goal.getStartLevel());
		assertEquals(2, goal.getEndLevel());
		assertEquals(Experience.getXpForLevel(2), goal.getEndXp());
		assertEquals(0, goal.getProgress(), 0);
		assertFalse(goal.isMaxGoal());
	}

	@Test
	public void calculatesProgressInsideTheCurrentLevel()
	{
		int start = Experience.getXpForLevel(27);
		int end = Experience.getXpForLevel(28);
		int xp = start + (end - start) / 2;
		EhpSkillGoal goal = EhpSkillGoal.forXp(xp);
		assertEquals(27, goal.getStartLevel());
		assertEquals(28, goal.getEndLevel());
		assertEquals(50, goal.getProgress(), 0.1);
	}

	@Test
	public void twoHundredMillionIsACompletedGoal()
	{
		EhpSkillGoal goal = EhpSkillGoal.forXp(Experience.MAX_SKILL_XP);
		assertEquals(Experience.MAX_VIRT_LEVEL, goal.getStartLevel());
		assertEquals(Experience.MAX_SKILL_XP, goal.getEndXp());
		assertEquals(100, goal.getProgress(), 0);
		assertTrue(goal.isMaxGoal());
	}
}
