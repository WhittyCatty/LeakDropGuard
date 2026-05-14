package pro.lightleak.leakdropguard.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import pro.lightleak.leakdropguard.drop.DropMode;

final class ConfigLoaderTest {
    private static final Logger LOGGER = Logger.getLogger(ConfigLoaderTest.class.getName());

    @Test
    void loadsCaseInsensitiveMaterialRuleAndPermissionDefault() throws Exception {
        PluginConfig config = load("""
                settings:
                  strict-startup-validation: true
                  default-mode: ALLOW
                messages:
                  deny-message-enabled: false
                rules:
                  dIaMoNd:
                    mode: REQUIRE_PERMISSION
                """);

        assertEquals(1, config.ruleCount());
        assertEquals(DropMode.REQUIRE_PERMISSION, config.rules().get(Material.DIAMOND).mode());
        assertEquals("leakdropguard.drop.diamond", config.rules().get(Material.DIAMOND).permission());
    }

    @Test
    void rejectsUnknownMaterialWhenStrictValidationIsEnabled() {
        ConfigLoadException exception = assertThrows(ConfigLoadException.class, () -> load("""
                settings:
                  strict-startup-validation: true
                rules:
                  not_a_material:
                    mode: DENY
                """));

        assertTrue(exception.getErrors().stream().anyMatch(error -> error.contains("not_a_material")));
    }

    @Test
    void skipsInvalidMaterialWhenStrictValidationIsDisabled() throws Exception {
        PluginConfig config = load("""
                settings:
                  strict-startup-validation: false
                rules:
                  not_a_material:
                    mode: DENY
                  diamond:
                    mode: ALLOW
                """);

        assertEquals(1, config.ruleCount());
        assertEquals(DropMode.ALLOW, config.rules().get(Material.DIAMOND).mode());
    }

    @Test
    void rejectsAirAndNonItemMaterials() {
        assertThrows(ConfigLoadException.class, () -> load("""
                settings:
                  strict-startup-validation: true
                rules:
                  air:
                    mode: DENY
                """));

        assertThrows(ConfigLoadException.class, () -> load("""
                settings:
                  strict-startup-validation: true
                rules:
                  water:
                    mode: DENY
                """));
    }

    @Test
    void preparesDefaultPermissionOnlyWhenRequired() throws Exception {
        PluginConfig allowConfig = load("""
                settings:
                  default-mode: DENY
                """);
        assertNull(allowConfig.defaultPermission());

        PluginConfig permissionConfig = load("""
                settings:
                  default-mode: REQUIRE_PERMISSION
                """);
        assertEquals("leakdropguard.drop.default", permissionConfig.defaultPermission());
    }

    @Test
    void rejectsMissingRulesWhenDefaultAllowsEverything() {
        ConfigLoadException exception = assertThrows(ConfigLoadException.class, () -> load("""
                settings:
                  strict-startup-validation: true
                  default-mode: ALLOW
                """));

        assertEquals(1, exception.getErrors().size());
    }

    @Test
    void rejectsMalformedRulesSection() {
        ConfigLoadException exception = assertThrows(ConfigLoadException.class, () -> load("""
                settings:
                  strict-startup-validation: true
                  default-mode: DENY
                rules:
                  - diamond
                """));

        assertEquals(1, exception.getErrors().size());
    }

    @Test
    void acceptsMissingRulesWhenDefaultRestrictsDrops() throws Exception {
        PluginConfig config = load("""
                settings:
                  strict-startup-validation: true
                  default-mode: DENY
                """);

        assertEquals(0, config.ruleCount());
        assertEquals(DropMode.DENY, config.defaultMode());
    }

    private static PluginConfig load(String yaml) throws Exception {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.loadFromString(yaml);
        return ConfigLoader.load(configuration, LOGGER);
    }
}
