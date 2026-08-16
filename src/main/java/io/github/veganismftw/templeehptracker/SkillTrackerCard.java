package io.github.veganismftw.templeehptracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
	private static final EmptyBorder DEFAULT_PROGRESS_BORDER = new EmptyBorder(0, 7, 4, 7);
	private static final EmptyBorder COMPACT_PROGRESS_BORDER = new EmptyBorder(5, 1, 5, 5);
	private final Skill skill;
	private final TempleEhpPlugin plugin;
	private final JPanel container = new JPanel(new BorderLayout());
	private final JPanel headerPanel = new JPanel(new BorderLayout());
	private final JPanel progressWrapper = new JPanel(new BorderLayout());
	private final JLabel compactSkillIcon;
	private final JLabel ehpGained = new JLabel();
	private final JLabel ehpPerHour = new JLabel();
	private final JLabel ehpLeft = new JLabel();
	private final JLabel xpGained = new JLabel();
	private final JLabel xpPerHour = new JLabel();
	private final JLabel activeTime = new JLabel();
	private final JPanel xpRows = new JPanel();
	private final ProgressBar progressBar = new ProgressBar();
	private final JMenuItem canvasItem = new JMenuItem(ADD_TO_CANVAS);
	private boolean showActiveTime;

	SkillTrackerCard(Skill skill, SkillIconManager iconManager, TempleEhpPlugin plugin)
	{
		this.skill = skill;
		this.plugin = plugin;

		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(5, 0, 0, 0));
		setOpaque(false);

		container.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		headerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JLabel headerSkillIcon = skillIcon(iconManager, skill, 55, 45, false);
		headerSkillIcon.setToolTipText(skill.getName());
		headerPanel.add(headerSkillIcon, BorderLayout.WEST);

		JPanel stats = new JPanel();
		stats.setLayout(new javax.swing.BoxLayout(stats, javax.swing.BoxLayout.Y_AXIS));
		stats.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		stats.setBorder(new EmptyBorder(9, 2, 9, 7));
		JPanel ehpRows = new JPanel();
		ehpRows.setLayout(new javax.swing.BoxLayout(ehpRows, javax.swing.BoxLayout.Y_AXIS));
		ehpRows.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		setSmallFont(ehpGained);
		setSmallFont(ehpPerHour);
		setSmallFont(ehpLeft);
		ehpRows.add(ehpGained);
		ehpRows.add(ehpPerHour);
		ehpRows.add(ehpLeft);
		stats.add(ehpRows);

		xpRows.setLayout(new javax.swing.BoxLayout(xpRows, javax.swing.BoxLayout.Y_AXIS));
		xpRows.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		setSmallFont(xpGained);
		setSmallFont(xpPerHour);
		xpRows.add(xpGained);
		xpRows.add(xpPerHour);
		stats.add(xpRows);
		headerPanel.add(stats, BorderLayout.CENTER);

		JPanel footer = new JPanel();
		footer.setLayout(new javax.swing.BoxLayout(footer, javax.swing.BoxLayout.Y_AXIS));
		footer.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		progressWrapper.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		progressWrapper.setBorder(DEFAULT_PROGRESS_BORDER);
		progressBar.setMaximumValue(100);
		progressBar.setBackground(new Color(61, 56, 49));
		progressBar.setForeground(SkillColor.find(skill).getColor());
		compactSkillIcon = skillIcon(iconManager, skill, 25, 16, true);
		compactSkillIcon.setVisible(false);
		progressWrapper.add(compactSkillIcon, BorderLayout.WEST);
		progressWrapper.add(progressBar, BorderLayout.CENTER);
		footer.add(progressWrapper);

		setSmallFont(activeTime);
		activeTime.setBorder(new EmptyBorder(0, 7, 7, 7));
		activeTime.setAlignmentX(Component.LEFT_ALIGNMENT);
		footer.add(activeTime);

		container.add(headerPanel, BorderLayout.NORTH);
		container.add(footer, BorderLayout.SOUTH);
		add(container, BorderLayout.NORTH);

		JPopupMenu popupMenu = createPopupMenu();
		installPopupMenu(container, popupMenu);
		MouseAdapter compactToggle = new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent event)
			{
				if (event.getButton() == MouseEvent.BUTTON1)
				{
					setCompactView(headerPanel.isVisible());
				}
			}
		};
		installClickToggle(container, compactToggle);
	}

	void update(EhpSession.SkillView view, DisplayMode displayMode, boolean showActiveTime)
	{
		this.showActiveTime = showActiveTime;
		ehpGained.setText(htmlLabel("EHP gained", UiFormat.ehp(view.getEhpGained())));
		ehpPerHour.setText(htmlLabel("EHP/h", UiFormat.ehpRate(view.getEhpPerHour())));
		ehpLeft.setText(htmlLabel("EHP left", UiFormat.ehp(view.getEhpLeft())));
		xpGained.setText(htmlLabel("XP gained", UiFormat.integer(view.getXpGained())));
		xpPerHour.setText(htmlLabel("XP/h", UiFormat.integer(view.getXpPerHour())));
		xpRows.setVisible(displayMode == DisplayMode.XP_AND_EHP);
		activeTime.setText(htmlLabel("Active time", UiFormat.duration(view.getActiveMillis())));
		activeTime.setVisible(showActiveTime && headerPanel.isVisible());

		EhpSkillGoal goal = view.getGoal();
		progressBar.setValue((int) goal.getProgress());
		progressBar.setCenterLabel(UiFormat.percent(goal.getProgress()));
		progressBar.setLeftLabel("Lvl. " + goal.getStartLevel());
		progressBar.setRightLabel(goal.isMaxGoal() ? "200M" : "Lvl. " + goal.getEndLevel());
		int xpRemaining = Math.max(0, goal.getEndXp() - view.getCurrentXp());
		String goalTooltip = UiFormat.timeTillGoal(xpRemaining, view.getXpPerHour())
			+ (goal.isMaxGoal() ? " till 200M" : " till goal");
		setToolTipRecursively(container, goalTooltip);
		revalidate();
	}

	private void setCompactView(boolean compact)
	{
		headerPanel.setVisible(!compact);
		compactSkillIcon.setVisible(compact);
		progressWrapper.setBorder(compact ? COMPACT_PROGRESS_BORDER : DEFAULT_PROGRESS_BORDER);
		activeTime.setVisible(showActiveTime && !compact);
		revalidate();
		setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
		Container parent = getParent();
		if (parent != null)
		{
			parent.revalidate();
			parent.repaint();
		}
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

	private static void installClickToggle(Component component, MouseAdapter listener)
	{
		component.addMouseListener(listener);
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				installClickToggle(child, listener);
			}
		}
	}

	static void setToolTipRecursively(Component component, String toolTip)
	{
		if (component instanceof JComponent)
		{
			((JComponent) component).setToolTipText(toolTip);
		}
		if (component instanceof Container)
		{
			for (Component child : ((Container) component).getComponents())
			{
				setToolTipRecursively(child, toolTip);
			}
		}
	}

	private static JLabel skillIcon(SkillIconManager iconManager, Skill skill,
		int width, int height, boolean small)
	{
		JLabel icon = new JLabel(new ImageIcon(iconManager.getSkillImage(skill, small)));
		icon.setPreferredSize(new Dimension(width, height));
		icon.setHorizontalAlignment(SwingConstants.CENTER);
		icon.setVerticalAlignment(SwingConstants.CENTER);
		return icon;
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
