package io.github.veganismftw.templeehptracker;

final class SkillSession
{
	private int startXp;
	private int currentXp;
	private long accumulatedMillis;
	private long activeSince;
	private long lastGainAt;
	private boolean active;
	private boolean pausedForLogout;

	void initialize(int xp)
	{
		startXp = xp;
		currentXp = xp;
		accumulatedMillis = 0;
		activeSince = 0;
		lastGainAt = 0;
		active = false;
		pausedForLogout = false;
	}

	boolean update(int xp, long now)
	{
		if (xp < currentXp)
		{
			initialize(xp);
			return false;
		}
		if (xp == currentXp)
		{
			return false;
		}

		if (!active)
		{
			active = true;
			activeSince = now;
		}
		lastGainAt = now;
		currentXp = xp;
		return true;
	}

	void reconcile(int xp)
	{
		if (xp < currentXp)
		{
			initialize(xp);
			return;
		}
		int offlineGain = xp - currentXp;
		startXp += offlineGain;
		currentXp = xp;
	}

	void applyIdlePause(long now, long pauseAfterMillis)
	{
		if (pauseAfterMillis < 0 || !active || now - lastGainAt < pauseAfterMillis)
		{
			return;
		}
		long pauseAt = lastGainAt + pauseAfterMillis;
		accumulatedMillis += Math.max(0, pauseAt - activeSince);
		active = false;
	}

	void pauseForLogout(long now, long pauseAfterMillis)
	{
		applyIdlePause(now, pauseAfterMillis);
		if (active)
		{
			accumulatedMillis += Math.max(0, now - activeSince);
			active = false;
			pausedForLogout = true;
		}
	}

	void resumeAfterLogin(long now, long pauseAfterMillis)
	{
		if (!pausedForLogout)
		{
			return;
		}

		pausedForLogout = false;
		if (pauseAfterMillis >= 0 && now - lastGainAt >= pauseAfterMillis)
		{
			return;
		}

		active = true;
		activeSince = now;
	}

	long getActiveMillis(long now, long pauseAfterMillis)
	{
		if (!active)
		{
			return accumulatedMillis;
		}
		long effectiveNow = pauseAfterMillis < 0
			? now
			: Math.min(now, lastGainAt + pauseAfterMillis);
		return accumulatedMillis + Math.max(0, effectiveNow - activeSince);
	}

	int getStartXp()
	{
		return startXp;
	}

	int getCurrentXp()
	{
		return currentXp;
	}

	int getXpGained()
	{
		return Math.max(0, currentXp - startXp);
	}

	boolean isActive()
	{
		return active;
	}
}
