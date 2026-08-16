package io.github.veganismftw.templeehptracker;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.Duration;

final class UiFormat
{
	private static final DecimalFormat INTEGER = new DecimalFormat("#,##0");
	private static final DecimalFormat EHP = new DecimalFormat("0.00");
	private static final DecimalFormat PERCENT = new DecimalFormat("0.00");

	static
	{
		PERCENT.setRoundingMode(RoundingMode.DOWN);
	}

	private UiFormat()
	{
	}

	static synchronized String integer(double value)
	{
		return INTEGER.format(value);
	}

	static synchronized String ehp(double value)
	{
		return EHP.format(value);
	}

	static synchronized String ehpRate(double value)
	{
		return EHP.format(value);
	}

	static synchronized String percent(double value)
	{
		return PERCENT.format(value) + "%";
	}

	static synchronized String playedTime(int minutes)
	{
		long safeMinutes = Math.max(0, minutes);
		long days = safeMinutes / (24 * 60);
		long hours = (safeMinutes % (24 * 60)) / 60;
		long remainingMinutes = safeMinutes % 60;
		if (days > 0)
		{
			return INTEGER.format(days) + "d " + hours + "h " + String.format("%02dm", remainingMinutes);
		}
		return hours + "h " + String.format("%02dm", remainingMinutes);
	}

	static String timeTillGoal(int xpRemaining, double xpPerHour)
	{
		if (xpRemaining <= 0)
		{
			return "0:00:00";
		}
		if (xpPerHour <= 0 || !Double.isFinite(xpPerHour))
		{
			return "∞";
		}

		double secondsValue = xpRemaining * 3_600D / xpPerHour;
		long totalSeconds = secondsValue >= Long.MAX_VALUE
			? Long.MAX_VALUE
			: Math.max(0, (long) secondsValue);
		long totalHours = totalSeconds / 3_600;
		long minutes = (totalSeconds % 3_600) / 60;
		long seconds = totalSeconds % 60;
		return String.format("%d:%02d:%02d", totalHours, minutes, seconds);
	}

	static String duration(long millis)
	{
		Duration duration = Duration.ofMillis(Math.max(0, millis));
		long hours = duration.toHours();
		long minutes = duration.minusHours(hours).toMinutes();
		long seconds = duration.minusHours(hours).minusMinutes(minutes).getSeconds();
		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}
}
