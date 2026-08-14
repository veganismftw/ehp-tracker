package io.github.veganismftw.templeehptracker;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.text.NumberFormatter;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.ui.ColorScheme;

final class RatesPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private static final int GAP = 8;
	private final TempleRateRepository repository;
	private final EhpSession session;
	private final EhpCalculator calculator;
	private final CustomRateStore customRateStore;
	private final Runnable onRateChanged;
	private final Consumer<GameModeSetting> onGameModeChanged;
	private final JLabel source = new JLabel();
	private final JComboBox<GameModeSetting> gameMode = new JComboBox<>(GameModeSetting.values());
	private final JComboBox<Skill> skill = new JComboBox<>(Skill.values());
	private final JLabel currentLevel = new JLabel();
	private final JTextField defaultRate = new JTextField();
	private final JLabel method = new JLabel();
	private final JFormattedTextField customRate;
	private final JLabel customStatus = new JLabel();
	private final Border customRateBorder;
	private TempleGameMode effectiveMode = TempleGameMode.MAIN;
	private TempleGameMode renderedMode;
	private Skill renderedSkill;
	private int renderedXp = -1;
	private double renderedCustomRate = -1;
	private boolean invalidated = true;
	private boolean refreshing;

	RatesPanel(TempleRateRepository repository, EhpSession session, EhpCalculator calculator,
		CustomRateStore customRateStore, SkillIconManager iconManager,
		Consumer<GameModeSetting> onGameModeChanged, Runnable onRateChanged)
	{
		this.repository = repository;
		this.session = session;
		this.calculator = calculator;
		this.customRateStore = customRateStore;
		this.onGameModeChanged = onGameModeChanged;
		this.onRateChanged = onRateChanged;

		setLayout(new BorderLayout());
		setOpaque(false);

		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setOpaque(false);
		content.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 2));

		addField(content, "Game mode", gameMode);
		source.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		source.setBorder(BorderFactory.createEmptyBorder(1, 1, 5, 1));
		content.add(fullWidth(source));
		content.add(Box.createRigidArea(new Dimension(0, GAP)));

		skill.setRenderer(new SkillRenderer(iconManager));
		skill.setMaximumRowCount(12);
		addField(content, "Skill", skill);
		currentLevel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		currentLevel.setBorder(BorderFactory.createEmptyBorder(1, 1, 5, 1));
		content.add(fullWidth(currentLevel));
		content.add(Box.createRigidArea(new Dimension(0, GAP)));

		defaultRate.setEditable(false);
		defaultRate.setFocusable(false);
		defaultRate.setHorizontalAlignment(SwingConstants.RIGHT);
		defaultRate.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		addField(content, "Default TempleOSRS XP/h", defaultRate);

		JLabel methodHeading = new JLabel("TempleOSRS method");
		methodHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
		content.add(methodHeading);
		method.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		method.setBorder(BorderFactory.createEmptyBorder(3, 1, 8, 1));
		content.add(fullWidth(method));

		NumberFormat numberFormat = NumberFormat.getIntegerInstance();
		NumberFormatter formatter = new NumberFormatter(numberFormat);
		formatter.setValueClass(Long.class);
		formatter.setMinimum(1L);
		formatter.setMaximum(2_000_000_000L);
		formatter.setAllowsInvalid(true);
		formatter.setCommitsOnValidEdit(false);
		customRate = new JFormattedTextField(formatter);
		customRate.setHorizontalAlignment(SwingConstants.RIGHT);
		customRateBorder = customRate.getBorder();
		addField(content, "Custom XP/h", customRate);

		customStatus.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		customStatus.setBorder(BorderFactory.createEmptyBorder(1, 1, 3, 1));
		content.add(fullWidth(customStatus));

		JButton reset = new JButton("Use TempleOSRS rate");
		reset.setAlignmentX(Component.LEFT_ALIGNMENT);
		reset.addActionListener(event -> resetCustomRate());
		content.add(reset);

		JScrollPane scroll = new JScrollPane(content);
		scroll.setBorder(null);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);

		gameMode.addActionListener(event ->
		{
			if (!refreshing)
			{
				onGameModeChanged.accept((GameModeSetting) gameMode.getSelectedItem());
			}
		});
		skill.addActionListener(event ->
		{
			if (!refreshing)
			{
				invalidated = true;
				refreshSelectedSkill();
			}
		});
		customRate.addActionListener(event -> saveCustomRate());
		customRate.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent event)
			{
				saveCustomRate();
			}
		});
	}

	void refresh(TempleGameMode mode, GameModeSetting configuredMode)
	{
		if (effectiveMode != mode)
		{
			invalidated = true;
		}
		effectiveMode = mode;
		refreshing = true;
		if (gameMode.getSelectedItem() != configuredMode)
		{
			gameMode.setSelectedItem(configuredMode);
		}
		refreshing = false;

		String selection = configuredMode == GameModeSetting.AUTO
			? "Auto-detected: " + mode
			: "Using TempleOSRS: " + mode;
		source.setText("<html>" + selection + "<br>Rates updated "
			+ repository.getLastUpdated(mode) + "</html>");
		limitHeight(source);
		refreshSelectedSkill();
	}

	void invalidateRates()
	{
		invalidated = true;
		refreshSelectedSkill();
	}

	private void refreshSelectedSkill()
	{
		Skill selectedSkill = (Skill) skill.getSelectedItem();
		if (selectedSkill == null)
		{
			return;
		}

		int xp = Math.max(0, session.getCurrentXp(selectedSkill));
		boolean lookupChanged = invalidated || selectedSkill != renderedSkill
			|| effectiveMode != renderedMode || xp != renderedXp;
		if (lookupChanged)
		{
			int level = Experience.getLevelForXp(xp);
			EhpCalculator.RateView temple = calculator.getRateAt(effectiveMode, selectedSkill, xp, 0);
			currentLevel.setText("Current: level " + level + " (" + UiFormat.integer(xp) + " XP)");

			String methodText = temple.getMethod();
			if (methodText == null || methodText.isEmpty())
			{
				methodText = "No method description published";
			}
			if (temple.getRate() > 0)
			{
				defaultRate.setText(UiFormat.integer(temple.getRate()));
				if (!temple.isDirect())
				{
					methodText += " TempleOSRS marks this as bonus or zero-time XP.";
				}
			}
			else
			{
				defaultRate.setText("Not published");
			}
			defaultRate.setToolTipText(methodText);
			method.setText(toHtml(methodText));
			method.setToolTipText(methodText);
			limitHeight(currentLevel);
			limitHeight(method);
		}

		double storedRate = customRateStore.getActiveRate(selectedSkill);
		boolean customChanged = invalidated || selectedSkill != renderedSkill
			|| Double.compare(storedRate, renderedCustomRate) != 0;
		if (customChanged && !customRate.hasFocus())
		{
			refreshing = true;
			customRate.setValue(storedRate > 0 ? Math.round(storedRate) : null);
			customRate.setBorder(customRateBorder);
			customStatus.setText(storedRate > 0
				? "Custom rate active for " + selectedSkill.getName()
				: "Leave blank to use the TempleOSRS rate");
			limitHeight(customStatus);
			refreshing = false;
		}

		renderedSkill = selectedSkill;
		renderedMode = effectiveMode;
		renderedXp = xp;
		renderedCustomRate = storedRate;
		invalidated = false;
		revalidate();
		repaint();
	}

	private void saveCustomRate()
	{
		if (refreshing)
		{
			return;
		}
		Skill selectedSkill = (Skill) skill.getSelectedItem();
		if (selectedSkill == null)
		{
			return;
		}

		String text = customRate.getText().trim();
		if (text.isEmpty())
		{
			customRateStore.reset(selectedSkill);
			onRateChanged.run();
			refreshSelectedSkill();
			return;
		}

		try
		{
			customRate.commitEdit();
			Object value = customRate.getValue();
			double rate = value instanceof Number ? ((Number) value).doubleValue() : 0;
			if (rate <= 0)
			{
				throw new ParseException("Rate must be positive", 0);
			}
			customRateStore.setRate(selectedSkill, rate);
			customRateStore.setEnabled(selectedSkill, true);
			customRate.setBorder(customRateBorder);
			customStatus.setText("Custom rate active for " + selectedSkill.getName());
			limitHeight(customStatus);
			onRateChanged.run();
		}
		catch (ParseException ex)
		{
			Toolkit.getDefaultToolkit().beep();
			customRate.setBorder(BorderFactory.createLineBorder(ColorScheme.PROGRESS_ERROR_COLOR));
			customStatus.setText("Enter a whole number greater than zero");
			limitHeight(customStatus);
		}
	}

	private void resetCustomRate()
	{
		Skill selectedSkill = (Skill) skill.getSelectedItem();
		if (selectedSkill != null)
		{
			customRateStore.reset(selectedSkill);
			onRateChanged.run();
			refreshSelectedSkill();
		}
	}

	private static void addField(JPanel panel, String labelText, JComponent field)
	{
		JLabel label = new JLabel(labelText);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.add(label);
		field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field.getPreferredSize().height));
		field.setAlignmentX(Component.LEFT_ALIGNMENT);
		panel.add(field);
		panel.add(Box.createRigidArea(new Dimension(0, GAP)));
	}

	private static JComponent fullWidth(JComponent component)
	{
		component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
		component.setAlignmentX(Component.LEFT_ALIGNMENT);
		return component;
	}

	private static void limitHeight(JComponent component)
	{
		component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
	}

	private static String toHtml(String text)
	{
		String safe = text == null ? "" : text
			.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;");
		return "<html><div style='width:175px'>" + safe + "</div></html>";
	}

	private static final class SkillRenderer extends DefaultListCellRenderer
	{
		private static final long serialVersionUID = 1L;
		private final SkillIconManager iconManager;

		private SkillRenderer(SkillIconManager iconManager)
		{
			this.iconManager = iconManager;
		}

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value, int index,
			boolean isSelected, boolean cellHasFocus)
		{
			JLabel label = (JLabel) super.getListCellRendererComponent(
				list, value, index, isSelected, cellHasFocus);
			if (value instanceof Skill)
			{
				Skill renderedSkill = (Skill) value;
				label.setText(renderedSkill.getName());
				label.setIcon(new ImageIcon(iconManager.getSkillImage(renderedSkill, true)));
			}
			return label;
		}
	}
}
