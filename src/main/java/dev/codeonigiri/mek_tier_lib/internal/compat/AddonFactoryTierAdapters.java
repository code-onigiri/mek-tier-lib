package dev.codeonigiri.mek_tier_lib.internal.compat;

import dev.codeonigiri.mek_tier_lib.api.AddonFactoryTier;
import dev.codeonigiri.mek_tier_lib.api.AddonFactoryTierCompat;
import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import mekanism.api.Upgrade;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.block.attribute.AttributeUpgradeSupport;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.tier.FactoryTier;
import net.minecraftforge.fml.ModList;

/**
 * Optional, reflection-only integrations for add-ons that provide their own factory tiers or
 * upgrades. No add-on is a compile-time or runtime requirement of MEK Tier Library.
 *
 * <p>Call {@link #applyFactoryTier(BlockType, String, String, Supplier)} while building the
 * add-on's block type. Tier names are the enum names used by the add-on, such as
 * {@code ABSOLUTE} or {@code ABSOLUTE_OVERCLOCKED}.</p>
 */
public final class AddonFactoryTierAdapters {

    private static final String EVOLVED_MEKANISM = AddonFactoryTierCompat.EVOLVED_MEKANISM;
    private static final String MEKANISM_EXTRAS = AddonFactoryTierCompat.MEKANISM_EXTRAS;
    private static final String EVOLVED_MEKANISM_EXTRAS = AddonFactoryTierCompat.EVOLVED_MEKANISM_EXTRAS;
    private static final String MEKANISM_EMPOWERED = AddonFactoryTierCompat.MEKANISM_EMPOWERED;
    private static final Set<String> EVOLVED_TIER_IDS =
          Set.of("overclocked", "quantum", "dense", "multiversal", "creative");

    private static final String EXTRAS_TIER = "com.jerry.mekanism_extras.common.tier.ExtraFactoryTier";
    private static final String EXTRAS_TIER_INTERFACE = "com.jerry.mekanism_extras.api.tier.IAdvancedTier";
    private static final String EXTRAS_TIER_ATTRIBUTE = "com.jerry.mekanism_extras.common.block.attribute.ExtraAttributeTier";
    private static final String EXTRAS_UPGRADEABLE = "com.jerry.mekanism_extras.common.block.attribute.ExtraAttributeUpgradeable";
    private static final String EXTRAS_UPGRADE = "com.jerry.mekanism_extras.api.ExtraUpgrade";

    private static final String EM_EXTRAS_TIER = "io.github.masyumero.emextras.common.tier.EMExtraFactoryTier";
    private static final String EM_EXTRAS_TIER_INTERFACE = "io.github.masyumero.emextras.api.tier.IEMExtraTier";
    private static final String EM_EXTRAS_TIER_ATTRIBUTE = "io.github.masyumero.emextras.common.block.attribute.EMExtraAttributeTier";
    private static final String EM_EXTRAS_UPGRADEABLE = "io.github.masyumero.emextras.common.block.attribute.EMExtraAttributeUpgradeable";

    private static final String EMPOWERED_UPGRADE_API = "dev.lapis256.mekanism_empowered.api.MekEmpUpgrade";
    private static final String EMPOWERED_UPGRADE_UTIL = "dev.lapis256.mekanism_empowered.core.common.util.AdditionalUpgradeUtil";

    private AddonFactoryTierAdapters() {
    }

    /**
     * Lists factory tiers from the supported optional add-ons that are installed in this game.
     * The returned list is empty when none are present.
     */
    public static List<AddonFactoryTier> availableFactoryTiers() {
        List<AddonFactoryTier> result = new ArrayList<>();
        addEvolvedTiers(result);
        addReflectiveTiers(result, MEKANISM_EXTRAS, EXTRAS_TIER);
        addReflectiveTiers(result, EVOLVED_MEKANISM_EXTRAS, EM_EXTRAS_TIER);
        return List.copyOf(result);
    }

