package com.mygdx.game.sprites;

import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SpriteOffsetsTest {
    @Test
    public void croppedSpriteSheetsMatchTheirMetadata() throws IOException {
        File assetsDirectory = new File("../assets");
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(new File(assetsDirectory, "sprite_offsets.properties"))) {
            properties.load(input);
        }

        assertTrue("sprite metadata should not be empty", properties.size() > 0);
        for (String fileName : properties.stringPropertyNames()) {
            String[] values = properties.getProperty(fileName).split(",");
            assertEquals("metadata field count for " + fileName, 7, values.length);

            int cropX = Integer.parseInt(values[0]);
            int cropY = Integer.parseInt(values[1]);
            int cropWidth = Integer.parseInt(values[2]);
            int cropHeight = Integer.parseInt(values[3]);
            int originalWidth = Integer.parseInt(values[4]);
            int originalHeight = Integer.parseInt(values[5]);
            int frameCount = Integer.parseInt(values[6]);

            assertTrue(cropX >= 0 && cropY >= 0);
            assertTrue(cropWidth > 0 && cropHeight > 0);
            assertTrue(cropX + cropWidth <= originalWidth);
            assertTrue(cropY + cropHeight <= originalHeight);

            BufferedImage image = ImageIO.read(new File(assetsDirectory, fileName));
            assertEquals(0, image.getWidth() % frameCount);
            assertEquals(cropWidth, image.getWidth() / frameCount);
            assertEquals(cropHeight, image.getHeight());
        }
    }
}
