# Pepe's Forge Items

Choose an item, learn its controls and find its crafting recipe below.

All values below are **plugin defaults**. Servers can change the settings listed under each item; item lore shows configured values.

In Minecraft, **1 ❤️ = 2 HP**.

## Choose an Item

| Item | What it offers |
| --- | --- |
| [⚒️ Chisel](#chisel) | Cycle decorative block variants. |
| [🌾 Scythe](#scythe) | Harvest and replant an area of crops. |
| [🪽 Wind Blade](#wind-blade) | Gain speed and dash forward. |
| [🗡 Greatsword](#greatsword) | Time your swings for wider attacks and frontal defense. |
| [🗡️ Rapier](#rapier) | Switch between precise thrusts and sweeping cuts. |
| [🏹 Crescent Bow](#crescent-bow) | Fire a three-arrow volley. |
| [🔱 Crescent Spear](#crescent-spear) | Charge a burst of follow-up attacks. |
| [🌙 Crescent Khopesh](#crescent-khopesh) | Release lunar slashes and gain a temporary shield. |
| [🗡️ Katana](#katana) | Parry, reflect projectiles and counterattack. |
| [☀️ Solar Shield](#solar-shield) | Store sunlight to retaliate against melee attackers. |
| [🩸 Crimson Sword](#crimson-sword) | Level up a weapon with lifesteal and a draining aura. |
| [⚓ Anchor](#anchor) | Snare enemies and grapple toward blocks or targets. |
| [🗡️ Throwing Knife](#throwing-knife) | Throw consumable blades. |
| [⚡ Stormcleaver](#stormcleaver) | Build charges for a leap and landing shockwave. |
| [🔥 Emberfang](#emberfang) | Deal extra fire damage while managing self-burn. |
| [⬛ Obsidian Glaive](#obsidian-glaive) | Chain sweeping cuts into a piercing thrust. |

Also see [shared Crescent rules](#crescent-weapons), [repair and combining](#repair-and-combining), and [item commands](#item-commands).

Server administrators can change **Server settings** through `/pepeforge config` or `config.yml`, except where marked `config.yml` only. See the [configuration guide](README.md#configuration) for administration details.

<a id="chisel"></a>

## 🪚 Chisel

Cycle decorative block variants without replacing them by hand.

**Use:** Right-click a supported block to advance one variant. Sneak + right-click to go backward.

**Requirement:** You must be allowed to place blocks at that location. A refused conversion leaves the block unchanged and costs no durability.

**Crafting** (shaped recipe):

![Chisel](media/receipes/pepeforge_chisel.png)

<a id="scythe"></a>

## 🌾 Scythe

Harvest an area of ripe crops and replant as you go.

| Tier | Harvest Area |
| --- | --- |
| Iron Scythe | 3×3 |
| Diamond Scythe | 5×5 |
| Netherite Scythe | 7×7 |

**Use:** Break a ripe, supported crop with the Scythe in your main hand to harvest the surrounding area.

Works with **Wheat, Carrots, Potatoes, Beetroots and Nether Wart**. Replanting uses harvested seeds first, then seeds from your inventory.

**Crafting** (shaped recipe):

![Scythe](media/receipes/pepeforge_scythe.gif)

Netherite upgrade uses Smithing Table with Diamond Scythe + Netherite Ingot.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Automatic Replanting | On |

</details>

<a id="wind-blade"></a>

## ⚔️ Wind Blade

Elemental swords that grant speed and let you dash forward.

| Tier | Attack Damage (HP) | Effect |
| --- | --- | --- |
| Iron Wind Blade | 5 | Speed I for 2 seconds on hit |
| Diamond Wind Blade | 6 | Speed I while holding |
| Netherite Wind Blade | 7 | Speed I while holding + Speed II for 3 seconds on hit |

**Use:** Right-click to dash, once every **5 seconds**, on any tier.

**Restriction:** Dashing is unavailable while gliding with an Elytra.

**Crafting** (shaped recipe):

![Wind Blade](media/receipes/pepeforge_wind_blade.gif)

Netherite upgrade uses Smithing Table with Diamond Wind Blade + Netherite Ingot.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Dash Cooldown | 5 seconds |
| Dash Strength | 1.5 |
| Dash While Gliding | Off |

</details>

<a id="greatsword"></a>

## ⚔️ Greatsword

Build Momentum with timed swings to widen your attacks and control the space in front of you.

| Tier | Attack Damage (HP) |
| --- | --- |
| Iron Greatsword | 6 |
| Diamond Greatsword | 7 |
| Netherite Greatsword | 8 |

| Stat | Value |
| --- | --- |
| Attack Range | 4.0 blocks |
| Sweeping Cut Range | 4.0 blocks |

**Use:** Swing when the attack cooldown is almost full. A quiet cue tells you when to swing next, about half a second after each swing.

**Requirement:** Keep your off-hand empty for custom mechanics. Both arms swing with each attack.

All tiers share the same Momentum mechanics.

**Building Momentum**

Charged swings build up to **5 stages**. In the initial `WINDOW` mode, follow the cue promptly; the timing window opens a little before the sound. An uncharged swing, a late swing or a timeout ends Momentum and briefly applies Mining Fatigue.

If the server selects `CONTINUOUS` mode, any charged swing within the **1-second** idle limit keeps Momentum.

**What Momentum gives you**

- **Sweeping Cut:** Charged swings attack an area in front of you, with a wider arc at higher stages. Swings into the air and clicks on blocks also trigger the cut; you do not need to aim directly at a target.
- **Cleave:** Direct hits also damage nearby targets.
- **Defense:** Active Momentum reduces frontal damage. From stage 1, projectiles no longer knock you back.
- **Micro Dash:** From stage 2, each successful charged swing adds a short forward dash, even if it hits nothing.

**Crafting** (shaped recipe):

![Greatsword](media/receipes/pepeforge_greatsword.gif)

Netherite upgrade uses Smithing Table with Diamond Greatsword + Netherite Ingot.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Momentum Mode | `WINDOW` |
| Momentum Cue Sound | On |
| Momentum Idle Limit (`CONTINUOUS` only) | 1 second |
| Projectile Knockback Immunity | On |
| Swing Micro Dash | On |
| Micro Dash Strength | 0.15 |
| Two-Handed Rule | On |

</details>

## Rapier

Switch between a precise thrust and a sweeping cut.

| Tier | Attack Damage (HP) |
| --- | --- |
| Iron Rapier | 5 |
| Diamond Rapier | 6 |
| Netherite Rapier | 7 |
| Ice Rapier | 8 → 4 as the blade wears |

| Stat | Value |
| --- | --- |
| Attack Range (Thrust) | 3.75 blocks |
| Attack Range (Cut) | Normal sword range |
| Attack Speed | 1.8 attacks per second |

**Use:** Left-click to attack. **Sneak + right-click** to switch modes.

| Mode | Effect |
| --- | --- |
| Thrust | The starting mode; hits one target. |
| Cut | Sweeps nearby targets. |

**Ice Rapier:** Both modes apply freezing (freeze meter **200**). The blade has **96 durability points**; its damage falls as it wears.

**Optional frontal bonus:** If the server enables it, Thrust deals **20%** more damage at **90%** or greater attack charge while you are within the target's front **120-degree** cone.

**Crafting** (shaped recipe):

|   |   |   |
|---|---|---|
| Empty | Empty | Empty |
| Stick | Iron Ingot | Iron Ingot |
| Empty | Empty | Empty |

The Diamond Rapier uses Diamonds and the Ice Rapier uses Ice in place of the Iron Ingots.

Netherite upgrade uses Smithing Table with Diamond Rapier + Netherite Ingot.

<details>
<summary>Server settings</summary>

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

</details>

<a id="crescent-weapons"></a>

## 🎑 Crescent Weapons

Crescent Bow, Crescent Spear and Crescent Khopesh share a day-and-night damage effect:

| Condition | Damage change |
| --- | --- |
| Daytime | −1 HP |
| Nighttime under open sky | +2 HP |

A faint pale glow circles the hand holding the weapon when the nighttime bonus is active.

<a id="crescent-bow"></a>

## 🏹 Crescent Bow

Fire a three-arrow volley for a wider shot.

**Use:** Shoot as you would with a normal bow. Each volley consumes **1 arrow** and fires a center arrow plus two side arrows, each **6 degrees** off center.

The bow subtly shimmers under moonlight and follows the [shared Crescent rules](#crescent-weapons).

**Crafting** (shaped recipe):

![Crescent Bow](media/receipes/pepeforge_crescent_bow.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Side Arrow Spread | 6 degrees |

</details>

<a id="crescent-spear"></a>

## 🔱 Crescent Spear

Build charges through melee attacks, then release a rapid follow-up burst.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 5 |

**Use:** Land **5 successful attacks** on mobs or players to fill the charge. Your **next melee hit** releases **2 rapid follow-up attacks**. The final hit knocks the target slightly back and upward.

**Charge decay:** Partial charge loses one charge every **2 seconds**. Full charge stays ready until used.

The spear subtly shimmers under moonlight and follows the [shared Crescent rules](#crescent-weapons).

**Crafting** (shaped recipe):

![Crescent Spear](media/receipes/pepeforge_crescent_spear.png)

<details>
<summary>Server settings (config.yml only)</summary>

| Setting | Default |
|---------|---------|
| Required charges | 5 |
| Follow-up attacks | 2 |

</details>

<a id="crescent-khopesh"></a>

## 🌙 Crescent Khopesh

Trigger a lunar slash through repeated hits and gain a temporary shield.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 6 |

**Use:** Every **third hit** on a mob or player triggers **Moonstrike**, dealing **2.4 HP** damage to other enemies in its area.

| Moonstrike mode | Effect |
| --- | --- |
| Sweep | A crescent arc cuts enemies just in front of you. This is the initial server setting. |
| Wave | A moonlit wave travels forward and hits enemies in its path, if selected by the server. |

**Shield:** Each mob or player hit by Moonstrike, including the target of the triggering hit, grants **0.5 HP of shielding**, up to **4 HP**. The shield lasts **4 seconds** after the last gain.

The khopesh follows the [shared Crescent rules](#crescent-weapons).

**Crafting** (shaped recipe):

| | | |
|---|---|---|
| Empty | Amethyst Shard | Empty |
| Phantom Membrane | Amethyst Shard | Phantom Membrane |
| Empty | Stick | Empty |

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Required Hits | 3 |
| Moonstrike Mode | Sweep |
| Sweep Width / Forward Reach | 3 / 2 blocks |
| Wave Width / Range | 2.8 / 4.5 blocks |
| Wave Speed | 0.65 blocks per tick |
| Shield Limit | 4 HP |

</details>

<a id="katana"></a>

## 🗡️ Katana

Parry attacks from the front and counter melee attackers.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 5 |
| Attack Range | 3.5 blocks |

**Use:** Right-click to parry melee attacks and projectiles. You can parry again after **2 seconds**.

**Requirement:** Keep your off-hand empty. Both arms swing with each attack.

**Counterattack:** A successful melee parry deals **1 HP** damage and knocks the attacker back.

**Projectiles**

- Arrows, snowballs, eggs, llama spit, fireballs and wind charges are reflected in your look direction.
- Reflected ender pearls still teleport their thrower.
- Tridents, potions, shulker bullets, wither skulls and other projectiles are blocked without reflection. Tridents stay with their owner.

**Crafting** (shaped recipe):

![Katana](media/receipes/pepeforge_katana.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Parry Cooldown | 2 seconds |
| Two-Handed Rule | On |

</details>

<a id="solar-shield"></a>

## ☀️ Solar Shield

A legendary shield that stores sunlight and retaliates when it blocks a melee hit.

*Ancient Cities were not always shrouded in darkness...*

**Use:** Let it charge in strong daylight, then block a melee attack with it. It charges in either hand or while dropped on the ground.

**Charging and discharge**

The shield holds **3 charges**. In strong sunlight, each charge takes up to **15 seconds** to gain. Darkness drains each charge over **20 seconds**. It also loses charge in shade and slowly while kept elsewhere in your inventory.

**Retaliation**

Blocking a melee hit spends **1 charge** to set the attacker on fire for **4 seconds** and trigger a **2-second** blinding flashbang. Mobs also lose their target and are slowed.


**Crafting** (shaped recipe):

![Solar Shield](media/receipes/pepeforge_solar_shield.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Charge Time | 15 seconds |
| Retaliation Fire | 4 seconds |

</details>

<a id="crimson-sword"></a>

## 🩸 Crimson Sword

A legendary sword that gains levels through combat, unlocking lifesteal and a draining aura.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 7 |

Each weapon level adds **1% damage** to the base damage above, up to **30% at level 30**.

**Use:** Deal damage to mobs and players to gain weapon experience. From **level 10**, every **20 HP** of damage dealt with the sword automatically activates Crimson Aura or refreshes its remaining duration.

**Crimson Aura:** Drains nearby mobs and players and heals you for the health drained. Keep a Crimson Sword in your main hand for the aura to work; putting it away does not pause its timer. Aura damage does not charge another aura.

Armor stands grant no experience or lifesteal, and the aura ignores them.

| Level | Effect |
|-------|--------|
| **5** | Lifesteal: 3% of damage dealt. |
| **10** | Crimson Aura (10s): Drains 1 HP/s from entities within 2.5 blocks. |
| **15** | Lifesteal: 6% of damage dealt. |
| **20** | Crimson Aura (20s): Drains 2 HP/s from entities within 2.5 blocks. |
| **25** | Lifesteal: 10% of damage dealt. |
| **30** | Crimson Aura (30s): Drains 3 HP/s from entities within 2.5 blocks. |

**Acquisition:** No built-in crafting recipe. Server administrators can provide the sword through [`/pepeforge give` or the items menu](README.md#commands); any boss drops or quest rewards depend on the server.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Experience Multiplier (experience each level requires) | 1.0 |

</details>

<a id="anchor"></a>

## ⚓ Anchor

A slow-swinging weapon that snares enemies in melee or throws a grappling hook to close the distance.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 8 |

**Use:** Melee attacks snare your target. **Right-click** to throw the Anchor up to **20 blocks**, once every **5 seconds**.

**Snare**

A hit locks the target in place and prevents jumping for **2 seconds**, with coral appearing around their feet. The same target can be snared again after **5 seconds**.

**Hook**

- Hit a block to pull yourself toward it.
- Hit a living entity to deal **1 HP** damage and potentially pull you and the target together. A shield block still allows pulling.
- You can have only **one Anchor in flight** at a time.

The Anchor returns after the flight. If your inventory cannot hold it, it drops at the impact or logout location.

**Crafting** (shaped recipe):

![Anchor](media/receipes/pepeforge_anchor.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Snare Passive | On |
| Snare Duration | 2 seconds |
| Snare Cooldown | 5 seconds |
| Hook Ability | On |
| Hook Cooldown | 5 seconds |
| Range | 20 blocks |

</details>

<a id="throwing-knife"></a>

## 🗡️ Throwing Knife

A consumable ranged weapon for opening a fight or finishing a fleeing enemy.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 5 |

**Use:** Right-click to throw one knife from the stack, once every **0.4 seconds**. Each throw consumes one knife.

**Crafting** (shaped recipe):

![Throwing Knife](media/receipes/pepeforge_throwing_knife.png)

The recipe produces 4 knives. `/pepeforge give` and the items menu hand out a full stack of 16 knives.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Damage | 5 HP |
| Throw Cooldown | 0.4 seconds |

</details>

<a id="stormcleaver"></a>

## ⚡ Stormcleaver

A legendary diamond axe that builds charges through melee hits for a thunderous leap.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 9 |

**Use:** Land **5 successful attacks** on mobs or players, then **right-click while grounded** to use Thunder Leap.

**Static Charge:** Partial charge loses one charge every **2 seconds**. Full charge stays ready until used.

**Thunder Leap:** Launch upward, then land to create an **8-block** shockwave that deals **6 HP** damage, knocks enemies back and produces lightning strikes. Hitting a blocked ceiling triggers the impact immediately.

The shockwave respects region and PvP protection and never ignites blocks.

**Crafting** (shaped recipe):

![Stormcleaver](media/receipes/pepeforge_stormcleaver.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Required Charges | 5 |
| Jump Multiplier | 1.5 |
| Charge Decay | 2 seconds |

</details>

<a id="emberfang"></a>

## 🔥 Emberfang

A magma blade that burns enemies and an unprotected wielder.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 5 |
| Attack Range | 3.25 blocks |

Ember Strike adds **4 HP** fire damage.

**Use:** Strike enemies in melee to apply Ember Strike. Each strike also has a **5%** chance to ignite the target for **2 seconds**.

**Self-burn:** You lose **1 HP per second** unless you wear at least one armor piece enchanted with **Fire Protection**.

The target's Fire Protection reduces Ember Strike damage; Fire Resistance blocks that bonus damage.

**Optional two-handed rule:** If the server enables it, Ember Strike and Ignition require an empty off-hand, and both arms swing with each attack.

**Crafting** (shaped recipe):

![Emberfang](media/receipes/pepeforge_emberfang.png)

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Bonus Fire Damage | 4 HP |
| Ignite Chance | 5% |
| Two-Handed Rule | Off |

</details>

## Obsidian Glaive

A two-handed polearm that combines sweeping cuts with a piercing thrust.

| Stat | Value |
| --- | --- |
| Attack Damage (HP) | 7 |
| Attack Range (Cut) | 4 blocks |
| Attack Range (Thrust) | 4.5 blocks |

**Use:** Land attacks to follow the combo **Cut → Cut → Thrust**.

**Requirement:** Keep your off-hand empty for custom mechanics and extended reach. Both arms swing with each attack. Occupying the off-hand resets the combo.

| Attack | Effect |
| --- | --- |
| Cut | Sweeps nearby targets. Targets closer than 1.5 blocks take only 30% damage, with extra knockback. |
| Thrust | Pierces enemies in a line and briefly lifts them off the ground. No minimum range. |

The combo resets after **8 seconds** without a successful hit or when you unequip the weapon. Cut knockback respects knockback resistance.

**Crafting** (shaped recipe):

|   |   |   |
|---|---|---|
| Empty | Obsidian | Obsidian |
| Empty | Iron Ingot | Obsidian |
| Stick | Empty | Empty |

The mirrored layout also works.

<details>
<summary>Server settings</summary>

| Setting | Default |
|---------|---------|
| Damage | 7 HP |
| Thrust Attack (without it the combo is Cut → Cut → Cut) | On |
| Thrust Lift | On |
| Two-Handed Rule | On |

</details>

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

## Item Commands

Use `/pepeforge items` to open the items menu or `/pepeforge give` to give an item. Available item IDs, command arguments and permissions are documented in the [Commands section of `README.md`](README.md#commands).
