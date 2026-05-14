# LeakDropGuard

Fast configurable material-based item drop guard for Paper servers.

LeakDropGuard is built for LightLeak and targets the stable Bukkit/Paper API
surface available from Paper 1.17.1 through 1.21. It does not use commands,
runtime reloads, NMS, CraftBukkit internals, version reflection, databases, or
scheduled tasks.

## Runtime behavior

The plugin loads `config.yml` once during `onEnable()`, caches material rules,
and then checks `PlayerDropItemEvent` by the dropped `ItemStack` material.

## Configuration

Rules are keyed by Bukkit `Material` names and are resolved case-insensitively
on startup. Invalid names, air materials, and non-item materials are rejected in
strict mode or skipped with a warning when strict validation is disabled.

Supported rule modes:

- `ALLOW`: always allow the drop.
- `DENY`: deny the drop unless `bypass-permission` is set and the player has it.
- `REQUIRE_PERMISSION`: allow only when the player has `permission`; when
  omitted, the plugin uses `leakdropguard.drop.<material_lowercase>`.

`messages.deny-message-enabled` is disabled by default. When enabled, the
message is colorized once during startup.

## Build

```powershell
.\gradlew.bat clean build
```

The jar is written to `build/libs/LeakDropGuard-1.0.0.jar`.