    /**
     * Discovers the separate tier enums without touching {@link FactoryTier}. This can be called
     * before Mekanism initializes its tier enums. A discovered tier is an add-on tier, not a
     * Mekanism {@code FactoryTier}; callers must not cast it to one.
     */
    public static List<AddonFactoryTier> availableSeparateFactoryTiers() {
        List<AddonFactoryTier> result = new ArrayList<>();
        addReflectiveTiersStrict(result, MEKANISM_EXTRAS, EXTRAS_TIER);
        addReflectiveTiersStrict(result, EVOLVED_MEKANISM_EXTRAS, EM_EXTRAS_TIER);
        return List.copyOf(result);
    }

    private static void addReflectiveTiersStrict(List<AddonFactoryTier> result, String modId, String className) {
        if (!isLoaded(modId)) {
            return;
        }
        try {
            Class<?> type = Class.forName(className);
            Object[] values = type.getEnumConstants();
            if (values == null || values.length == 0) {
                throw new IllegalStateException("Expected non-empty tier enum: " + className);
            }
            for (Object tier : values) {
                String id = ((Enum<?>) tier).name().toLowerCase(Locale.ROOT);
                int processes = intField(tier, "processes");
                Object colourTier = colorTier(tier);
                int[] rgb = (int[]) colourTier.getClass().getMethod("getRgbCode").invoke(colourTier);
                if (rgb == null || rgb.length < 3) {
                    throw new IllegalStateException("Invalid colour for " + modId + ":" + id);
                }
                result.add(new AddonFactoryTier(modId,
                      new FactoryTierDefinition(id, processes, packRgb(rgb), 1.0), tier));
            }
        } catch (ReflectiveOperationException | LinkageError | ClassCastException exception) {
            throw new IllegalStateException("Cannot safely discover installed " + modId
                  + " factory tiers from " + className, exception);
        }
    }

    /**
     * Looks up one optional add-on tier by mod id and enum name.
     */
    public static Optional<AddonFactoryTier> findFactoryTier(String addonModId, String tierName) {
        if (addonModId == null || tierName == null) {
            return Optional.empty();
        }
        List<AddonFactoryTier> tiers = new ArrayList<>();
        switch (addonModId) {
            case EVOLVED_MEKANISM -> addEvolvedTiers(tiers);
            case MEKANISM_EXTRAS -> addReflectiveTiers(tiers, MEKANISM_EXTRAS, EXTRAS_TIER);
            case EVOLVED_MEKANISM_EXTRAS -> addReflectiveTiers(tiers, EVOLVED_MEKANISM_EXTRAS, EM_EXTRAS_TIER);
            default -> { return Optional.empty(); }
        }
        return tiers.stream()
              .filter(tier -> tier.definition().id().equalsIgnoreCase(tierName))
              .findFirst();
    }

    public static boolean isEvolvedTierProvided(String tierId) {
        return EVOLVED_TIER_IDS.contains(tierId) && isLoaded(EVOLVED_MEKANISM);
    }

