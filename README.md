<div align="center">

# Pepe's Forge
![License](https://img.shields.io/github/license/mazurpiotr/pepeforge?style=for-the-badge)
![Version](https://img.shields.io/badge/version-1.5.0-blue?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11+-brightgreen?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21%20%7C%2025-orange?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Paper%20%7C%20Purpur%20%7C%20Spigot%20%7C%20Folia-fuchsia?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active_Development-yellow?style=for-the-badge)

A Paper, Spigot, Purpur, and Folia plugin adding custom weapons and tools to Minecraft servers.

---
</div>

## Features

Pepe's Forge adds custom weapons, tools to Minecraft servers.

See [ITEMS.md](ITEMS.md) for the full item and recipe list.

## Installation

1. Download the JAR matching your server's Minecraft release from [Releases](../../releases).
2. Make sure the server uses the Java runtime required by that release.
3. Place the JAR in your server's `plugins/` folder and start the server once: `pepeforge-X.Y.Z-mc1.21.11.jar` for Minecraft 1.21.11, or `pepeforge-X.Y.Z-mc26.x.jar` for Minecraft 26.1 and newer.
4. Configure Resource Pack delivery as described below.
5. Restart the server or run `/pepeforge reload` after changing the configuration.

## Resource Pack Installation

Since 1.2.0 Pepe's Forge uses Minecraft's modern `item_model` system. The plugin supports **Paper**, **Purpur**, **Spigot**, and **Folia** on Minecraft 1.21.11+.

The matching Resource Pack is required for custom item models and complete item presentation. Download it from [GitHub Releases](https://github.com/mazurpiotr/pepeforge/releases).

### Resource Pack Delivery

Resource Pack delivery supports two modes. `MANAGER` is the default and leaves delivery to an external Resource Pack manager:

```yaml
resource_pack:
  mode: MANAGER
```

In `GITHUB` mode, PepeForge sends the Resource Pack directly from GitHub Releases:

```yaml
resource_pack:
  mode: GITHUB
```

On first startup in `GITHUB` mode, Pepe's Forge copies the build's default release URL and SHA-1 into `plugins/PepeForge/resource-pack.properties`. Edit this file to use a different Resource Pack URL. At startup, Pepe's Forge checks the URL's `.sha1` sidecar and updates `sha1` if the sidecar matches the downloaded pack. If the sidecar is unavailable, a matching local SHA-1 can still be used.

### Language Support

On Paper, Purpur, and Folia, item names and descriptions can follow each player's Minecraft client language when client-side translations are enabled. The Resource Pack must be loaded for this feature; otherwise, players may see raw translation keys such as `item.pepeforge.katana.name`.

Spigot and CraftBukkit use the server-side language fallback configured by the administrator and do not provide client-side translations.

## Migration Guide (From 1.0 or 1.1)

<details>
<summary><b>Click to expand migration details</b></summary>

Upgrading from an older version of Pepe's Forge to the new `item_model` system preserves the logical identity of supported existing items.

- **Existing Items:** Supported legacy items can be migrated when they are handled by the plugin.
- **Identity Preservation:** The plugin retains the internal `item_id` used to identify custom items.
- **Upgrade:** Replace the JAR, restart the server, and distribute the updated Resource Pack. Test representative existing items after major updates.

</details>

## FAQ

**Q: Will my existing items stop working after updating from an older version?**
A: Supported items from Pepe's Forge 1.0 and 1.1 retain their logical `item_id` and are migrated when handled by the plugin. See the [Migration Guide](#migration-guide-from-10-or-11) for the upgrade workflow.

**Q: Does the Resource Pack conflict with other custom texture packs?**
A: The pack keeps custom models in the `pepeforge` namespace and does not replace vanilla assets. Compatibility still depends on how another pack handles the same client resources.

## Configuration

Edit `plugins/PepeForge/config.yml` to configure item availability, crafting recipes, selected mechanics, language and translation behavior, resource-pack delivery, and anonymous metrics.

In `/pepeforge config`, setting changes refresh the current menu and are saved immediately. Moving between configuration menus preserves the session; leaving any configuration menu shows one reload reminder if you changed settings that require a reload. Plugin reload closes configuration menus.

Mechanic settings for Obsidian Glaive, rapiers, Ice Rapier, Crescent Khopesh and Emberfang apply when the plugin starts or after `/pepeforge reload`. Editing YAML or saving changes in the menu does not change active combat or newly created items until reload. This also applies to Emberfang fire damage and all Khopesh parameters, including its mode and wave/sweep dimensions. Other mechanic settings apply immediately.

Item descriptions follow the active settings. Items are refreshed when they are created, picked up or held, and when their owner joins or opens the inventory.

Every numeric setting has one allowed range, shared by the menu and `config.yml`; each menu button shows the range and the default value. On startup and reload the console reports every value that is not a number, not a whole number where one is required, out of range, not `true` or `false`, or not an allowed choice, and the plugin uses the default or the nearest allowed value instead. The file itself is not changed.

The Greatsword, Katana and Obsidian Glaive require an empty off-hand by default. `mechanics.<weapon>.two_handed` (`greatsword`, `katana`, `obsidian_glaive`) turns the rule off, which makes the weapon stronger because a shield or totem can be held alongside it. Emberfang has the same switch under `mechanics.emberfang.two_handed`, off by default.

Chisel conversions must be allowed by protection plugins. `mechanics.chisel.protection_event` selects the event they check: `PLACE` (default) treats a conversion as placing the new variant, so block-break rewards from jobs, skill or quest plugins are not granted. `BREAK` is the legacy check based on breaking the old variant. It may let players farm break rewards by converting the same block repeatedly, so use it only if your protection setup guards breaking but not placing. Apply changes with `/pepeforge reload`.

Use `/pepeforge config` for the supported in-game item and recipe settings. Custom crafting recipes and smithing upgrades may be controlled separately where applicable.

Disabling an item also disables its recipes; a change made in `/pepeforge config` takes full effect after `/pepeforge reload`. The recipe switch displays this effective state; an enabled item can still have its recipes disabled separately.

Rapiers expose their per-tier damage, shared attack speed (1.8 by default) and optional frontal bonus under `mechanics.rapier` and in `/pepeforge config`. Each tier has independent item and recipe switches; `items.netherite_rapier.recipe_enabled` controls the smithing upgrade. See [ITEMS.md](ITEMS.md#rapier) for controls and recipes.

Ice Rapier has its own configuration page and `mechanics.ice_rapier` settings for damage endpoints, maximum durability and the native freeze meter. Its reset leaves shared rapier settings unchanged. Run `/pepeforge reload` after editing these values; existing blades keep their wear fraction when maximum durability changes.

Crescent Khopesh supports two Moonstrike variants under `mechanics.crescent_khopesh`, selectable in YAML and `/pepeforge config`. The default `moonstrike_mode: SWEEP` immediately strikes a front half ellipse with total `sweep_width: 3.0` and forward `sweep_range: 2.0`. `WAVE` retains the moving piercing slash and its `wave_range`, `wave_width` and `wave_speed` settings. The menu edits the active variant's dimensions and shows speed only for WAVE; reset restores both variants and SWEEP mode. Khopesh lore displays the effective hit count, mode and shield limit. Range and width use blocks; speed uses blocks per tick. Both variants share `hits_required` (3 by default) and `shield_absorption`, a limit in HP (4 HP = 2 hearts); the menu shows hearts.

Secondary damage remains 40% of base weapon damage. The main target takes no additional Moonstrike damage and grants 0.5 shield HP once; each accepted secondary target also grants 0.5 shield HP. A blue BossBar shows the shield HP and remaining time. Each grant refreshes the fixed 80-tick duration, including grants at the cap. The shield is independent of Golden Apple absorption and is consumed after armor and effects but before native absorption. It protects against combat and environmental damage except void, `/kill` and forced suicide.

Greatsword Momentum settings live under `mechanics.greatsword` and in `/pepeforge config`. `momentum_mode: WINDOW` (default) requires each charged swing to land in an 11-tick window that opens when the attack is charged. `CONTINUOUS` accepts any charged swing until `momentum_idle_ticks` (20 by default, 10-60) pass without one; the menu shows the idle limit only in this mode. Unknown modes fall back to `WINDOW` with a console warning. Reset also restores both Momentum settings. Run `/pepeforge reload` to apply a mode or idle-limit change.

Further options, each also in `/pepeforge config`: `mechanics.crimson_sword.xp_multiplier`, `mechanics.katana.parry_cooldown` (ticks), `mechanics.solar_shield.charge_seconds` and `retaliation_fire_seconds`, `mechanics.throwing_knife.damage` and `cooldown_ms`, `mechanics.emberfang.ignite_chance` (percent), `mechanics.crescent_bow.side_arrow_spread` (degrees) and `mechanics.scythe.replant_enabled`. The comments in `config.yml` list their defaults and ranges.

The generated `config.yml` contains the current settings and defaults for the installed plugin version. Missing default settings are added automatically while existing values are preserved. Run `/pepeforge reload` after making manual changes.

If `config.yml` contains invalid YAML, such as a tab used for indentation, PepeForge never overwrites it. The console shows the parser error with its line and column. On startup the plugin disables itself; on `/pepeforge reload` the reload is aborted and the previous configuration stays active. Until a reload succeeds, the configuration menu is unavailable and settings are not saved. Two recovery files are kept next to `config.yml`: `config.default.yml` holds the default settings of the installed version, and `config.last-good.yml` holds the last configuration that loaded successfully. A local language file with invalid YAML is also left unchanged, and `en_us` is used until it is fixed.

`/pepeforge reload` checks the new configuration and language files, including every item name and lore line, before it stops anything. If that check fails, the reload is aborted and the plugin keeps running unchanged. If the new configuration passes the check but cannot start, the previous configuration is started again. If even that fails, PepeForge items stay inactive and `/pepeforge` only accepts `reload`. In every case the sender sees the outcome and the console shows the cause. After a failed reload `config.yml` is not active, so the plugin does not save settings and the configuration menu is unavailable until a reload succeeds.

If `language` does not match a bundled or local language file, the plugin falls back to `en_us` and saves that value in the config.

Bundled `en_us.yml` and `pl_pl.yml` files in `plugins/PepeForge/lang` are refreshed from the installed plugin version at startup. When an existing file differs, PepeForge saves a versioned `.backup-*` copy before replacing it. Custom language files that are not bundled remain untouched.

### Statistics (bStats)

Pepe's Forge uses [bStats](https://bstats.org/) to collect anonymous usage data, including crafting and give counts and which items are disabled in the server configuration.
This helps guide the future development of the plugin. You can opt out using the **bStats metrics** button in `/pepeforge config`; the choice is saved and applies immediately without reloading the plugin. The button requires `pepeforge.config` (OP by default).

Alternatively, set `metrics.enabled: false` in `config.yml` and run `/pepeforge reload`. Enabling this option still respects the server-wide bStats setting in `plugins/bStats/config.yml`. This only controls bStats reporting; local crafting and give counts remain available.

## Commands

- `/pepeforge items` - Opens a menu of all enabled items; clicking an item gives it to you
- `/pepeforge config` - Opens an in-game GUI menu to toggle items and recipes
- `/pepeforge reload` - Reloads the plugin configuration
- `/pepeforge migration <on|pause|disable>` - Controls lazy legacy-item migration
- `/pepeforge give <item> <player>` - Gives an item to an online player when their inventory has room; failed deliveries are not counted in item-given statistics
- `/pepeforge setlevel <level>` - Sets the level of the Crimson Sword in your main hand (for debugging / testing)

Available item IDs for `/pepeforge give`:

```
- `crescent_bow`
- `crescent_spear`
- `crescent_khopesh`
- `chisel`
- `katana`
- `iron_wind_blade`
- `diamond_wind_blade`
- `netherite_wind_blade`
- `iron_greatsword`
- `diamond_greatsword`
- `netherite_greatsword`
- `iron_rapier`
- `diamond_rapier`
- `netherite_rapier`
- `ice_rapier`
- `iron_scythe`
- `diamond_scythe`
- `netherite_scythe`
- `crimson_sword`
- `solar_shield`
- `anchor`
- `throwing_knife`
- `stormcleaver`
- `emberfang`
- `obsidian_glaive`
```

## Permissions

- `pepeforge.give` - Use `/pepeforge give` (OP by default)
- `pepeforge.items` - Use `/pepeforge items` (OP by default)
- `pepeforge.config` - Use `/pepeforge config` (OP by default)
- `pepeforge.reload` - Use `/pepeforge reload` (OP by default)
- `pepeforge.migration` - Use `/pepeforge migration` (OP by default)
- `pepeforge.setlevel` - Use `/pepeforge setlevel <level>` (OP by default)

## Issues & Support

While I try to properly test all mechanics and gameplay interactions, some undiscovered edge cases, exploits or balancing problems may still happen.

If you run into any bugs or weird behavior, please open an issue on GitHub.

Suggestions, feedback and feature requests are always appreciated.

## Compatibility

- Minecraft 1.21.11 and 26.1+
- Two JARs: `mc1.21.11` (Java 21) for Minecraft 1.21.11 and `mc26.x` (Java 25) for Minecraft 26.1 and newer (checked against the Paper 26.1.2–26.3 APIs)
- Paper, Purpur, Spigot and Folia

Paper, Purpur and Folia provide the best experience when client-side item translations are enabled. Spigot and CraftBukkit use the server-side fallback text path. Plain CraftBukkit does not show action-bar progress or cooldown messages.

## Protection and Anti-Griefing

Pepe's Forge is developed with server protection, PvP and claim plugins in mind. Combat damage uses normal server damage events, so protection plugins may cancel those events; cancelled hits do not apply related weapon effects. Block grappling does not modify blocks.

This is based on standard server events rather than dedicated integrations with specific protection plugins. It does not guarantee complete compatibility with every protection or movement rule, and support for protection-sensitive mechanics may be expanded in future.

## License

MIT License - See [LICENSE.md](LICENSE.md)

---
