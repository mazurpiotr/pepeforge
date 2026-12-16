# Pepe's Forge Items

Detailed item and recipe reference for the current Pepe's Forge item set.

Listed values are the defaults. Each item's **Configurable** table lists what server administrators can change in `/pepeforge config` or `config.yml`, with the default value; item lore shows the configured values.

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

Replant order: Uses harvested seeds first, then inventory fallback.

**Configurable**

| Setting | Default |
|---------|---------|
| Automatic Replanting | On |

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
| Dash | Right-click to dash forward, once every 5 seconds. Not available while gliding with an Elytra. Available on all tiers. |

**Configurable**

| Setting | Default |
|---------|---------|
| Dash Cooldown | 5 seconds |
| Dash Strength | 1.5 |
| Dash While Gliding | Off |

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
| Momentum | Charged swings build up to 5 Momentum stages. A swing counts as charged once the attack cooldown is almost full. A quiet cue sound tells you when to swing next, about half a second after each swing. |
| Momentum Mode | In `WINDOW` mode, the next charged swing must follow shortly after the cue; the window opens a little before it. In `CONTINUOUS` mode, any charged swing made within the idle limit (1 second) keeps Momentum. |
| Reach | 4 blocks instead of the usual 3, for direct hits and area cuts |
| Sweeping Cut | Charged swings, including swings into the air and clicks on blocks, trigger a forward area attack with a wider arc at higher Momentum stages |
| Cleave | Direct hits also damage nearby targets |
| Defense | Active Momentum reduces incoming frontal damage |
| Projectile Resistance | From the first Momentum stage, projectiles do not knock you back |
| Micro Dash | From Momentum stage 2, every successful charged swing adds a short forward dash, whether or not it hits |
| Break Penalty | An uncharged swing, a late swing or a timeout ends Momentum and briefly applies Mining Fatigue |
| Two-Handed | Requires an empty off-hand for custom mechanics, and the off-hand arm swings along with each attack. |

**Configurable**

| Setting | Default |
|---------|---------|
| Momentum Mode | `WINDOW` |
| Momentum Cue Sound | On |
| Momentum Idle Limit (`CONTINUOUS` only) | 1 second |
| Projectile Knockback Immunity | On |
| Swing Micro Dash | On |
| Micro Dash Strength | 0.15 |
| Two-Handed Rule | On |

**Crafting** (Shaped Recipe):

![Greatsword](media/receipes/pepeforge_greatsword.gif)

Netherite upgrade uses Smithing Table with Diamond Greatsword + Netherite Ingot.

## Rapier

Fast swords combining precise thrusts with sweeping cuts.

| Tier | Attack Damage (HP) |
|------|--------------------|
| **Iron Rapier** | 5 |
| **Diamond Rapier** | 6 |
| **Netherite Rapier** | 7 |
| **Ice Rapier** | 8 → 4 as the blade wears |

| Feature | Details |
|---------|---------|
| Controls | Left-click to attack. Sneak + right-click to switch between Thrust and Cut. |
| Thrust | The mode of a new rapier. Hits a single target with 3.75-block reach. |
| Cut | Sweeping cuts with normal sword reach. |
| Attack Speed | 1.8 attacks per second. |
| Frontal Bonus | Off unless enabled by the server. Then Thrust deals 20% more damage at 90% or greater attack charge within the target's front 120-degree cone. |

**Ice Rapier** has **96 durability points** and applies freezing (freeze meter 200) with both Thrust and Cut. Its damage falls from 8 to 4 HP as the blade wears.

**Configurable**

| Setting | Default |
|---------|---------|
| Iron / Diamond / Netherite Damage | 5 / 6 / 7 HP |
| Attack Speed | 1.8 attacks per second |
| Frontal Bonus | Off |
| Frontal Damage Bonus | 20% |
| Frontal Cone | 120 degrees |
| Ice Rapier Maximum / Minimum Damage | 8 / 4 HP |
| Ice Rapier Maximum Durability | 96 |
| Ice Rapier Freeze Meter | 200 |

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
| Arrows | Fires a 3-arrow crescent spread (center + 2 sides). The side arrows fly 6 degrees off center. |
| Ammo | Consumes 1 arrow per volley |
| Visual | Subtly shimmers under moonlight |

