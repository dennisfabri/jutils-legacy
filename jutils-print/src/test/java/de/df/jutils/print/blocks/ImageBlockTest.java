package de.df.jutils.print.blocks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class ImageBlockTest {

    @Test
    void theImageIsScaledToTheWidthKeepingItsAspectRatio() {
        ImageBlock block = new ImageBlock(new BufferedImage(200, 50, BufferedImage.TYPE_INT_RGB));

        assertEquals(100, block.getHeight(BlockTestSupport.graphics(), 400), 0.001);
    }
}
