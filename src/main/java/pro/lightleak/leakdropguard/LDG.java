package pro.lightleak.leakdropguard;

import org.bukkit.plugin.java.JavaPlugin;
import pro.lightleak.leakdropguard.config.ConfigLoadException;
import pro.lightleak.leakdropguard.config.ConfigLoader;
import pro.lightleak.leakdropguard.config.PluginConfig;
import pro.lightleak.leakdropguard.drop.DropRuleRegistry;
import pro.lightleak.leakdropguard.listener.PlayerDropListener;

public final class LDG extends JavaPlugin {
    private DropRuleRegistry ruleRegistry;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        PluginConfig pluginConfig;
        try {
            pluginConfig = ConfigLoader.load(getConfig(), getLogger());
        } catch (ConfigLoadException exception) {
            getLogger().severe("Конфигурация LeakDropGuard некорректна:");
            for (String error : exception.getErrors()) {
                getLogger().severe("- " + error);
            }
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        ruleRegistry = new DropRuleRegistry(
                pluginConfig.rules().values(),
                pluginConfig.defaultMode(),
                pluginConfig.defaultPermission()
        );
        getServer().getPluginManager().registerEvents(
                new PlayerDropListener(ruleRegistry, pluginConfig.denyMessage()),
                this
        );

        if (pluginConfig.logLoadedRules()) {
            getLogger().info("Загружено правил запрета выброса: " + ruleRegistry.ruleCount() + ".");
        }
    }

    @Override
    public void onDisable() {
        ruleRegistry = null;
    }
}
