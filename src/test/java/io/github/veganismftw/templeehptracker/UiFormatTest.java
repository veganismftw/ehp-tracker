package io.github.veganismftw.templeehptracker;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UiFormatTest
{
	@Test
	public void ehpValuesAlwaysUseTwoDecimalPlaces()
	{
		assertEquals("0.00", UiFormat.ehp(0));
		assertEquals("1.23", UiFormat.ehp(1.234));
		assertEquals("12.35", UiFormat.ehpRate(12.3451));
	}
}
