# Pepe's Forge Items

Detailed item and recipe reference for the current Pepe's Forge item set.

Unless stated otherwise, listed values are the default values. Server administrators can override values marked as configurable in `config.yml` or `/pepeforge config`; item lore shows the configured values.

## Table of Contents

- [Chisel](#-chisel)
- [Scythe](#-scythe)
- [Wind Blade](#️-wind-blade)
- [Greatsword](#️-greatsword)
- [Rapier](#rapier)
- [Crescent Bow](#-crescent-bow)
- [Crescent Spear](#-crescent-spear)
- [Crescent Khopesh](#-crescent-khopesh)
- [Katana](#️-katana)
- [Solar Shield](#️-solar-shield)
- [Crimson Sword](#-crimson-sword)
- [Anchor](#-anchor)
- [Throwing Knife](#-throwing-knife)
- [Stormcleaver](#-stormcleaver)
- [Emberfang](#-emberfang)
- [Obsidian Glaive](#obsidian-glaive)
- [Repair and Combining](#repair-and-combining)
- [Give Names](#give-names)

## 🪚 Chisel

Decorative utility tool for cycling supported block variants.

| Feature | Details |
|---------|---------|
| Use | Right-click a supported block to advance one decorative variant |
| Reverse | Sneak + right-click to cycle backward |
| Protection | Works only where you are allowed to place blocks; a refused conversion leaves the block unchanged and costs no durability |

**Crafting** (Shaped Recipe):

![Chisel](media/receipes/pepeforge_chisel.png)

## 🌾 Scythe

Farming tool for harvesting ripe crops and replanting them automatically.

| Tier | Harvest Area | Effect |
|------|--------------------|--------|
| **Iron Scythe** | 3×3 | Harvests ripe crops, replants from drops |
| **Diamond Scythe** | 5×5 | Harvests ripe crops, replants from drops |
| **Netherite Scythe** | 7×7 | Harvests ripe crops, replants from drops |

**Supported Crops**:
- Wheat
- Carrots
- Potatoes
- Beetroots
- Nether Wart

Replant order: Uses harvested seeds first, then inventory fallback. Replanting is on by default and can be turned off; harvesting is unaffected.

**Crafting** (Shaped Recipe):

![Scythe](media/receipes/pepeforge_scythe.gif)

Netherite upgrade uses Smithing Table with Diamond Scythe + Netherite Ingot.

## ⚔️ Wind Blade

Elemental melee weapons with speed effects.

| Tier | Attack Damage (HP) | Effect |
|------|--------------------|--------|
| **Iron Wind Blade** | 5 | Speed I for 2 seconds on hit |
| **Diamond Wind Blade** | 6 | Speed I while holding |
| **Netherite Wind Blade** | 7 | Speed I while holding + Speed II for 3 seconds on hit |

| Feature | Details |
|---------|---------|
| Dash | Right-click to activate a dash ability. Default cooldown: 5 seconds and strength: 1.5. Dash cooldown, strength and gliding behavior (disabled by default) are configurable. Available on all tiers. |

**Crafting** (Shaped Recipe):

![Wind Blade](media/receipes/pepeforge_wind_blade.gif)

Netherite upgrade uses Smithing Table with Diamond Wind Blade + Netherite Ingot.

## ⚔️ Greatsword

Two-handed Momentum weapons for extended reach, widening area cuts, and space control. Area cuts land without aiming directly at a target.

| Tier | Attack Damage (HP) | Effect |
|------|--------------------|--------|
| **Iron Greatsword** | 6 | Same Momentum mechanics, lower damage |
| **Diamond Greatsword** | 7 | Same Momentum mechanics, higher damage |
| **Netherite Greatsword** | 8 | Same Momentum mechanics, highest damage |

| Feature | Details |
|---------|---------|
| Momentum | Charged swings build up to 5 Momentum stages. A swing counts as charged once the attack cooldown is almost full. A quiet cue sound tells you when to swing next, about half a second after each swing; it can be turned off in `/pepeforge config` |
| Momentum Mode | By default (`WINDOW`), the next charged swing must follow shortly after the cue; the window opens a little before it. The optional `CONTINUOUS` mode keeps Momentum for any charged swing made before the idle limit (1 second by default) |
| Sweeping Cut | Charged swings, including swings into the air and clicks on blocks, trigger a forward area attack with a wider arc at higher Momentum stages |
| Cleave | Direct hits also damage nearby targets |
| Line of Sight | Area attacks do not pass through solid blocks and respect normal damage immunity after a hit |
| Defense | Active Momentum reduces incoming frontal damage |
| Projectile Resistance | Enabled by default from the first Momentum stage; whether projectile knockback is ignored is configurable |
| Micro Dash | Enabled by default. From Momentum stage 2, every successful charged swing adds a short forward dash, whether or not it hits; the enabled state and default strength of 0.15 are configurable |
| Break Penalty | An uncharged swing, a late swing or a timeout ends Momentum and briefly applies Mining Fatigue |
| Two-Handed | By default requires an empty off-hand for custom mechanics, and the off-hand arm swings along with each attack. The rule can be turned off. |
| Heavy Swing | The swing animation is slower than a sword's |

**Crafting** (Shaped Recipe):

![Greatsword](media/receipes/pepeforge_greatsword.gif)

Netherite upgrade uses Smithing Table with Diamond Greatsword + Netherite Ingot.

## Rapier

Fast swords combining precise thrusts with sweeping cuts.

| Tier | Default Attack Damage (HP) |
|------|----------------------------|
| **Iron Rapier** | 5 |
| **Diamond Rapier** | 6 |
| **Netherite Rapier** | 7 |
| **Ice Rapier** | 8 → 4 as the blade wears |

The Rapier tier damage values in the table are defaults and are configurable.

| Feature | Details |
|---------|---------|
| Controls | Left-click to attack. Sneak + right-click to switch between Thrust and Cut. |
| Thrust | Default mode. Hits a single target with 3.75-block reach. |
| Cut | Sweeping cuts with normal sword reach. |
| Off-hand | Allows an off-hand shield; ordinary right-click uses it. |
| Attack Speed | Default: 1.8 attacks per second. Configurable. |
| Frontal Bonus | Disabled by default. When enabled, Thrust gains the default 20% damage bonus at 90% or greater attack charge within the target's front 120-degree cone. Whether it is enabled, the bonus and the cone are configurable. |

**Ice Rapier** has **96 durability points** by default and applies freezing with both Thrust and Cut. Its default damage range is 8 → 4 HP and its default freeze-meter value is 200; damage endpoints, maximum durability and freeze meter are configurable.

**Crafting** (Shaped Recipe):

|   |   |   |
|---|---|---|
| Empty | Empty | Empty |
| Stick | Iron Ingot | Iron Ingot |
| Empty | Empty | Empty |

The Diamond Rapier uses Diamonds and the Ice Rapier uses Ice in place of the Iron Ingots.

Netherite upgrade uses Smithing Table with Diamond Rapier + Netherite Ingot.

### 🎑 Shared Crescent Rules

The following rules apply only to Crescent Bow, Crescent Spear and Crescent Khopesh: each deals 1 less damage during the day and 2 bonus damage at night under open sky, when a faint pale glow circles the hand that holds it.

## 🏹 Crescent Bow

Moon-themed ranged weapon that fires a three-arrow volley.

| Feature | Details |
|---------|---------|
| Arrows | Fires a 3-arrow crescent spread (center + 2 sides). The side arrows fly 6 degrees off center by default; the spread is configurable. |
| Ammo | Consumes 1 arrow per volley |
| Visual | Subtly shimmers under moonlight |

**Crafting** (Shaped Recipe):

![Crescent Bow](media/receipes/pepeforge_crescent_bow.png)

## 🔱 Crescent Spear

Moon-themed melee weapon with an armed follow-up burst.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |

| Feature | Details |
|---------|---------|
| Charge | Each successful attack on a mob or player adds a charge. Default: 5 charges required; the required charges are configurable. Partial charge loses one charge every 2 seconds; full charge stays ready until used. |
| Active | The next melee hit at full charge triggers 2 rapid follow-up attacks by default; the active hit count is configurable. The final hit lightly knocks the target back and upward |
| Visual | Subtly shimmers under moonlight |

**Crafting** (Shaped Recipe):

![Crescent Spear](media/receipes/pepeforge_crescent_spear.png)

## 🌙 Crescent Khopesh

Moon-themed melee weapon with a lunar slash and temporary shield.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 6 |

| Feature | Details |
|---------|---------|
| Moonstrike | Every third hit on a mob or player by default unleashes a lunar slash. The hit count, mode and slash geometry are configurable. |
| Shield | Each accepted mob or player target grants 0.5 shield HP, up to 4 HP by default, for 4 seconds. The shield limit is configurable. |

**Crafting** (Shaped Recipe):

| | | |
|---|---|---|
| Empty | Amethyst Shard | Empty |
| Phantom Membrane | Amethyst Shard | Phantom Membrane |
| Empty | Stick | Empty |

## 🗡️ Katana

Two-handed parry weapon with increased attack reach.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |
| Attack Range Bonus | +0.75 blocks |

| Feature | Details |
|---------|---------|
| Parry | Right-click to block melee attacks and projectiles from the front. A parry can be used again after 2 seconds by default; the cooldown is configurable. |
| Reflection | Arrows, snowballs, eggs, llama spit, fireballs and wind charges are reflected back in your look direction. Reflected ender pearls still teleport their thrower. Tridents, potions, shulker bullets, wither skulls and other projectiles are only blocked, so tridents stay with their owner. |
| Counterattack | Successful melee parries deal 1 damage and knock the attacker back. |
| Two-Handed | By default requires an empty off-hand, and the off-hand arm swings along with each attack. The rule can be turned off. |

**Crafting** (Shaped Recipe):

![Katana](media/receipes/pepeforge_katana.png)

## ☀️ Solar Shield

A legendary sun-blessed shield that charges passively in strong sky light.
*Ancient Cities were not always shrouded in darkness...*

| Feature | Details |
|---------|---------|
| Capacity | Holds up to 3 charges. In strong sunlight, each charge takes up to 15 seconds to gain (configurable); darkness discharges each charge over 20 seconds. |
| Passive Charging | Charges in strong daylight in either hand or dropped on the ground. |
| Retaliation | When the shield stops a melee hit, 1 of its charges sets the attacker on fire for 4 seconds (configurable) and triggers a 2-second blinding flashbang; mobs also lose their target and are slowed. Hits that get past the shield and area or aura damage do not trigger it. Where protection forbids igniting the attacker, nothing happens and no charge is spent. With a shield in each hand, the main-hand one blocks. |
| Discharge | Loses charges in darkness and shade, in either hand or on the ground, and slowly while kept elsewhere in the inventory. |
| Rarity | Legendary |

**Crafting** (Shaped Recipe):

![Solar Shield](media/receipes/pepeforge_solar_shield.png)

## 🩸 Crimson Sword

A legendary weapon that grows stronger through combat, feeding on the blood of its enemies.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 7 |

| Feature | Details |
|---------|---------|
| Acquisition | Boss Drop / Quest Reward |
| Experience Source | Damage dealt to mobs and players. Armor stands grant no experience or lifesteal, and the Crimson Aura ignores them. The experience rate is configurable. |
| Passive Scaling | +1% Damage per weapon level (up to +30% at level 30) |

**Progression**:

| Level | Effect |
|-------|--------|
| **5** | Lifesteal: 3% of damage dealt. |
| **10** | Crimson Aura (10s): Drains 1 HP/s from entities within 2.5 blocks. |
| **15** | Lifesteal: 6% of damage dealt. |
| **20** | Crimson Aura (20s): Drains 2 HP/s from entities within 2.5 blocks. |
| **25** | Lifesteal: 10% of damage dealt. |
| **30** | Crimson Aura (30s): Drains 3 HP/s from entities within 2.5 blocks. |

## ⚓ Anchor

A heavy, slow-swinging marine weapon with crowd-control capability and a grappling-hook active utility.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 8 |

| Feature | Details |
|---------|---------|
| Snare | Melee attacks temporarily lock the target in place and prevent jumping, wrapping their feet in a visual coral display. Default duration: 2 seconds; default cooldown: 5 seconds. Duration, cooldown and availability are configurable. |
| Hook | Right-click launches the anchor as a projectile. Default range: 20 blocks and cooldown: 5 seconds; range, cooldown and availability are configurable. Each player can have only one anchor in flight at a time. Hitting a block pulls you to it. Hitting a living entity deals 1 damage and can pull you and the target together. Shield blocks still allow pulling. The anchor returns after the flight; if the inventory cannot hold it, it drops at the impact or logout location. |

**Crafting** (Shaped Recipe):

![Anchor](media/receipes/pepeforge_anchor.png)

## 🗡️ Throwing Knife

A consumable ranged weapon that's perfect for finishing off fleeing enemies or opening a fight from a distance.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |

| Feature | Details |
|---------|---------|
| Throwing | Right-click to throw one knife from the stack. The cooldown is 0.4 seconds; damage and cooldown are configurable. |

**Crafting** (Shaped Recipe):

![Throwing Knife](media/receipes/pepeforge_throwing_knife.png)

The recipe produces 4 knives. `/pepeforge give` and the items menu hand out a full stack of 16 knives.

## ⚡ Stormcleaver

A legendary diamond axe with an aggressive charge-and-leap combat loop.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 9 |

| Feature | Details |
|---------|---------|
| Static Charge | Each successful attack on a mob or player adds a charge. Default: 5 charges required and a 2-second decay interval; both the required charges and decay interval are configurable. Partial charge slowly decays; full charge stays ready until used. |
| Thunder Leap | Right-click while grounded at full charge to launch upward. Default jump velocity multiplier: 1.5; it is configurable. Landing creates an 8-block, 6-damage knockback shockwave and lightning strikes. A blocked ceiling triggers the impact immediately. |
| Protection | Shockwave damage respects region and PvP protection and never ignites blocks. |

**Crafting** (Shaped Recipe):

![Stormcleaver](media/receipes/pepeforge_stormcleaver.png)

## 🔥 Emberfang

A blade of hardened magma that burns both its targets and careless wielders.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |

| Feature | Details |
|---------|---------|
| Ember Strike | Strikes deal the default additional 4 fire damage; the fire damage is configurable and target defenses can reduce the bonus. |
| Ignition | Strikes have a 5% chance to set the target ablaze for 2 seconds; the chance is configurable. |
| Two-Handed | Off by default. When turned on, Ember Strike and Ignition require an empty off-hand, and the off-hand arm swings along with each attack. |
| Self-Burn | Burns its wielder unless they wear at least one armor piece enchanted with **Fire Protection**. |

**Crafting** (Shaped Recipe):

![Emberfang](media/receipes/pepeforge_emberfang.png)

## Obsidian Glaive

A two-handed obsidian polearm combining sweeping strikes with a piercing thrust.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 7 by default; configurable |

| Feature | Details |
|---------|---------|
| Combo | Cut → Cut → Thrust. Resets after 8 seconds without a successful hit or when unequipped. |
| Cut | Sweeps nearby targets within a 4-block range. Targets closer than the 1.5-block close range take 30% damage with extra knockback. Cut knockback respects knockback resistance. |
| Thrust | Pierces enemies in a line up to 4.5 blocks, with no minimum range. Targets hit by Thrust are briefly lifted off the ground. Thrust and the lift can be disabled independently in the configuration. |
| Two-Handed | By default requires an empty off-hand for custom mechanics and extended reach, and the off-hand arm swings along with each attack. Occupying the off-hand resets the combo. The rule can be turned off. |

**Crafting** (Shaped Recipe):

|   |   |   |
|---|---|---|
| Empty | Obsidian | Obsidian |
| Empty | Iron Ingot | Obsidian |
| Stick | Empty | Empty |

The mirrored layout also works.

## Repair and Combining

An anvil or grindstone combines a Pepe's Forge item only with another copy of the same item. Renaming and enchanted books work as usual. Items repair with their base material unless listed below.

| Item | Repair Material |
|------|-----------------|
| Ice Rapier | Ice |
| Crescent Bow, Crescent Spear, Crescent Khopesh | Amethyst Shard |
| Obsidian Glaive | Obsidian |
| Emberfang | Magma Block |
| Stormcleaver | Iron Ingot |
| Solar Shield | Gold Ingot |
| Crimson Sword | None |

The custom repair materials need Paper or a fork of it. On Spigot, items repair with the material of their vanilla base item.

## Give Names

The `/pepeforge give` command and its available item IDs are documented in the [Commands section of `README.md`](README.md#commands).
