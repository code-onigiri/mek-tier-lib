package dev.codeonigiri.mek_tier_lib.testmod;

import dev.codeonigiri.mek_tier_lib.datagen.MaskedTextureGenerator;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Recolors only the tier accent on Mekanism's development test factories. */
public final class GenerateFactoryTextures {
    private static final List<String> TYPES = List.of("smelting", "enriching", "crushing", "compressing",
          "combining", "purifying", "injecting", "infusing", "sawing");
    private static final String FACTORY_TEXTURES = "assets/mekanism/textures/block/factory/";

    private GenerateFactoryTextures() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("Expected output directory and Mekanism JAR path");
        }
        Path output = Path.of(args[0]);
        Path work = Files.createTempDirectory("mek-tier-test-textures");
        Path base = work.resolve("base.png");
        Path mask = work.resolve("mask.png");
        try (ZipFile jar = new ZipFile(args[1])) {
            writeAccentMask(mask);
            for (String type : TYPES) {
                String directory = FACTORY_TEXTURES + type + "/";
                for (String suffix : List.of("", "_active")) {
                    String source = directory + type + "_factory_front" + suffix + ".png";
                    var entry = jar.getEntry(source);
                    if (entry == null) {
                        throw new IOException("Missing Mekanism source texture: " + source);
                    }
                    try (var input = jar.getInputStream(entry)) {
                        Files.copy(input, base, StandardCopyOption.REPLACE_EXISTING);
                    }
                    for (var tier : TestFactoryDefinitions.EXTRA_TIERS) {
                        var target = output.resolve(directory + tier.id() + suffix + ".png");
                        MaskedTextureGenerator.generate(base, mask, target, tier);
                    }
                }
            }
        } finally {
            Files.deleteIfExists(base);
            Files.deleteIfExists(mask);
            Files.delete(work);
        }
    }

    private static void writeAccentMask(Path output) throws IOException {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        // Third row from the top. Leave the housing, warning stripe and separate LED as-is.
        for (int x = 5; x <= 11; x++) {
            image.setRGB(x, 2, 0xFFFFFFFF);
        }
        if (!ImageIO.write(image, "png", output.toFile())) {
            throw new IOException("No PNG image writer is available");
        }
    }
}
