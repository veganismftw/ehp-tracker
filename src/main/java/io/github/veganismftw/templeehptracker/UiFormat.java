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

	static String duration(long millis)
	{
		Duration duration = Duration.ofMillis(Math.max(0, millis));
		long hours = duration.toHours();
		long minutes = duration.minusHours(hours).toMinutes();
		long seconds = duration.minusHours(hours).minusMinutes(minutes).getSeconds();
		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}
}
