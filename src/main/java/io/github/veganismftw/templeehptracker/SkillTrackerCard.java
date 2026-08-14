package io.github.veganismftw.templeehptracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import net.runelite.api.Skill;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.SkillColor;
import net.runelite.client.ui.components.ProgressBar;
import net.runelite.client.util.ColorUtil;

final class SkillTrackerCard extends JPanel
{
	private static final long serialVersionUID = 1L;
	private static final String ADD_TO_CANVAS = "Add EHP to canvas";
	private static final String REMOVE_FROM_CANVAS = "Remove EHP from canvas";
	private static final String HTML_LABEL =
		"<html><body style='color:%s'>%s: <span style='color:white'>%s</span></body></html>";
	private final Skill skill;
	private final TempleEhpPlugin plugin;
	private final JLabel ehpGained = new JLabel();
	private final JLabel ehpPerHour = new JLabel();
	private final JLabel ehpLeft = new JLabel();
	private final JLabel xpGained = new JLabel();
	private final JLabel xpPerHour = new JLabel();
	private final JLabel activeTime = new JLabel();
	private final JPanel xpRows = new JPanel(new DynamicGridLayout(2, 2));
	private final ProgressBar progressBar = new ProgressBar();
	private final JMenuItem canvasItem = new JMenuItem(ADD_TO_CANVAS);

	SkillTrackerCard(Skill skill, SkillIconManager iconManager, TempleEhpPlugin plugin)
	{
		this.skill = skill;
		this.plugin = plugin;

		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(5, 0, 0, 0));
		setOpaque(false);

		JPanel container = new JPanel(new BorderLayout());
		container.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JLabel skillIcon = new JLabel(new ImageIcon(iconManager.getSkillImage(skill, false)));
		skillIcon.setPreferredSize(new Dimension(55, 45));
		skillIcon.setHorizontalAlignment(SwingConstants.CENTER);
		skillIcon.setVerticalAlignment(SwingConstants.CENTER);
		skillIcon.setToolTipText(skill.getName());
		header.add(skillIcon, BorderLayout.WEST);

		JPanel stats = new JPanel();
		stats.setLayout(new javax.swing.BoxLayout(stats, javax.swing.BoxLayout.Y_AXIS));
		stats.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		stats.setBorder(new EmptyBorder(9, 2, 9, 7));
		JPanel ehpRows = new JPanel(new DynamicGridLayout(2, 2));
		ehpRows.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		setSmallFont(ehpGained);
		setSmallFont(ehpPerHour);
		setSmallFont(ehpLeft);
		ehpRows.add(ehpGained);
		ehpRows.add(ehpLeft);
		ehpRows.add(ehpPerHour);
		ehpRows.add(new JLabel());
		stats.add(ehpRows);

		xpRows.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		setSmallFont(xpGained);
		setSmallFont(xpPerHour);
		xpRows.add(xpGained);
		xpRows.add(new JLabel());
		xpRows.add(xpPerHour);
		xpRows.add(new JLabel());
		stats.add(xpRows);
		header.add(stats, BorderLayout.CENTER);

		JPanel footer = new JPanel();
		footer.setLayout(new javax.swing.BoxLayout(footer, javax.swing.BoxLayout.Y_AXIS));
		footer.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JPanel progressWrapper = new JPanel(new BorderLayout());
		progressWrapper.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		progressWrapper.setBorder(new EmptyBorder(0, 7, 4, 7));
		progressBar.setMaximumValue(100);
		progressBar.setBackground(new Color(61, 56, 49));
		progressBar.setForeground(SkillColor.find(skill).getColor());
		progressWrapper.add(progressBar, BorderLayout.CENTER);
		footer.add(progressWrapper);

		setSmallFont(activeTime);
		activeTime.setBorder(new EmptyBorder(0, 7, 7, 7));
		activeTime.setAlignmentX(Component.LEFT_ALIGNMENT);
		footer.add(activeTime);

		container.add(header, BorderLayout.NORTH);
		container.add(footer, BorderLayout.SOUTH);
		add(container, BorderLayout.NORTH);

		JPopupMenu popupMenu = createPopupMenu();
		installPopupMenu(container, popupMenu);
	}

	void update(EhpSession.SkillView view, DisplayMode displayMode, boolean showActiveTime)
	{
		ehpGained.setText(htmlLabel("EHP gained", UiFormat.ehp(view.getEhpGained())));
		ehpPerHour.setText(htmlLabel("EHP/h", UiFormat.ehpRate(view.getEhpPerHour())));
		ehpLeft.setText(htmlLabel("EHP left", UiFormat.ehp(view.getEhpLeft())));
		xpGained.setText(htmlLabel("XP gained", UiFormat.integer(view.getXpGained())));
		xpPerHour.setText(htmlLabel("XP/h", UiFormat.integer(view.getXpPerHour())));
		xpRows.setVisible(displayMode == DisplayMode.XP_AND_EHP);
		activeTime.setText(htmlLabel("Active time", UiFormat.duration(view.getActiveMillis())));
		activeTime.setVisible(showActiveTime);

		EhpSkillGoal goal = view.getGoal();
		progressBar.setValue((int) goal.getProgress());
		progressBar.setCenterLabel(UiFormat.percent(goal.getProgress()));
		progressBar.setLeftLabel("Lvl. " + goal.getStartLevel());
		progressBar.setRightLabel(goal.isMaxGoal() ? "200M" : "Lvl. " + goal.getEndLevel());
		progressBar.setToolTipText("EHP left to "
			+ (goal.isMaxGoal() ? "200M" : "level " + goal.getEndLevel())
			+ ": " + UiFormat.ehp(view.getEhpLeft()));
		revalidate();
	}

	private JPopupMenu createPopupMenu()
	{
		JPopupMenu popupMenu = new JPopupMenu();
		popupMenu.setBorder(new EmptyBorder(5, 5, 5, 5));
		popupMenu.add(canvasItem);
		popupMenu.addPopupMenuListener(new PopupMenuListener()
		{
			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent event)
			{
				canvasItem.setText(plugin.hasOverlay(skill) ? REMOVE_FROM_CANVAS : ADD_TO_CANVAS);
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent event)
			{
			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent event)
			{
			}
		});
		canvasItem.addActionListener(event ->
		{
			if (plugin.hasOverlay(skill))
			{
				plugin.removeOverlay(skill);
			}
			else
			{
				plugin.addOverlay(skill);
			}
		});
		return popupMenu;
	}

	private static void installPopupMenu(Component component, JPopupMenu popupMenu)
	{
		if (component instanceof JComponent)
		{
			((JComponent) component).setComponentPopupMenu(popupMenu);
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				installPopupMenu(child, popupMenu);
			}
		}
	}

	private static void setSmallFont(JLabel label)
	{
		label.setFont(FontManager.getRunescapeSmallFont());
	}

	private static String htmlLabel(String key, String value)
	{
		return String.format(HTML_LABEL, ColorUtil.toHexColor(ColorScheme.LIGHT_GRAY_COLOR), key, value);
	}
}
