package pro.lightleak.leakdropguard;

import org.bukkit.plugin.java.JavaPlugin;

public final class LeakDropGuardPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("LeakDropGuard loaded. Runtime drop rules will be enabled after configuration stage.");
    }
}
