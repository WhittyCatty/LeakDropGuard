package pro.lightleak.leakdropguard.config;

import java.util.Map;
import org.bukkit.Material;
import pro.lightleak.leakdropguard.drop.DropMode;
import pro.lightleak.leakdropguard.drop.DropRule;

public record PluginConfig(
        boolean strictStartupValidation,
        DropMode defaultMode,
        String defaultPermission,
        boolean logLoadedRules,
        boolean denyMessageEnabled,
        String denyMessage,
        Map<Material, DropRule> rules
) {
    public PluginConfig {
        if (defaultMode == null) {
            throw new IllegalArgumentException("defaultMode");
        }
        rules = Map.copyOf(rules);
    }

    public int ruleCount() {
        return rules.size();
    }
}
