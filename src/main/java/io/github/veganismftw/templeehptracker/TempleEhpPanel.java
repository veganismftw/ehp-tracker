package io.github.veganismftw.templeehptracker;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

final class TempleEhpPanel extends PluginPanel
{
	private static final long serialVersionUID = 1L;
	private static final String TRACKER = "tracker";
	private static final String RATES = "rates";
	private final CardLayout cardLayout = new CardLayout();
	private final JPanel cards = new JPanel(cardLayout);
	private final TempleEhpConfig config;
	private final TrackerPanel trackerPanel;
	private final RatesPanel ratesPanel;

	TempleEhpPanel(TempleEhpPlugin plugin, TempleEhpConfig config, TempleRateRepository repository,
		EhpSession session, EhpCalculator calculator, CustomRateStore customRateStore,
		SkillIconManager iconManager)
	{
		super(false);
		this.config = config;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel tabs = new JPanel(new GridLayout(1, 2, 4, 0));
		JButton tracker = new JButton("Tracker");
		JButton rates = new JButton("Rates");
		tracker.addActionListener(event -> cardLayout.show(cards, TRACKER));
		rates.addActionListener(event -> cardLayout.show(cards, RATES));
		tabs.add(tracker);
		tabs.add(rates);
		add(tabs, BorderLayout.NORTH);

		trackerPanel = new TrackerPanel(plugin, config, iconManager);
		ratesPanel = new RatesPanel(repository, session, calculator, customRateStore,
			iconManager, plugin::setGameMode, plugin::settingsChanged);
		cards.setOpaque(false);
		cards.add(trackerPanel, TRACKER);
		cards.add(ratesPanel, RATES);
		add(cards, BorderLayout.CENTER);
	}

	void refresh(EhpSession.SessionView view, TempleGameMode mode, String modeLabel,
		LifetimeEhpCalculator.LifetimeView lifetimeView)
	{
		trackerPanel.update(view, modeLabel, lifetimeView);
		ratesPanel.refresh(mode, config.gameMode());
	}

	void invalidateRates()
	{
		ratesPanel.invalidateRates();
	}
}
