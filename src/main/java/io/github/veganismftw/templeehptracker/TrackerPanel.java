package io.github.veganismftw.templeehptracker;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import net.runelite.api.Skill;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;

final class TrackerPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private static final String HTML_LABEL =
		"<html><body style='color:%s'>%s: <span style='color:white'>%s</span></body></html>";
	private final TempleEhpConfig config;
	private final JLabel status = new JLabel("Log in to begin", JLabel.CENTER);
	private final JLabel ehpGained = new JLabel();
	private final JLabel ehpPerHour = new JLabel();
	private final JLabel xpGained = new JLabel();
	private final JLabel xpPerHour = new JLabel();
	private final JLabel activeTime = new JLabel();
	private final JPanel overallXpRows = new JPanel();
	private final JPanel skillList = new JPanel();
	private final Map<Skill, SkillTrackerCard> cards = new EnumMap<>(Skill.class);

	TrackerPanel(TempleEhpPlugin plugin, TempleEhpConfig config, SkillIconManager iconManager)
	{
		this.config = config;
		setLayout(new BorderLayout(0, 3));
		setOpaque(false);

		JPanel summary = new JPanel(new BorderLayout(0, 4));
		summary.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		summary.setBorder(new EmptyBorder(8, 10, 8, 10));
		status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		status.setFont(FontManager.getRunescapeSmallFont());
		summary.add(status, BorderLayout.NORTH);

		JLabel overallIcon = new JLabel(new ImageIcon(
			ImageUtil.loadImageResource(getClass(), "/temple-ehp-icon.png")));
		overallIcon.setPreferredSize(new Dimension(55, 42));
		summary.add(overallIcon, BorderLayout.WEST);

		JPanel metrics = new JPanel();
		metrics.setLayout(new BoxLayout(metrics, BoxLayout.Y_AXIS));
		metrics.setOpaque(false);
		setSmallFont(ehpGained);
		setSmallFont(ehpPerHour);
		setSmallFont(xpGained);
		setSmallFont(xpPerHour);
		setSmallFont(activeTime);
		metrics.add(ehpGained);
		metrics.add(ehpPerHour);
		overallXpRows.setLayout(new BoxLayout(overallXpRows, BoxLayout.Y_AXIS));
		overallXpRows.setOpaque(false);
		overallXpRows.add(xpGained);
		overallXpRows.add(xpPerHour);
		metrics.add(overallXpRows);
		metrics.add(activeTime);
		summary.add(metrics, BorderLayout.CENTER);

		JPopupMenu summaryMenu = new JPopupMenu();
		summaryMenu.setBorder(new EmptyBorder(5, 5, 5, 5));
		JMenuItem reset = new JMenuItem("Reset session");
		reset.addActionListener(event -> plugin.resetSession());
		summaryMenu.add(reset);
		installPopupMenu(summary, summaryMenu);
		add(summary, BorderLayout.NORTH);

		skillList.setLayout(new BoxLayout(skillList, BoxLayout.Y_AXIS));
		skillList.setOpaque(false);
		for (Skill skill : Skill.values())
		{
			cards.put(skill, new SkillTrackerCard(skill, iconManager, plugin));
		}
		JScrollPane scrollPane = new JScrollPane(skillList);
		scrollPane.setBorder(null);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		add(scrollPane, BorderLayout.CENTER);
	}

	void update(EhpSession.SessionView view, String modeLabel)
	{
		status.setText(view.isInitialized() ? modeLabel : "Log in to begin");
		ehpGained.setText(htmlLabel("EHP gained", UiFormat.ehp(view.getEhpGained())));
		ehpPerHour.setText(htmlLabel("EHP/h", UiFormat.ehpRate(view.getEhpPerHour())));
		xpGained.setText(htmlLabel("XP gained", UiFormat.integer(view.getXpGained())));
		xpPerHour.setText(htmlLabel("XP/h", UiFormat.integer(view.getXpPerHour())));
		activeTime.setText(htmlLabel("Active time", UiFormat.duration(view.getActiveMillis())));
		overallXpRows.setVisible(config.displayMode() == DisplayMode.XP_AND_EHP);

		skillList.removeAll();
		for (EhpSession.SkillView skillView : view.getSkills())
		{
			if (!config.showInactiveSkills() && skillView.getXpGained() == 0)
			{
				continue;
			}
			SkillTrackerCard card = cards.get(skillView.getSkill());
			card.update(skillView, config.displayMode(), config.showSidebarActiveTime());
			card.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
			skillList.add(card);
		}
		skillList.revalidate();
		skillList.repaint();
	}

	private static void setSmallFont(JLabel label)
	{
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
	}

	private static String htmlLabel(String key, String value)
	{
		return String.format(HTML_LABEL, ColorUtil.toHexColor(ColorScheme.LIGHT_GRAY_COLOR), key, value);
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
}
