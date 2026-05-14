package pro.lightleak.leakdropguard.drop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

final class DropRuleRegistryTest {

    @Test
    void returnsRulesByMaterialOrdinal() {
        DropRule diamondRule = new DropRule(
                Material.DIAMOND,
                DropMode.REQUIRE_PERMISSION,
                "leakdropguard.drop.diamond",
                null
        );

        DropRuleRegistry registry = new DropRuleRegistry(
                List.of(diamondRule),
                DropMode.ALLOW,
                null
        );

        assertSame(diamondRule, registry.ruleFor(Material.DIAMOND));
        assertNull(registry.ruleFor(Material.STONE));
        assertTrue(registry.isDefaultAllow());
        assertEquals(1, registry.ruleCount());
    }
}
