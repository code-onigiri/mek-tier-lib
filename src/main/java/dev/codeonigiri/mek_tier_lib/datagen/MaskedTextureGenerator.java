package dev.codeonigiri.mek_tier_lib.datagen;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Datagen utility that recolors regions of a base texture using an alpha mask.
 * The original pixel brightness shades the tint, and the base alpha is unchanged.
 */
public final class MaskedTextureGenerator {

    private MaskedTextureGenerator() {
    }

    /**
     * Mask RGB is ignored. Transparent mask pixels leave the base pixel unchanged; opaque
     * mask pixels replace its RGB with the tier tint scaled by the base pixel's weighted RGB
     * brightness. Partial mask alpha blends the two RGB values. Base alpha is copied unchanged.
     */
    public static void generate(Path baseTexture, Path maskTexture, Path output, FactoryTierDefinition tier)
          throws IOException {
        BufferedImage base = read(baseTexture);
        BufferedImage mask = read(maskTexture);
        if (base.getWidth() != mask.getWidth() || base.getHeight() != mask.getHeight()) {
            throw new IOException("Base and mask textures must have matching dimensions");
        }

        BufferedImage result = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < base.getHeight(); y++) {
            for (int x = 0; x < base.getWidth(); x++) {
                int original = base.getRGB(x, y);
                int maskAlpha = (mask.getRGB(x, y) >>> 24) & 0xFF;
                if (maskAlpha == 0 || ((original >>> 24) & 0xFF) == 0) {
                    result.setRGB(x, y, original);
                    continue;
                }

                int luminance = luminance(original);
                int blend = maskAlpha;
                int red = mix((original >>> 16) & 0xFF, tier.red() * luminance / 255, blend);
                int green = mix((original >>> 8) & 0xFF, tier.green() * luminance / 255, blend);
                int blue = mix(original & 0xFF, tier.blue() * luminance / 255, blend);
                result.setRGB(x, y, (original & 0xFF000000) | (red << 16) | (green << 8) | blue);
            }
        }

        Path parent = output.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!ImageIO.write(result, "png", output.toFile())) {
            throw new IOException("No PNG image writer is available");
        }
    }

    private static BufferedImage read(Path path) throws IOException {
        BufferedImage image = ImageIO.read(path.toFile());
        if (image == null) {
            throw new IOException("Could not read PNG texture: " + path);
        }
        return image;
    }

    private static int luminance(int argb) {
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;
        return (red * 299 + green * 587 + blue * 114) / 1_000;
    }

    private static int mix(int original, int tinted, int alpha) {
        return (original * (255 - alpha) + tinted * alpha) / 255;
    }
}
