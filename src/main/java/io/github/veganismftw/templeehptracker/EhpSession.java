package io.github.veganismftw.templeehptracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Skill;

@Singleton
final class EhpSession
{
	private final Map<Skill, SkillSession> sessions = new EnumMap<>(Skill.class);
	private final EhpCalculator calculator;
	private final CustomRateStore customRateStore;
	private long overallAccumulatedMillis;
	private long overallActiveSince;
	private long overallLastGainAt;
	private boolean overallActive;
	private boolean overallPausedForLogout;
	private boolean previouslyLoggedIn;
	private boolean initialized;

	@Inject
	EhpSession(EhpCalculator calculator, CustomRateStore customRateStore)
	{
		this.calculator = calculator;
		this.customRateStore = customRateStore;
		for (Skill skill : Skill.values())
		{
			sessions.put(skill, new SkillSession());
		}
	}

	synchronized void initialize(Map<Skill, Integer> currentXp)
	{
		for (Skill skill : Skill.values())
		{
			sessions.get(skill).initialize(currentXp.getOrDefault(skill, 0));
		}
		overallAccumulatedMillis = 0;
		overallActiveSince = 0;
		overallLastGainAt = 0;
		overallActive = false;
		overallPausedForLogout = false;
		initialized = true;
	}

	synchronized void reset(Map<Skill, Integer> currentXp)
	{
		initialize(currentXp);
	}

	synchronized void reconcile(Map<Skill, Integer> currentXp)
	{
		if (!initialized)
		{
			initialize(currentXp);
			return;
		}
		for (Skill skill : Skill.values())
		{
			sessions.get(skill).reconcile(currentXp.getOrDefault(skill, 0));
		}
	}

	synchronized void update(Skill skill, int xp, long now)
	{
		if (!initialized || skill == null)
		{
			return;
		}
		if (sessions.get(skill).update(xp, now))
		{
			if (!overallActive)
			{
				overallActive = true;
				overallActiveSince = now;
			}
			overallLastGainAt = now;
		}
	}

	synchronized void tick(long now, long pauseAfterMillis)
	{
		if (!initialized)
		{
			return;
		}
		for (SkillSession session : sessions.values())
		{
			session.applyIdlePause(now, pauseAfterMillis);
		}
		if (pauseAfterMillis >= 0 && overallActive && now - overallLastGainAt >= pauseAfterMillis)
		{
			long pauseAt = overallLastGainAt + pauseAfterMillis;
			overallAccumulatedMillis += Math.max(0, pauseAt - overallActiveSince);
			overallActive = false;
		}
	}

	synchronized void tickLogout(boolean pauseOnLogout, boolean loggedIn, long now,
		long pauseAfterMillis)
	{
		if (!previouslyLoggedIn && loggedIn)
		{
			previouslyLoggedIn = true;
			resumeAfterLogin(now, pauseAfterMillis);
		}
		else if (previouslyLoggedIn && !loggedIn)
		{
			previouslyLoggedIn = false;
			if (pauseOnLogout)
			{
				pauseForLogout(now, pauseAfterMillis);
			}
		}
	}

	private void pauseForLogout(long now, long pauseAfterMillis)
	{
		for (SkillSession session : sessions.values())
		{
			session.pauseForLogout(now, pauseAfterMillis);
		}
		if (overallActive)
		{
			tick(now, pauseAfterMillis);
			if (overallActive)
			{
				overallAccumulatedMillis += Math.max(0, now - overallActiveSince);
				overallActive = false;
				overallPausedForLogout = true;
			}
		}
	}

	private void resumeAfterLogin(long now, long pauseAfterMillis)
	{
		for (SkillSession session : sessions.values())
		{
			session.resumeAfterLogin(now, pauseAfterMillis);
		}
		if (!overallPausedForLogout)
		{
			return;
		}

		overallPausedForLogout = false;
		if (pauseAfterMillis >= 0 && now - overallLastGainAt >= pauseAfterMillis)
		{
			return;
		}

		overallActive = true;
		overallActiveSince = now;
	}

