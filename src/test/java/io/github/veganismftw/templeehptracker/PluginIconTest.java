package io.github.veganismftw.templeehptracker;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PluginIconTest
{
	@Test
	public void iconKeepsNativeRuneLiteStatBarSize() throws IOException
	{
		try (InputStream stream = getClass().getResourceAsStream("/temple-ehp-icon.png"))
		{
			assertNotNull(stream);
			BufferedImage icon = ImageIO.read(stream);
			assertNotNull(icon);
			assertEquals(23, icon.getWidth());
			assertEquals(22, icon.getHeight());

			int goldPixels = 0;
			int minX = icon.getWidth();
			int maxX = -1;
			int minY = icon.getHeight();
			int maxY = -1;
			for (int y = 0; y < icon.getHeight(); y++)
			{
				for (int x = 0; x < icon.getWidth(); x++)
				{
					int color = icon.getRGB(x, y);
					int red = color >>> 16 & 0xFF;
					int green = color >>> 8 & 0xFF;
					int blue = color & 0xFF;
					if (red >= 220 && green >= 140 && blue <= 120)
					{
						goldPixels++;
						minX = Math.min(minX, x);
						maxX = Math.max(maxX, x);
						minY = Math.min(minY, y);
						maxY = Math.max(maxY, y);
					}
				}
			}
			assertTrue("Hourglass needs enough high-contrast gold pixels", goldPixels >= 20);
			assertTrue("Hourglass needs to span most of the lower-right corner", maxX - minX >= 8);
			assertTrue("Hourglass needs to remain tall enough to read at native size", maxY - minY >= 9);
		}
	}
}
