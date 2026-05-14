package pro.lightleak.leakdropguard.listener;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import pro.lightleak.leakdropguard.drop.DropMode;
import pro.lightleak.leakdropguard.drop.DropRule;
import pro.lightleak.leakdropguard.drop.DropRuleRegistry;

public final class PlayerDropListener implements Listener {
    private final DropRuleRegistry ruleRegistry;
    private final String denyMessage;

    public PlayerDropListener(DropRuleRegistry ruleRegistry, String denyMessage) {
        this.ruleRegistry = ruleRegistry;
        this.denyMessage = denyMessage;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDrop(PlayerDropItemEvent event) {
        final Material type = event.getItemDrop().getItemStack().getType();
        final DropRule rule = ruleRegistry.ruleFor(type);
        final Player player = event.getPlayer();
        if (rule == null) {
            if (ruleRegistry.isDefaultAllow()) {
                return;
            }
            if (ruleRegistry.defaultMode() == DropMode.REQUIRE_PERMISSION) {
                final String defaultPermission = ruleRegistry.defaultPermission();
                if (defaultPermission != null && player.hasPermission(defaultPermission)) {
                    return;
                }
            }
            deny(event);
            return;
        }

        switch (rule.mode()) {
            case ALLOW:
                return;
            case DENY:
                final String bypassPermission = rule.bypassPermission();
                if (bypassPermission != null && player.hasPermission(bypassPermission)) {
                    return;
                }
                deny(event);
                return;
            case REQUIRE_PERMISSION:
                if (player.hasPermission(rule.permission())) {
                    return;
                }
                deny(event);
                return;
            default:
                deny(event);
        }
    }

    private void deny(PlayerDropItemEvent event) {
        event.setCancelled(true);
        if (denyMessage != null) {
            event.getPlayer().sendMessage(denyMessage);
        }
    }
}
