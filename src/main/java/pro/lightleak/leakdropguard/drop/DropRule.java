package pro.lightleak.leakdropguard.drop;

import org.bukkit.Material;

public record DropRule(
        Material material,
        DropMode mode,
        String permission,
        String bypassPermission
) {
    public DropRule {
        if (material == null) {
            throw new IllegalArgumentException("material");
        }
        if (mode == null) {
            throw new IllegalArgumentException("mode");
        }
    }
}
