<div align="center">

# Pepe's Forge
![License](https://img.shields.io/github/license/mazurpiotr/pepeforge?style=for-the-badge)
![Version](https://img.shields.io/badge/version-1.5.2-blue?style=for-the-badge)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11+-brightgreen?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21%20%7C%2025-orange?style=for-the-badge)
![Platform](https://img.shields.io/badge/Platform-Paper%20%7C%20Purpur%20%7C%20Spigot%20%7C%20Folia-fuchsia?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active_Development-yellow?style=for-the-badge)

A Paper, Purpur, Spigot and Folia plugin adding custom weapons and tools to Minecraft servers.

---
</div>

## Features

See [ITEMS.md](ITEMS.md) for the full item and recipe list.

## Installation

1. Download the JAR matching your server's Minecraft release from [Releases](../../releases).
2. Make sure the server uses the Java runtime required by that release.
3. Place the JAR in your server's `plugins/` folder and start the server once: `pepeforge-X.Y.Z-mc1.21.11.jar` for Minecraft 1.21.11, or `pepeforge-X.Y.Z-mc26.x.jar` for Minecraft 26.1 and newer.
4. Configure Resource Pack delivery as described below.
5. Restart the server or run `/pepeforge reload` after changing the configuration.

## Resource Pack Installation

Since 1.2.0 Pepe's Forge uses Minecraft's modern `item_model` system. The plugin supports **Paper**, **Purpur**, **Spigot** and **Folia** on Minecraft 1.21.11+.

The matching Resource Pack is required for custom item models and complete item presentation. Download it from [GitHub Releases](https://github.com/mazurpiotr/pepeforge/releases).

### Resource Pack Delivery

Resource Pack delivery supports two modes. `MANAGER` is the default and leaves delivery to an external Resource Pack manager:

```yaml
resource_pack:
  mode: MANAGER
```

In `GITHUB` mode, Pepe's Forge sends the Resource Pack directly from GitHub Releases:

```yaml
resource_pack:
  mode: GITHUB
```

On first startup in `GITHUB` mode, Pepe's Forge creates `plugins/PepeForge/resource-pack.properties` with the release URL and SHA-1. After an upgrade, a file with the standard release URL is updated automatically and the old one is saved as `.backup-<version>`. Edit this file to use a different Resource Pack URL; a custom URL is never replaced.

### Language Support

English (`en_us`), Polish (`pl_pl`) and German (`de_de`) are bundled. Set `language` for plugin messages and `translations.server_language` for fallback item text in `config.yml`. Unknown languages fall back to `en_us`.

On Paper, Purpur and Folia, item names and descriptions can follow each player's Minecraft client language when client-side translations are enabled. The Resource Pack must be loaded for this feature; otherwise, players may see raw translation keys such as `item.pepeforge.katana.name`.

Spigot and CraftBukkit use the server-side language fallback configured by the administrator and do not provide client-side translations.

Bundled files in `plugins/PepeForge/lang` are refreshed on startup, with changed files backed up as `.backup-*`. Use a separate language code for custom translations; custom language files remain untouched.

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

Use `/pepeforge config` to enable items, manage recipes and adjust supported mechanics, or edit `plugins/PepeForge/config.yml`. Menu changes are saved automatically. Run `/pepeforge reload` after changing settings; some changes only take effect after a reload.

Disabling an item also disables its recipes. Enabled items can have their recipes disabled separately; for netherite tiers this switch, shown as the upgrade, controls the smithing upgrade. The menu shows setting defaults and allowed ranges; `config.yml` lists the available options. See [ITEMS.md](ITEMS.md) for item mechanics, configurable values and recipes.

Updates add missing default settings while preserving existing values. Invalid setting values are reported in the console. If YAML is malformed or a reload fails, check the console, correct the configuration and run `/pepeforge reload` again. Invalid YAML files are left untouched; `config.default.yml` and `config.last-good.yml` are available beside `config.yml` for recovery.

### Statistics (bStats)

Pepe's Forge uses [bStats](https://bstats.org/) for anonymous usage statistics, including crafting and give counts and disabled items. Opt out with the **bStats metrics** button in `/pepeforge config`, or set `metrics.enabled: false` in `config.yml` and run `/pepeforge reload`.

## Commands

- `/pepeforge items` - Opens a menu of all enabled items; clicking an item gives it to you
- `/pepeforge config` - Opens an in-game menu for items, recipes and supported mechanics
- `/pepeforge reload` - Reloads the plugin configuration
- `/pepeforge migration <on|pause|disable>` - Controls lazy legacy-item migration
- `/pepeforge give <item> <player>` - Gives an item to an online player when their inventory has room
- `/pepeforge setlevel <level>` - Sets the level of the Crimson Sword in your main hand (for debugging / testing)

<details>
<summary>Available item IDs for /pepeforge give</summary>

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

</details>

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