    /**
     * Adds the right tier and upgrade-chain attributes for an optional add-on.
     *
     * @param type the consuming mod's Mekanism block type
     * @param addonModId add-on mod id (one of the constants on this class)
     * @param tierName add-on tier enum name
     * @param nextTier supplier for the next factory block, or {@code null} for the last tier
     * @return {@code true} when this add-on and tier were recognized and the tier attribute added
     */
    public static boolean applyFactoryTier(
          BlockType type,
          String addonModId,
          String tierName,
          Supplier<BlockRegistryObject<?, ?>> nextTier) {
        if (type == null || !isLoaded(addonModId) || tierName == null) {
            return false;
        }
        String normalizedTierName = tierName.toUpperCase(Locale.ROOT);
        try {
            if (EVOLVED_MEKANISM.equals(addonModId)) {
                FactoryTier tier = FactoryTier.valueOf(normalizedTierName);
                type.add(new AttributeTier<>(tier));
                if (nextTier != null) {
                    type.add(new AttributeUpgradeable(nextTier));
                }
                return true;
            }
            if (MEKANISM_EXTRAS.equals(addonModId)) {
                return applyReflectiveTier(type, normalizedTierName, nextTier,
                      EXTRAS_TIER, EXTRAS_TIER_INTERFACE, EXTRAS_TIER_ATTRIBUTE, EXTRAS_UPGRADEABLE);
            }
            if (EVOLVED_MEKANISM_EXTRAS.equals(addonModId)) {
                return applyReflectiveTier(type, normalizedTierName, nextTier,
                      EM_EXTRAS_TIER, EM_EXTRAS_TIER_INTERFACE, EM_EXTRAS_TIER_ATTRIBUTE,
                      EM_EXTRAS_UPGRADEABLE);
            }
        } catch (ReflectiveOperationException | LinkageError | IllegalArgumentException ignored) {
            return false;
        }
        return false;
    }

    /**
     * Adds Mekanism Extras' STACK, IONIC_MEMBRANE, and CREATIVE upgrades and Mekanism: Empowered
     * upgrades to a consumer-owned Mekanism block type when those add-ons are installed.
     * Existing supported upgrades are preserved.
     *
     * @return {@code true} when at least one add-on contributed upgrades
     */
    public static boolean applyOptionalUpgrades(BlockType type) {
        if (type == null) {
            return false;
        }
        boolean changed = false;
        if (isLoaded(MEKANISM_EXTRAS)) {
            changed |= addExtrasUpgrades(type);
        }
        if (isLoaded(MEKANISM_EMPOWERED)) {
            changed |= addEmpoweredUpgrades(type);
        }
        return changed;
    }

    private static boolean applyReflectiveTier(
          BlockType type,
          String tierName,
          Supplier<BlockRegistryObject<?, ?>> nextTier,
          String tierClassName,
          String tierInterfaceName,
          String tierAttributeClassName,
          String upgradeableClassName) throws ReflectiveOperationException {
        Class<?> tierClass = Class.forName(tierClassName);
        Object tier = enumValue(tierClass, tierName);
        if (tier == null) {
            return false;
        }
        Class<?> tierInterface = Class.forName(tierInterfaceName);
        Constructor<?> tierAttributeConstructor =
              Class.forName(tierAttributeClassName).getConstructor(tierInterface);
        Attribute tierAttribute = (Attribute) tierAttributeConstructor.newInstance(tier);
        if (nextTier == null) {
            type.add(tierAttribute);
        } else {
            Constructor<?> upgradeableConstructor =
                  Class.forName(upgradeableClassName).getConstructor(Supplier.class);
            Attribute upgradeAttribute = (Attribute) upgradeableConstructor.newInstance(nextTier);
            type.add(tierAttribute, upgradeAttribute);
        }
        return true;
    }

    private static void addEvolvedTiers(List<AddonFactoryTier> result) {
        if (!isLoaded(EVOLVED_MEKANISM)) {
            return;
        }
        for (FactoryTier tier : FactoryTier.values()) {
            String id = tier.getBaseTier().getLowerName();
            if (!EVOLVED_TIER_IDS.contains(tier.name().toLowerCase(Locale.ROOT))) {
                continue;
            }
            int[] rgb = tier.getBaseTier().getRgbCode();
            result.add(new AddonFactoryTier(EVOLVED_MEKANISM,
                  new FactoryTierDefinition(id, tier.processes, packRgb(rgb), 1.0), tier));
        }
    }

