package de.df.jutils.print;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;

class PageContainer implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(PageContainer.class);

    private LinkedList<byte[]> files = new LinkedList<>();

    public PageContainer() {
        // Nothing to do
    }

    synchronized void clear() {
        files.clear();
    }

    synchronized int size() {
        return files.size();
    }

    synchronized void add(BufferedImage img) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", bos);
            files.add(bos.toByteArray());
        } catch (IOException ioe) {
            log.error("Could not store page image", ioe);
        } catch (RuntimeException re) {
            log.error("Could not store page image", re);
        }
    }

    synchronized BufferedImage get(int index) {
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(files.get(index));
            return ImageIO.read(bis);
        } catch (IOException ioe) {
            // Nothing to do
            log.error("Could not read page image", ioe);
        } catch (RuntimeException re) {
            // Nothing to do
            log.error("Could not read page image", re);
        }
        return null;
    }

    @Override
    public void close() throws Exception {
        clear();
    }
}