**Configurable**

| Setting | Default |
|---------|---------|
| Side Arrow Spread | 6 degrees |

**Crafting** (Shaped Recipe):

![Crescent Bow](media/receipes/pepeforge_crescent_bow.png)

## 🔱 Crescent Spear

Moon-themed melee weapon with an armed follow-up burst.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |

| Feature | Details |
|---------|---------|
| Charge | Each successful attack on a mob or player adds a charge; 5 charges fill it. Partial charge loses one charge every 2 seconds; full charge stays ready until used. |
| Active | The next melee hit at full charge triggers 2 rapid follow-up attacks. The final hit lightly knocks the target back and upward |
| Visual | Subtly shimmers under moonlight |

**Configurable** (in `config.yml` only)

| Setting | Default |
|---------|---------|
| Required charges | 5 |
| Follow-up attacks | 2 |

**Crafting** (Shaped Recipe):

![Crescent Spear](media/receipes/pepeforge_crescent_spear.png)

## 🌙 Crescent Khopesh

Moon-themed melee weapon with a lunar slash and temporary shield.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 6 |

| Feature | Details |
|---------|---------|
| Moonstrike | Every third hit on a mob or player deals 2.4 damage to other enemies nearby. In **Sweep** mode, a crescent arc cuts enemies just in front of you; in **Wave** mode, a moonlit wave travels forward and hits enemies in its path. |
| Shield | Each mob or player hit by Moonstrike, including the target of the triggering hit, grants 0.5 shield HP, up to 4 HP. The shield lasts 4 seconds after the last gain. |

**Configurable**

| Setting | Default |
|---------|---------|
| Required Hits | 3 |
| Moonstrike Mode | Sweep |
| Sweep Width / Forward Reach | 3 / 2 blocks |
| Wave Width / Range | 2.8 / 4.5 blocks |
| Wave Speed | 0.65 blocks per tick |
| Shield Limit | 4 HP |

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
| Attack Range Bonus | +0.5 blocks |

| Feature | Details |
|---------|---------|
| Parry | Right-click to block melee attacks and projectiles from the front. A parry can be used again after 2 seconds. |
| Reflection | Arrows, snowballs, eggs, llama spit, fireballs and wind charges are reflected back in your look direction. Reflected ender pearls still teleport their thrower. Tridents, potions, shulker bullets, wither skulls and other projectiles are only blocked, so tridents stay with their owner. |
| Counterattack | Successful melee parries deal 1 damage and knock the attacker back. |
| Two-Handed | Requires an empty off-hand, and the off-hand arm swings along with each attack. |

**Configurable**

| Setting | Default |
|---------|---------|
| Parry Cooldown | 2 seconds |
| Two-Handed Rule | On |

**Crafting** (Shaped Recipe):

![Katana](media/receipes/pepeforge_katana.png)

## ☀️ Solar Shield

A legendary sun-blessed shield that charges passively in strong sky light.
*Ancient Cities were not always shrouded in darkness...*

| Feature | Details |
|---------|---------|
| Capacity | Holds up to 3 charges. In strong sunlight, each charge takes up to 15 seconds to gain; darkness discharges each charge over 20 seconds. |
| Passive Charging | Charges in strong daylight in either hand or dropped on the ground. |
| Retaliation | When the shield stops a melee hit, 1 of its charges sets the attacker on fire for 4 seconds and triggers a 2-second blinding flashbang; mobs also lose their target and are slowed. Hits that get past the shield and area or aura damage do not trigger it. Where protection forbids igniting the attacker, nothing happens and no charge is spent. With a shield in each hand, the main-hand one blocks. |
| Discharge | Loses charges in darkness and shade, in either hand or on the ground, and slowly while kept elsewhere in the inventory. |
| Rarity | Legendary |

**Configurable**

| Setting | Default |
|---------|---------|
| Charge Time | 15 seconds |
| Retaliation Fire | 4 seconds |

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
| Experience Source | Damage dealt to mobs and players. Armor stands grant no experience or lifesteal, and the Crimson Aura ignores them. |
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

**Configurable**

| Setting | Default |
|---------|---------|
| Experience Multiplier (experience each level requires) | 1.0 |

## ⚓ Anchor

