package io.github.veganismftw.templeehptracker;

import net.runelite.client.events.ConfigChanged;

final class CanvasOverlaySettings
{
	private volatile CanvasMetric primary = CanvasMetric.EHP_GAINED;
	private volatile CanvasSecondaryMetric secondary = CanvasSecondaryMetric.EHP_PER_HOUR;
	private volatile boolean showIcon = true;
	private volatile boolean showProgress = true;
	private volatile boolean showActiveTime = true;

	void load(TempleEhpConfig config)
	{
		primary = config.canvasPrimaryMetric();
		secondary = config.canvasSecondaryMeasurement();
		showIcon = config.showCanvasSkillIcon();
		showProgress = config.showCanvasProgressBar();
		showActiveTime = config.showCanvasActiveTime();
	}

	boolean apply(ConfigChanged event)
	{
		String value = event.getNewValue();
		try
		{
			switch (event.getKey())
			{
				case TempleEhpConfig.CANVAS_PRIMARY_KEY:
					primary = value == null ? CanvasMetric.EHP_GAINED : CanvasMetric.valueOf(value);
					return true;
				case TempleEhpConfig.CANVAS_SECONDARY_KEY:
					secondary = value == null
						? CanvasSecondaryMetric.EHP_PER_HOUR
						: CanvasSecondaryMetric.valueOf(value);
					return true;
				case TempleEhpConfig.CANVAS_ICON_KEY:
					showIcon = value == null || Boolean.parseBoolean(value);
					return true;
				case TempleEhpConfig.CANVAS_PROGRESS_KEY:
					showProgress = value == null || Boolean.parseBoolean(value);
					return true;
				case TempleEhpConfig.CANVAS_ACTIVE_TIME_KEY:
					showActiveTime = value == null || Boolean.parseBoolean(value);
					return true;
				default:
					return false;
			}
		}
		catch (IllegalArgumentException ignored)
		{
			return false;
		}
	}

	CanvasMetric getPrimary()
	{
		return primary;
	}

	CanvasSecondaryMetric getSecondary()
	{
		return secondary;
	}

	boolean isShowIcon()
	{
		return showIcon;
	}

	boolean isShowProgress()
	{
		return showProgress;
	}

	boolean isShowActiveTime()
	{
		return showActiveTime;
	}
}
