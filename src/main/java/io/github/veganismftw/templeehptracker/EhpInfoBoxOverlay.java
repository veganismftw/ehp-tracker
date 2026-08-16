package io.github.veganismftw.templeehptracker;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import net.runelite.api.Skill;
import static net.runelite.api.MenuAction.RUNELITE_OVERLAY_CONFIG;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.SkillColor;
import net.runelite.client.ui.overlay.OverlayPanel;
import static net.runelite.client.ui.overlay.OverlayManager.OPTION_CONFIGURE;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.components.ImageComponent;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;
import net.runelite.client.ui.overlay.components.SplitComponent;

final class EhpInfoBoxOverlay extends OverlayPanel
{
	private static final int BORDER_SIZE = 2;
	private static final Rectangle HEADER_BORDER = new Rectangle(2, 1, 4, 0);
	private final TempleEhpPlugin plugin;
	private final CanvasOverlaySettings settings;
	private final Skill skill;
	private final BufferedImage icon;
	private final PanelComponent header = new PanelComponent();
	private final PanelComponent stats = new PanelComponent();
	private int previousLayoutWidth = -1;

	EhpInfoBoxOverlay(TempleEhpPlugin plugin, CanvasOverlaySettings settings,
		Skill skill, BufferedImage icon)
	{
		super(plugin);
		this.plugin = plugin;
		this.settings = settings;
		this.skill = skill;
		this.icon = icon;

		panelComponent.setBorder(new Rectangle(BORDER_SIZE, BORDER_SIZE, BORDER_SIZE, BORDER_SIZE));
		panelComponent.setGap(new Point(0, 2));
		header.setBorder(HEADER_BORDER);
		header.setBackgroundColor(null);
		stats.setBorder(new Rectangle());
		stats.setGap(new Point(0, 0));
		stats.setOrientation(ComponentOrientation.VERTICAL);
		stats.setBackgroundColor(null);
		addMenuEntry(RUNELITE_OVERLAY_CONFIG, OPTION_CONFIGURE, "EHP Tracker overlay");
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		EhpSession.SkillView view = plugin.getSkillView(skill);
		if (view == null)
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
		stats.getChildren().add(line(primary.getLabel(), primaryValue));
		if (secondary != null)
		{
			stats.getChildren().add(line(secondary.getLabel(), secondaryValue));
		}

		boolean showIcon = settings.isShowIcon();
		int minimumStatsWidth = settings.isShowProgress()
			? CanvasOverlayLayout.PROGRESS_BAR_MINIMUM_WIDTH : 0;
		int preferredWidth = CanvasOverlayLayout.preferredWidth(
			graphics,
			showIcon ? icon.getWidth() : 0,
			minimumStatsWidth,
			primary.getLabel(), primaryValue,
			secondary == null ? null : secondary.getLabel(), secondaryValue,
			settings.isShowActiveTime() ? "Active time" : null,
			settings.isShowActiveTime() ? UiFormat.duration(view.getActiveMillis()) : null);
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
			EhpSkillGoal goal = view.getGoal();
			ProgressBarComponent progress = new ProgressBarComponent();
			progress.setMinimum(0);
			progress.setMaximum(100);
			progress.setValue(goal.getProgress());
			// Avoid prepending RuneLite's built-in one-decimal percentage to our label.
			progress.setLabelDisplayMode(ProgressBarComponent.LabelDisplayMode.TEXT_ONLY);
			progress.setBackgroundColor(new Color(61, 56, 49));
			progress.setForegroundColor(SkillColor.find(skill).getColor());
			progress.setLeftLabel(String.valueOf(goal.getStartLevel()));
			progress.setCenterLabel(UiFormat.percent(goal.getProgress()));
			progress.setRightLabel(goal.isMaxGoal() ? "200M" : String.valueOf(goal.getEndLevel()));
			panelComponent.getChildren().add(progress);
		}
		if (settings.isShowActiveTime())
		{
			panelComponent.getChildren().add(line("Active time", UiFormat.duration(view.getActiveMillis())));
		}
		return super.render(graphics);
	}

	Skill getSkill()
	{
		return skill;
	}

	@Override
	public String getName()
	{
		return super.getName() + " " + skill.getName();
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
