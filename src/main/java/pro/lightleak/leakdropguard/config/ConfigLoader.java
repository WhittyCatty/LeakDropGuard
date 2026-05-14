package pro.lightleak.leakdropguard.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import pro.lightleak.leakdropguard.drop.DropMode;
import pro.lightleak.leakdropguard.drop.DropRule;

public final class ConfigLoader {
    private static final String DEFAULT_PERMISSION = "leakdropguard.drop.default";

    private ConfigLoader() {
    }

    public static PluginConfig load(FileConfiguration config, Logger logger) throws ConfigLoadException {
        boolean strict = config.getBoolean("settings.strict-startup-validation", true);
        DropMode defaultMode = readMode(
                config.getString("settings.default-mode", "ALLOW"),
                "settings.default-mode",
                strict,
                logger
        );
        String defaultPermission = trimToNull(config.getString("settings.default-permission"));
        if (defaultMode == DropMode.REQUIRE_PERMISSION && defaultPermission == null) {
            defaultPermission = DEFAULT_PERMISSION;
        }

        boolean logLoadedRules = config.getBoolean("settings.log-loaded-rules", true);
        boolean denyMessageEnabled = config.getBoolean("messages.deny-message-enabled", false);
        String denyMessage = null;
        if (denyMessageEnabled) {
            denyMessage = ChatColor.translateAlternateColorCodes(
                    '&',
                    config.getString("messages.deny-message", "")
            );
        }

        List<String> errors = new ArrayList<>();
        Map<Material, DropRule> rules = readRules(config, defaultMode, strict, logger, errors);
        if (!errors.isEmpty()) {
            throw new ConfigLoadException(errors);
        }

        return new PluginConfig(
                strict,
                defaultMode,
                defaultPermission,
                logLoadedRules,
                denyMessageEnabled,
                denyMessage,
                rules
        );
    }

    private static Map<Material, DropRule> readRules(
            FileConfiguration config,
            DropMode defaultMode,
            boolean strict,
            Logger logger,
            List<String> errors
    ) throws ConfigLoadException {
        Map<Material, DropRule> rules = new LinkedHashMap<>();
        Object rawRules = config.get("rules");
        if (rawRules == null) {
            validateOpenDefaultWithoutRules(defaultMode, strict, logger, errors);
            return rules;
        }

        ConfigurationSection section = config.getConfigurationSection("rules");
        if (section == null) {
            addError(strict, logger, errors, "rules: ожидается раздел конфигурации");
            return rules;
        }

        for (String rawMaterialName : section.getKeys(false)) {
            String rulePath = "rules." + rawMaterialName;
            Material material = readMaterial(rawMaterialName, rulePath, strict, logger, errors);
            if (material == null) {
                continue;
            }

            ConfigurationSection ruleSection = section.getConfigurationSection(rawMaterialName);
            if (ruleSection == null) {
                addError(strict, logger, errors, rulePath + ": ожидается раздел конфигурации");
                continue;
            }

            DropMode mode = readMode(
                    ruleSection.getString("mode", "ALLOW"),
                    rulePath + ".mode",
                    strict,
                    logger
            );
            String permission = trimToNull(ruleSection.getString("permission"));
            String bypassPermission = trimToNull(ruleSection.getString("bypass-permission"));
            if (mode == DropMode.REQUIRE_PERMISSION && permission == null) {
                permission = "leakdropguard.drop." + material.name().toLowerCase(Locale.ROOT);
            }

            if (rules.containsKey(material)) {
                addError(strict, logger, errors, rulePath + ": повторное правило для материала " + material.name());
                continue;
            }

            rules.put(material, new DropRule(material, mode, permission, bypassPermission));
        }

        if (rules.isEmpty()) {
            validateOpenDefaultWithoutRules(defaultMode, strict, logger, errors);
        }
        return rules;
    }

    private static void validateOpenDefaultWithoutRules(
            DropMode defaultMode,
            boolean strict,
            Logger logger,
            List<String> errors
    ) {
        if (defaultMode == DropMode.ALLOW) {
            addError(strict, logger, errors, "rules: default-mode ALLOW без валидных правил оставляет выброс предметов без ограничений");
        }
    }

    private static DropMode readMode(String rawMode, String path, boolean strict, Logger logger) throws ConfigLoadException {
        String normalized = trimToNull(rawMode);
        if (normalized != null) {
            try {
                return DropMode.valueOf(normalized.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                // handled below
            }
        }

        String message = path + ": ожидается ALLOW, DENY или REQUIRE_PERMISSION";
        if (strict) {
            throw new ConfigLoadException(List.of(message));
        }
        logger.warning(message + "; используется ALLOW");
        return DropMode.ALLOW;
    }

    private static Material readMaterial(
            String rawName,
            String path,
            boolean strict,
            Logger logger,
            List<String> errors
    ) {
        String normalized = trimToNull(rawName);
        Material material = normalized == null ? null : Material.matchMaterial(normalized);
        if (material == null) {
            addError(strict, logger, errors, path + ": неизвестный Bukkit Material '" + rawName + "'");
            return null;
        }
        if (material.isAir()) {
            addError(strict, logger, errors, path + ": air-материалы нельзя использовать");
            return null;
        }
        if (!material.isItem()) {
            addError(strict, logger, errors, path + ": материал не является предметом");
            return null;
        }
        return material;
    }

    private static void addError(boolean strict, Logger logger, List<String> errors, String message) {
        if (strict) {
            errors.add(message);
            return;
        }
        logger.warning(message + "; правило пропущено");
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
