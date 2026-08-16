package io.github.veganismftw.templeehptracker;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

final class CanvasOverlayLayout
{
	static final int PROGRESS_BAR_MINIMUM_WIDTH = 96;
	private static final int MINIMUM_STATS_WIDTH = 64;
	private static final int COLUMN_GAP = 8;
	private static final int ICON_GAP = 4;
	private static final int HORIZONTAL_BORDERS = 10;

	private CanvasOverlayLayout()
	{
	}

	static int preferredWidth(Graphics2D graphics, int iconWidth, int minimumStatsWidth,
		String... labelValuePairs)
	{
		FontMetrics metrics = graphics.getFontMetrics();
		int statsWidth = Math.max(MINIMUM_STATS_WIDTH, minimumStatsWidth);
		for (int i = 0; i + 1 < labelValuePairs.length; i += 2)
		{
			String label = labelValuePairs[i];
			String value = labelValuePairs[i + 1];
			if (label == null || value == null)
			{
				continue;
			}
			statsWidth = Math.max(statsWidth,
				metrics.stringWidth(label + ":") + COLUMN_GAP + metrics.stringWidth(value));
		}
		return HORIZONTAL_BORDERS + statsWidth + (iconWidth > 0 ? iconWidth + ICON_GAP : 0);
	}

	static Dimension resizeUserWidth(Dimension current, int previousLayoutWidth,
		int layoutWidth)
	{
		if (current == null)
		{
			return null;
		}
		int adjustedWidth = current.width + layoutWidth - previousLayoutWidth;
		return new Dimension(Math.max(layoutWidth, adjustedWidth), current.height);
	}
}
