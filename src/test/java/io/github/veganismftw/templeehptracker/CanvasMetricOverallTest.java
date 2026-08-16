package io.github.veganismftw.templeehptracker;

import java.lang.reflect.Constructor;
import java.util.Collections;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CanvasMetricOverallTest
{
	@Test
	public void overallMetricsUseCumulativeSessionValues() throws Exception
	{
		EhpSession.SessionView view = sessionView();
		assertEquals("0.25", CanvasMetric.EHP_GAINED.format(view));
		assertEquals("0.50", CanvasMetric.EHP_PER_HOUR.format(view));
		assertEquals("0.00", CanvasMetric.EHP_LEFT.format(view));
		assertEquals("1,000", CanvasMetric.XP_GAINED.format(view));
		assertEquals("2,000", CanvasMetric.XP_PER_HOUR.format(view));
		assertEquals("0", CanvasMetric.XP_LEFT.format(view));
	}

	@Test
	public void emptyOverallProgressIsSafe() throws Exception
	{
		OverallCanvasProgress progress = OverallCanvasProgress.from(sessionView());
		assertEquals(0, progress.getTotalLevel());
		assertEquals(0, progress.getMaximumTotalLevel());
		assertEquals(0, progress.getProgress(), 0);
	}

	private static EhpSession.SessionView sessionView() throws Exception
	{
		Constructor<EhpSession.SessionView> constructor = EhpSession.SessionView.class
			.getDeclaredConstructor(boolean.class, java.util.List.class, double.class,
				double.class, int.class, double.class, long.class);
		constructor.setAccessible(true);
		return constructor.newInstance(
			true, Collections.emptyList(), 0.25, 0.50, 1_000, 2_000D, 60_000L);
	}
}
