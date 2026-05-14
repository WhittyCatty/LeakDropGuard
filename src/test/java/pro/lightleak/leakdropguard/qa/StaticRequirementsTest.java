package pro.lightleak.leakdropguard.qa;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

final class StaticRequirementsTest {
    private static final Path PROJECT_ROOT = Path.of("").toAbsolutePath();

    @Test
    void pluginYamlDoesNotDeclareCommands() throws IOException {
        String pluginYaml = Files.readString(PROJECT_ROOT.resolve("src/main/resources/plugin.yml"));
        String paperPluginYaml = Files.readString(PROJECT_ROOT.resolve("src/main/resources/paper-plugin.yml"));

        assertTrue(pluginYaml.contains("name: LeakDropGuard"));
        assertTrue(pluginYaml.contains("main: pro.lightleak.leakdropguard.LDG"));
        assertTrue(pluginYaml.contains("api-version: \"1.17\""));
        assertTrue(pluginYaml.contains("description: \"Быстрый настраиваемый запрет выброса предметов"));
        assertFalse(pluginYaml.contains("\ncommands:"));
        assertFalse(pluginYaml.startsWith("commands:"));
        assertFalse(pluginYaml.contains("\npermissions:"));

        assertTrue(paperPluginYaml.contains("name: LeakDropGuard"));
        assertTrue(paperPluginYaml.contains("main: pro.lightleak.leakdropguard.LDG"));
        assertTrue(paperPluginYaml.contains("api-version: \"1.17\""));
    }

    @Test
    void sourceDoesNotUseForbiddenApisOrRuntimeConfigWrites() throws IOException {
        List<String> forbiddenTokens = List.of(
                "net.minecraft",
                "org.bukkit.craftbukkit",
                "java.lang.reflect",
                "Class.forName",
                "getDeclaredMethod",
                "getDeclaredField",
                "setAccessible",
                "MethodHandles",
                "saveConfig(",
                "getConfig().set(",
                "BukkitRunnable",
                "runTask",
                "runTaskTimer",
                "runTaskAsynchronously"
        );

        try (var paths = Files.walk(PROJECT_ROOT.resolve("src/main/java"))) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                String source = Files.readString(path);
                for (String forbiddenToken : forbiddenTokens) {
                    assertFalse(source.contains(forbiddenToken), path + " contains " + forbiddenToken);
                }
            }
        }
    }
}
