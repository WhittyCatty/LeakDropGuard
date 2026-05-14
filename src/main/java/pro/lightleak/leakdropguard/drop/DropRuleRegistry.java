package pro.lightleak.leakdropguard.drop;

import java.util.Collection;
import org.bukkit.Material;

public final class DropRuleRegistry {
    private final DropRule[] rulesByMaterialOrdinal;
    private final DropMode defaultMode;
    private final String defaultPermission;
    private final boolean defaultAllow;
    private final int ruleCount;

    public DropRuleRegistry(Collection<DropRule> rules, DropMode defaultMode, String defaultPermission) {
        if (defaultMode == null) {
            throw new IllegalArgumentException("defaultMode");
        }
        this.rulesByMaterialOrdinal = new DropRule[Material.values().length];
        this.defaultMode = defaultMode;
        this.defaultPermission = defaultPermission;
        this.defaultAllow = defaultMode == DropMode.ALLOW;

        int loadedRules = 0;
        for (DropRule rule : rules) {
            int ordinal = rule.material().ordinal();
            if (rulesByMaterialOrdinal[ordinal] == null) {
                loadedRules++;
            }
            rulesByMaterialOrdinal[ordinal] = rule;
        }
        this.ruleCount = loadedRules;
    }

    public DropRule ruleFor(Material material) {
        return rulesByMaterialOrdinal[material.ordinal()];
    }

    public DropMode defaultMode() {
        return defaultMode;
    }

    public String defaultPermission() {
        return defaultPermission;
    }

    public boolean isDefaultAllow() {
        return defaultAllow;
    }

    public int ruleCount() {
        return ruleCount;
    }
}