    private static void addReflectiveTiers(List<AddonFactoryTier> result, String addonModId, String enumClassName) {
        if (!isLoaded(addonModId)) {
            return;
        }
        try {
            Class<?> tierClass = Class.forName(enumClassName);
            if (!tierClass.isEnum()) {
                return;
            }
            for (Object tier : tierClass.getEnumConstants()) {
                String id = ((Enum<?>) tier).name().toLowerCase(Locale.ROOT);
                int processes = intField(tier, "processes");
                Object colorTier = colorTier(tier);
                result.add(new AddonFactoryTier(addonModId,
                      new FactoryTierDefinition(id, processes, tierColor(colorTier), 1.0), tier));
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // An unavailable or changed optional add-on is a no-op, never a load failure.
        }
    }

    private static Object colorTier(Object tier) throws ReflectiveOperationException {
        for (String methodName : new String[]{"getAdvanceTier", "getEMExtraTier"}) {
            try {
                return tier.getClass().getMethod(methodName).invoke(tier);
            } catch (NoSuchMethodException ignored) {
                // Try the other supported tier interface.
            }
        }
        return tier;
    }

    private static int tierColor(Object tier) {
        try {
            int[] rgb = (int[]) tier.getClass().getMethod("getRgbCode").invoke(tier);
            return packRgb(rgb);
        } catch (ReflectiveOperationException | ClassCastException | LinkageError ignored) {
            return 0x808080;
        }
    }

    private static int intField(Object instance, String name) throws ReflectiveOperationException {
        return instance.getClass().getField(name).getInt(instance);
    }

    private static int packRgb(int[] rgb) {
        if (rgb == null || rgb.length < 3) {
            return 0x808080;
        }
        return ((rgb[0] & 0xFF) << 16) | ((rgb[1] & 0xFF) << 8) | (rgb[2] & 0xFF);
    }

    private static boolean addExtrasUpgrades(BlockType type) {
        try {
            Class<?> extraUpgrade = Class.forName(EXTRAS_UPGRADE);
            Set<Upgrade> upgrades = supportedUpgrades(type);
            for (String fieldName : new String[]{"STACK", "IONIC_MEMBRANE", "CREATIVE"}) {
                Field field = extraUpgrade.getField(fieldName);
                Upgrade upgrade = (Upgrade) field.get(null);
                if (upgrade != null) {
                    upgrades.add(upgrade);
                }
            }
            if (upgrades.isEmpty()) {
                return false;
            }
            type.add(new AttributeUpgradeSupport(upgrades));
            return true;
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ignored) {
            return false;
        }
    }

    private static boolean addEmpoweredUpgrades(BlockType type) {
        try {
            Class<?> api = Class.forName(EMPOWERED_UPGRADE_API);
            Class<?> util = Class.forName(EMPOWERED_UPGRADE_UTIL);
            Set<Upgrade> upgrades = new LinkedHashSet<>();
            for (String getter : new String[]{
                  "getEMPOWERED_SPEED",
                  "getEMPOWERED_ENERGY",
                  "getIO_CAPACITY",
                  "getFAST_ITEM_INSERT",
                  "getFAST_ITEM_EJECT",
                  "getAUTO_INSERTER"
            }) {
                try {
                    upgrades.add((Upgrade) api.getMethod(getter).invoke(null));
                } catch (NoSuchMethodException ignored) {
                    // Keep compatibility with Empowered releases that predate an upgrade.
                }
            }
            if (upgrades.isEmpty()) {
                return false;
            }
            Method addSupported = util.getMethod("addSupported", BlockType.class, Upgrade[].class);
            addSupported.invoke(null, type, upgrades.toArray(Upgrade[]::new));
            return true;
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ignored) {
            return false;
        }
    }

    private static Set<Upgrade> supportedUpgrades(BlockType type) {
        Set<Upgrade> upgrades = new LinkedHashSet<>();
        AttributeUpgradeSupport current = type.get(AttributeUpgradeSupport.class);
        if (current != null) {
            upgrades.addAll(current.supportedUpgrades());
        }
        return upgrades;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> enumClass, String name) {
        if (!enumClass.isEnum()) {
            return null;
        }
        try {
            return Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean isLoaded(String modId) {
        try {
            return ModList.get().isLoaded(modId);
        } catch (RuntimeException ignored) {
            return false;
        }
    }
}
