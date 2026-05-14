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
        Material type = event.getItemDrop().getItemStack().getType();
        DropRule rule = ruleRegistry.ruleFor(type);
        if (rule == null) {
            handleDefaultRule(event);
            return;
        }

        switch (rule.mode()) {
            case ALLOW:
                return;
            case DENY:
                String bypassPermission = rule.bypassPermission();
                if (bypassPermission != null && event.getPlayer().hasPermission(bypassPermission)) {
                    return;
                }
                deny(event);
                return;
            case REQUIRE_PERMISSION:
                if (event.getPlayer().hasPermission(rule.permission())) {
                    return;
                }
                deny(event);
                return;
            default:
                deny(event);
        }
    }

    private void handleDefaultRule(PlayerDropItemEvent event) {
        if (ruleRegistry.isDefaultAllow()) {
            return;
        }
        DropMode defaultMode = ruleRegistry.defaultMode();
        if (defaultMode == DropMode.REQUIRE_PERMISSION) {
            Player player = event.getPlayer();
            String permission = ruleRegistry.defaultPermission();
            if (permission != null && player.hasPermission(permission)) {
                return;
            }
        }
        deny(event);
    }

    private void deny(PlayerDropItemEvent event) {
        event.setCancelled(true);
        if (denyMessage != null) {
            event.getPlayer().sendMessage(denyMessage);
        }
    }
}