A heavy, slow-swinging marine weapon with crowd-control capability and a grappling-hook active utility.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 8 |

| Feature | Details |
|---------|---------|
| Snare | Melee attacks lock the target in place for 2 seconds and prevent jumping, wrapping their feet in a visual coral display. The same target can be snared again after 5 seconds. |
| Hook | Right-click launches the anchor as a projectile with a 20-block range, once every 5 seconds. Each player can have only one anchor in flight at a time. Hitting a block pulls you to it. Hitting a living entity deals 1 damage and can pull you and the target together. Shield blocks still allow pulling. The anchor returns after the flight; if the inventory cannot hold it, it drops at the impact or logout location. |

**Configurable**

| Setting | Default |
|---------|---------|
| Snare Passive | On |
| Snare Duration | 2 seconds |
| Snare Cooldown | 5 seconds |
| Hook Ability | On |
| Hook Cooldown | 5 seconds |
| Range | 20 blocks |

**Crafting** (Shaped Recipe):

![Anchor](media/receipes/pepeforge_anchor.png)

## 🗡️ Throwing Knife

A consumable ranged weapon that's perfect for finishing off fleeing enemies or opening a fight from a distance.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |

| Feature | Details |
|---------|---------|
| Throwing | Right-click to throw one knife from the stack, once every 0.4 seconds. |

**Configurable**

| Setting | Default |
|---------|---------|
| Damage | 5 HP |
| Throw Cooldown | 0.4 seconds |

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
| Static Charge | Each successful attack on a mob or player adds a charge; 5 charges fill it. Partial charge loses one charge every 2 seconds; full charge stays ready until used. |
| Thunder Leap | Right-click while grounded at full charge to launch upward. Landing creates an 8-block, 6-damage knockback shockwave and lightning strikes. A blocked ceiling triggers the impact immediately. |
| Protection | Shockwave damage respects region and PvP protection and never ignites blocks. |

**Configurable**

| Setting | Default |
|---------|---------|
| Required Charges | 5 |
| Jump Multiplier | 1.5 |
| Charge Decay | 2 seconds |

**Crafting** (Shaped Recipe):

![Stormcleaver](media/receipes/pepeforge_stormcleaver.png)

## 🔥 Emberfang

A blade of hardened magma that burns both its targets and careless wielders.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 5 |
| Attack Range Bonus | +0.25 blocks |

| Feature | Details |
|---------|---------|
| Ember Strike | Strikes deal 4 additional fire damage. Fire Protection on the target's armor reduces it, and Fire Resistance blocks it. |
| Ignition | Strikes have a 5% chance to set the target ablaze for 2 seconds. |
| Two-Handed | Off unless enabled by the server. Then Ember Strike and Ignition require an empty off-hand, and the off-hand arm swings along with each attack. |
| Self-Burn | Burns its wielder for ½ heart per second unless they wear at least one armor piece enchanted with **Fire Protection**. |

**Configurable**

| Setting | Default |
|---------|---------|
| Bonus Fire Damage | 4 HP |
| Ignite Chance | 5% |
| Two-Handed Rule | Off |

**Crafting** (Shaped Recipe):

![Emberfang](media/receipes/pepeforge_emberfang.png)

## Obsidian Glaive

A two-handed obsidian polearm combining sweeping strikes with a piercing thrust.

| Stat | Value |
|------|-------|
| Attack Damage (HP) | 7 |

| Feature | Details |
|---------|---------|
| Combo | Cut → Cut → Thrust. Resets after 8 seconds without a successful hit or when unequipped. |
| Cut | Sweeps nearby targets within a 4-block range. Targets closer than the 1.5-block close range take 30% damage with extra knockback. Cut knockback respects knockback resistance. |
| Thrust | Pierces enemies in a line up to 4.5 blocks, with no minimum range. Targets hit by Thrust are briefly lifted off the ground. |
| Two-Handed | Requires an empty off-hand for custom mechanics and extended reach, and the off-hand arm swings along with each attack. Occupying the off-hand resets the combo. |

**Configurable**

| Setting | Default |
|---------|---------|
| Damage | 7 HP |
| Thrust Attack (without it the combo is Cut → Cut → Cut) | On |
| Thrust Lift | On |
| Two-Handed Rule | On |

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
