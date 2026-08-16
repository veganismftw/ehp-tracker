package io.github.veganismftw.templeehptracker;

import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SkillTrackerCardTooltipTest
{
	@Test
	public void goalTooltipIsInstalledAcrossTheCardHierarchy()
	{
		JPanel card = new JPanel();
		JPanel row = new JPanel();
		JLabel value = new JLabel("EHP/h");
		row.add(value);
		card.add(row);

		SkillTrackerCard.setToolTipRecursively(card, "9:22:21 till goal");

		assertEquals("9:22:21 till goal", card.getToolTipText());
		assertEquals("9:22:21 till goal", row.getToolTipText());
		assertEquals("9:22:21 till goal", value.getToolTipText());
	}
}