	synchronized SessionView snapshot(TempleGameMode mode, long now, long pauseAfterMillis)
	{
		if (!initialized)
		{
			return SessionView.empty();
		}

		List<SkillView> skillViews = new ArrayList<>();
		double totalEhp = 0;
		int totalXp = 0;
		for (Skill skill : Skill.values())
		{
			SkillSession session = sessions.get(skill);
			long activeMillis = session.getActiveMillis(now, pauseAfterMillis);
			double customRate = customRateStore.getActiveRate(skill);
			double ehp = calculator.calculate(
				mode,
				skill,
				session.getStartXp(),
				session.getCurrentXp(),
				customRate);
			EhpSkillGoal goal = EhpSkillGoal.forXp(session.getCurrentXp());
			double ehpLeft = calculator.calculate(
				mode,
				skill,
				session.getCurrentXp(),
				goal.getEndXp(),
				customRate);
			int xpGained = session.getXpGained();
			totalEhp += ehp;
			totalXp += xpGained;
			skillViews.add(new SkillView(
				skill,
				session.getCurrentXp(),
				xpGained,
				ehp,
				perHour(ehp, activeMillis),
				ehpLeft,
				perHour(xpGained, activeMillis),
				activeMillis,
				session.isActive(),
				goal));
		}

		long overallMillis = overallAccumulatedMillis;
		if (overallActive)
		{
			long effectiveNow = pauseAfterMillis < 0
				? now
				: Math.min(now, overallLastGainAt + pauseAfterMillis);
			overallMillis += Math.max(0, effectiveNow - overallActiveSince);
		}
		return new SessionView(
			true,
			Collections.unmodifiableList(skillViews),
			totalEhp,
			perHour(totalEhp, overallMillis),
			totalXp,
			perHour(totalXp, overallMillis),
			overallMillis);
	}

	synchronized int getCurrentXp(Skill skill)
	{
		return initialized ? sessions.get(skill).getCurrentXp() : 0;
	}

	synchronized boolean isInitialized()
	{
		return initialized;
	}

	private static double perHour(double value, long millis)
	{
		return millis <= 0 ? 0 : value * 3_600_000D / millis;
	}

	static final class SessionView
	{
		private final boolean initialized;
		private final List<SkillView> skills;
		private final double ehpGained;
		private final double ehpPerHour;
		private final int xpGained;
		private final double xpPerHour;
		private final long activeMillis;

		private SessionView(boolean initialized, List<SkillView> skills, double ehpGained,
			double ehpPerHour, int xpGained, double xpPerHour, long activeMillis)
		{
			this.initialized = initialized;
			this.skills = skills;
			this.ehpGained = ehpGained;
			this.ehpPerHour = ehpPerHour;
			this.xpGained = xpGained;
			this.xpPerHour = xpPerHour;
			this.activeMillis = activeMillis;
		}

		static SessionView empty()
		{
			return new SessionView(false, Collections.emptyList(), 0, 0, 0, 0, 0);
		}

		boolean isInitialized()
		{
			return initialized;
		}

		List<SkillView> getSkills()
		{
			return skills;
		}

		double getEhpGained()
		{
			return ehpGained;
		}

		double getEhpPerHour()
		{
			return ehpPerHour;
		}

		int getXpGained()
		{
			return xpGained;
		}

		double getXpPerHour()
		{
			return xpPerHour;
		}

		long getActiveMillis()
		{
			return activeMillis;
		}
	}

	static final class SkillView
	{
		private final Skill skill;
		private final int currentXp;
		private final int xpGained;
		private final double ehpGained;
		private final double ehpPerHour;
		private final double ehpLeft;
		private final double xpPerHour;
		private final long activeMillis;
		private final boolean active;
		private final EhpSkillGoal goal;

		private SkillView(Skill skill, int currentXp, int xpGained, double ehpGained,
			double ehpPerHour, double ehpLeft, double xpPerHour, long activeMillis,
			boolean active, EhpSkillGoal goal)
		{
			this.skill = skill;
			this.currentXp = currentXp;
			this.xpGained = xpGained;
			this.ehpGained = ehpGained;
			this.ehpPerHour = ehpPerHour;
			this.ehpLeft = ehpLeft;
			this.xpPerHour = xpPerHour;
			this.activeMillis = activeMillis;
			this.active = active;
			this.goal = goal;
		}

		Skill getSkill()
		{
			return skill;
		}

		int getCurrentXp()
		{
			return currentXp;
		}

		int getXpGained()
		{
			return xpGained;
		}

		double getEhpGained()
		{
			return ehpGained;
		}

		double getEhpPerHour()
		{
			return ehpPerHour;
		}

		double getEhpLeft()
		{
			return ehpLeft;
		}

		double getXpPerHour()
		{
			return xpPerHour;
		}

		long getActiveMillis()
		{
			return activeMillis;
		}

		boolean isActive()
		{
			return active;
		}

		EhpSkillGoal getGoal()
		{
			return goal;
		}
	}
}
