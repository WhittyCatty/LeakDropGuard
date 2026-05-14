package pro.lightleak.leakdropguard;

import java.io.File;
import org.bukkit.plugin.java.JavaPlugin;
import pro.lightleak.leakdropguard.config.ConfigLoadException;
import pro.lightleak.leakdropguard.config.ConfigLoader;
import pro.lightleak.leakdropguard.config.PluginConfig;
import pro.lightleak.leakdropguard.drop.DropRuleRegistry;
import pro.lightleak.leakdropguard.listener.PlayerDropListener;

public final class LeakDropGuardPlugin extends JavaPlugin {
    private DropRuleRegistry ruleRegistry;

    @Override
    public void onEnable() {
        if (!new File(getDataFolder(), "config.yml").isFile()) {
            saveDefaultConfig();
        }

        PluginConfig pluginConfig;
        try {
            pluginConfig = ConfigLoader.load(getConfig(), getLogger());
        } catch (ConfigLoadException exception) {
            getLogger().severe("LeakDropGuard configuration is invalid:");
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
            getLogger().info("Loaded " + ruleRegistry.ruleCount() + " material drop rule(s).");
        }
    }

    @Override
    public void onDisable() {
        ruleRegistry = null;
    }
}
