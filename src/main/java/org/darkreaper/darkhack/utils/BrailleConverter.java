package org.darkreaper.darkhack.utils;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Arrays;

public class BrailleConverter {

    private static char getBrailleChar(
        boolean aa, boolean ab, boolean ac, boolean ad, boolean ba, boolean bb, boolean bc, boolean bd) {
        boolean[] flags = new boolean[] {bd, bc, bb, ad, ab, ba, ac, aa};
        int delta = 0;
        for (boolean flag : flags) {
            if (flag) {
                delta = delta | 0x01;
            }
            delta = delta << 1;
        }
        delta = delta >> 1;
        return (char) (10240 + delta);
    }

    private static float brightness(int color) {
        int red = (color >>> 16) & 0xFF;
        int green = (color >>> 8) & 0xFF;
        int blue = (color) & 0xFF;

        return (red * 0.2126f + green * 0.7152f + blue * 0.0722f) / 255;
    }

    public static char[][] convertToBrailleExact(BufferedImage bi, float threshold) {
        int width = bi.getWidth();
        int height = bi.getHeight();
        if (height % 4 != 0) {
            throw new IllegalArgumentException("Height needs to be divisible by 4. Is: " + height);
        }
        if (width % 2 != 0) {
            throw new IllegalArgumentException("Width needs to be divisible by 2. Is: " + width);
        }
        char[][] map = new char[height / 4][width / 2];
        for (int x = 0; x < width; x += 2) {
            for (int y = 0; y < height; y += 4) {
                int[][] offsets = new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {0, 3}, {1, 3}};
                int finalX = x;
                int finalY = y;
                Boolean[] dots = Arrays.stream(offsets)
                    .map(ints -> bi.getRGB(finalX + ints[0], finalY + ints[1]))
                    .mapToDouble(BrailleConverter::brightness)
                    .mapToObj(brightness -> brightness >= threshold)
                    .toArray(Boolean[]::new);

                map[y / 4][x / 2] = getBrailleChar(dots[0], dots[1], dots[2], dots[3], dots[4], dots[5], dots[6], dots[7]);
            }
        }
        return map;
    }

    public static BufferedImage resize(BufferedImage img, int newW, int newH) {
        Image tmp = img.getScaledInstance(newW, newH, Image.SCALE_FAST);
        BufferedImage dimg = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = dimg.createGraphics();
        g2d.drawImage(tmp, 0, 0, null);
        g2d.dispose();

        return dimg;
    }
}
