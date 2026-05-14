# LeakDropGuard

Fast configurable material-based item drop guard for Paper servers.

LeakDropGuard is built for LightLeak and targets the stable Bukkit/Paper API
surface available from Paper 1.17.1 through 1.21. It does not use commands,
runtime reloads, NMS, CraftBukkit internals, version reflection, databases, or
scheduled tasks.

## Runtime behavior

The plugin loads `config.yml` once during `onEnable()`, caches material rules,
and then checks `PlayerDropItemEvent` by the dropped `ItemStack` material.

Full rule parsing and listener behavior are implemented in later project
stages.
