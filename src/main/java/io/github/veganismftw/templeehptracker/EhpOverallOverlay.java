package io.github.veganismftw.templeehptracker;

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
import net.runelite.client.ui.overlay.components.SplitComponent;

final class EhpOverallOverlay extends OverlayPanel
{
	private static final int BORDER_SIZE = 2;
	private static final Rectangle HEADER_BORDER = new Rectangle(2, 1, 4, 0);
	private final TempleEhpPlugin plugin;
	private final TempleEhpConfig config;
	private final BufferedImage icon;
	private final PanelComponent header = new PanelComponent();
	private final PanelComponent stats = new PanelComponent();

	EhpOverallOverlay(TempleEhpPlugin plugin, TempleEhpConfig config, BufferedImage icon)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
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
		stats.getChildren().add(line("EHP gained", UiFormat.ehp(view.getEhpGained())));
		stats.getChildren().add(line("EHP/h", UiFormat.ehp(view.getEhpPerHour())));

		header.getChildren().add(SplitComponent.builder()
			.first(new ImageComponent(icon))
			.second(stats)
			.orientation(ComponentOrientation.HORIZONTAL)
			.gap(new Point(4, 0))
			.build());
		panelComponent.getChildren().add(header);
		if (config.showCanvasActiveTime())
		{
			panelComponent.getChildren().add(line("Active time", UiFormat.duration(view.getActiveMillis())));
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
}
