package io.github.veganismftw.templeehptracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import static net.runelite.api.MenuAction.RUNELITE_OVERLAY_CONFIG;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import static net.runelite.client.ui.overlay.OverlayManager.OPTION_CONFIGURE;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.components.ImageComponent;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;
import net.runelite.client.ui.overlay.components.SplitComponent;

final class EhpOverallOverlay extends OverlayPanel
{
	private static final int BORDER_SIZE = 2;
	private static final Rectangle HEADER_BORDER = new Rectangle(2, 1, 4, 0);
	private static final Color OVERALL_PROGRESS_COLOR = new Color(117, 142, 72);
	private final TempleEhpPlugin plugin;
	private final CanvasOverlaySettings settings;
	private final BufferedImage icon;
	private final PanelComponent header = new PanelComponent();
	private final PanelComponent stats = new PanelComponent();
	private int previousLayoutWidth = -1;

	EhpOverallOverlay(TempleEhpPlugin plugin, CanvasOverlaySettings settings, BufferedImage icon)
	{
		super(plugin);
		this.plugin = plugin;
		this.settings = settings;
		this.icon = icon;

		panelComponent.setBorder(new Rectangle(BORDER_SIZE, BORDER_SIZE, BORDER_SIZE, BORDER_SIZE));
		panelComponent.setGap(new Point(0, 2));
		header.setBorder(HEADER_BORDER);
		header.setBackgroundColor(null);
		stats.setBorder(new Rectangle());
		stats.setGap(new Point(0, 0));
		stats.setOrientation(ComponentOrientation.VERTICAL);
		stats.setBackgroundColor(null);
		addMenuEntry(RUNELITE_OVERLAY_CONFIG, OPTION_CONFIGURE, "EHP Tracker total overlay");
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		EhpSession.SessionView view = plugin.getSessionView();
		if (view == null || !view.isInitialized())
		{
			return null;
		}

		graphics.setFont(FontManager.getRunescapeSmallFont());
		header.getChildren().clear();
		stats.getChildren().clear();
		CanvasMetric primary = settings.getPrimary();
		CanvasSecondaryMetric secondarySetting = settings.getSecondary();
		CanvasMetric secondary = secondarySetting == null ? null : secondarySetting.getMetric();
		String primaryValue = primary.format(view);
		String secondaryValue = secondary == null ? null : secondary.format(view);
		String activeTime = UiFormat.duration(view.getActiveMillis());
		stats.getChildren().add(line(primary.getLabel(), primaryValue));
		if (secondary != null)
		{
			stats.getChildren().add(line(secondary.getLabel(), secondaryValue));
		}
		boolean showIcon = settings.isShowIcon();
		int preferredWidth = CanvasOverlayLayout.preferredWidth(
			graphics,
			showIcon ? icon.getWidth() : 0,
			settings.isShowProgress() ? CanvasOverlayLayout.PROGRESS_BAR_MINIMUM_WIDTH : 0,
			primary.getLabel(), primaryValue,
			secondary == null ? null : secondary.getLabel(), secondaryValue,
			settings.isShowActiveTime() ? "Active time" : null,
			settings.isShowActiveTime() ? activeTime : null);
		updatePreferredWidth(preferredWidth);

		if (showIcon)
		{
			header.getChildren().add(SplitComponent.builder()
				.first(new ImageComponent(icon))
				.second(stats)
				.orientation(ComponentOrientation.HORIZONTAL)
				.gap(new Point(4, 0))
				.build());
		}
		else
		{
			header.getChildren().add(stats);
		}
		panelComponent.getChildren().add(header);
		if (settings.isShowProgress())
		{
			OverallCanvasProgress overallProgress = OverallCanvasProgress.from(view);
			ProgressBarComponent progress = new ProgressBarComponent();
			progress.setMinimum(0);
			progress.setMaximum(100);
			progress.setValue(overallProgress.getProgress());
			progress.setLabelDisplayMode(ProgressBarComponent.LabelDisplayMode.TEXT_ONLY);
			progress.setBackgroundColor(new Color(61, 56, 49));
			progress.setForegroundColor(OVERALL_PROGRESS_COLOR);
			progress.setLeftLabel(String.valueOf(overallProgress.getTotalLevel()));
			progress.setCenterLabel(UiFormat.percent(overallProgress.getProgress()));
			progress.setRightLabel(String.valueOf(overallProgress.getMaximumTotalLevel()));
			panelComponent.getChildren().add(progress);
		}
		if (settings.isShowActiveTime())
		{
			panelComponent.getChildren().add(line("Active time", activeTime));
		}
		return super.render(graphics);
	}

	@Override
	public String getName()
	{
		return super.getName() + " Total";
	}

	private static LineComponent line(String label, String value)
	{
		return LineComponent.builder()
			.left(label + ":")
			.right(value)
			.build();
	}

	private void updatePreferredWidth(int width)
	{
		if (previousLayoutWidth >= 0 && previousLayoutWidth != width)
		{
			Dimension resized = CanvasOverlayLayout.resizeUserWidth(
				getPreferredSize(), previousLayoutWidth, width);
			if (resized != null)
			{
				setPreferredSize(resized);
			}
		}
		previousLayoutWidth = width;
		panelComponent.setPreferredSize(new Dimension(width, 0));
	}
}
