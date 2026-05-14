package pro.lightleak.leakdropguard.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import pro.lightleak.leakdropguard.drop.DropMode;
import pro.lightleak.leakdropguard.drop.DropRule;
import pro.lightleak.leakdropguard.drop.DropRuleRegistry;

final class PlayerDropListenerTest {

    @Test
    void deniesExplicitRuleAndSendsMessage() {
        PlayerProbe player = new PlayerProbe();
        PlayerDropItemEvent event = event(player.proxy(), Material.DIAMOND);
        PlayerDropListener listener = listener(
                List.of(new DropRule(Material.DIAMOND, DropMode.DENY, null, null)),
                DropMode.ALLOW,
                null,
                "Нельзя выбрасывать."
        );

        listener.onPlayerDrop(event);

        assertTrue(event.isCancelled());
        assertEquals(List.of("Нельзя выбрасывать."), player.messages());
    }

    @Test
    void allowsDeniedRuleWithBypassPermission() {
        PlayerProbe player = new PlayerProbe("leakdropguard.bypass.diamond");
        PlayerDropItemEvent event = event(player.proxy(), Material.DIAMOND);
        PlayerDropListener listener = listener(
                List.of(new DropRule(Material.DIAMOND, DropMode.DENY, null, "leakdropguard.bypass.diamond")),
                DropMode.ALLOW,
                null,
                "Нельзя выбрасывать."
        );

        listener.onPlayerDrop(event);

        assertFalse(event.isCancelled());
        assertTrue(player.messages().isEmpty());
    }

    @Test
    void requiresPermissionForExplicitRule() {
        PlayerProbe player = new PlayerProbe();
        PlayerDropItemEvent event = event(player.proxy(), Material.DIAMOND);
        PlayerDropListener listener = listener(
                List.of(new DropRule(Material.DIAMOND, DropMode.REQUIRE_PERMISSION, "leakdropguard.drop.diamond", null)),
                DropMode.ALLOW,
                null,
                null
        );

        listener.onPlayerDrop(event);

        assertTrue(event.isCancelled());
    }

    @Test
    void appliesDefaultRequirePermissionForUnknownMaterial() {
        PlayerProbe player = new PlayerProbe("leakdropguard.drop.default");
        PlayerDropItemEvent event = event(player.proxy(), Material.STONE);
        PlayerDropListener listener = listener(List.of(), DropMode.REQUIRE_PERMISSION, "leakdropguard.drop.default", null);

        listener.onPlayerDrop(event);

        assertFalse(event.isCancelled());
    }

    private static PlayerDropListener listener(
            List<DropRule> rules,
            DropMode defaultMode,
            String defaultPermission,
            String denyMessage
    ) {
        return new PlayerDropListener(new DropRuleRegistry(rules, defaultMode, defaultPermission), denyMessage);
    }

    private static PlayerDropItemEvent event(Player player, Material material) {
        Item item = proxy(Item.class, (proxy, method, args) -> switch (method.getName()) {
            case "getItemStack" -> new ItemStack(material);
            case "toString" -> "ItemProbe";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> defaultValue(method.getReturnType());
        });
        return new PlayerDropItemEvent(player, item);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
        return type.cast(proxy);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0F;
        }
        if (type == double.class) {
            return 0D;
        }
        if (type == char.class) {
            return '\0';
        }
        return null;
    }

    private static final class PlayerProbe {
        private final Set<String> permissions;
        private final List<String> messages = new ArrayList<>();
        private final Player proxy;

        private PlayerProbe(String... permissions) {
            this.permissions = Set.of(permissions);
            this.proxy = PlayerDropListenerTest.proxy(Player.class, (proxy, method, args) -> switch (method.getName()) {
                case "hasPermission" -> this.permissions.contains((String) args[0]);
                case "sendMessage" -> {
                    messages.add((String) args[0]);
                    yield null;
                }
                case "getName" -> "PlayerProbe";
                case "toString" -> "PlayerProbe";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == args[0];
                default -> defaultValue(method.getReturnType());
            });
        }

        private Player proxy() {
            return proxy;
        }

        private List<String> messages() {
            return messages;
        }
    }
}
