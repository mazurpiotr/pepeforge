package pepin.pepeforge.recipe;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.tools.chisel.ChiselRecipeDiscovery;
import pepin.pepeforge.tools.scythe.ScytheRecipeDiscovery;
import pepin.pepeforge.weapons.anchor.AnchorRecipeDiscovery;
import pepin.pepeforge.weapons.crescentbow.CrescentBowRecipeDiscovery;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshRecipeDiscovery;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearRecipeDiscovery;
import pepin.pepeforge.weapons.emberfang.EmberfangRecipeDiscovery;
import pepin.pepeforge.weapons.greatsword.GreatswordRecipeDiscovery;
import pepin.pepeforge.weapons.katana.KatanaRecipeDiscovery;
import pepin.pepeforge.weapons.solarshield.SolarShieldRecipeDiscovery;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverRecipeDiscovery;
import pepin.pepeforge.weapons.throwingknife.ThrowingKnifeRecipeDiscovery;
import pepin.pepeforge.weapons.windblade.WindBladeRecipeDiscovery;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class RecipeDiscoveryRulesTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("discoveryRules")
    void discoversOnlyTheExpectedRecipesWhenTheRequiredMaterialIsPresent(
            String name, Consumer<Player> discovery, Material material, List<String> recipeNames) {
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);

        discovery.accept(player);
        verify(player, never()).discoverRecipe(any(NamespacedKey.class));

        when(inventory.contains(material)).thenReturn(true);
        discovery.accept(player);

        for (String recipeName : recipeNames) {
            verify(player).discoverRecipe(new NamespacedKey("pepeforge", recipeName));
        }
        verify(player, atLeastOnce()).getInventory();
        verifyNoMoreInteractions(player);
    }

    @Test
    void disabledEmberfangRecipeIsNotDiscoveredEvenWithMagmaBlocks() {
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.contains(Material.MAGMA_BLOCK)).thenReturn(true);

        new EmberfangRecipeDiscovery(availability).discoverFor(player);

        verifyNoMoreInteractions(player);
    }

    private static Stream<Arguments> discoveryRules() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getName()).thenReturn("PepeForge");
        when(plugin.namespace()).thenReturn("pepeforge");
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(availability.isRecipeEnabled(anyString())).thenReturn(true);
        when(availability.isEnabled(anyString())).thenReturn(true);
        when(availability.isUpgradeAvailable(anyString(), anyString())).thenReturn(true);

        return Stream.of(
                rule("Anchor", new AnchorRecipeDiscovery(availability)::discoverFor, Material.IRON_BLOCK, "anchor"),
                rule("Chisel with iron", new ChiselRecipeDiscovery(availability)::discoverFor, Material.IRON_INGOT, "chisel"),
                rule("Chisel with copper", new ChiselRecipeDiscovery(availability)::discoverFor, Material.COPPER_INGOT, "chisel"),
                rule("Crescent Bow with amethyst", new CrescentBowRecipeDiscovery(availability)::discoverFor, Material.AMETHYST_SHARD, "crescent_bow"),
                rule("Crescent Bow with membrane", new CrescentBowRecipeDiscovery(availability)::discoverFor, Material.PHANTOM_MEMBRANE, "crescent_bow"),
                rule("Crescent Khopesh", new CrescentKhopeshRecipeDiscovery(availability)::discoverFor, Material.AMETHYST_SHARD, "crescent_khopesh"),
                rule("Crescent Spear", new CrescentSpearRecipeDiscovery(availability)::discoverFor, Material.AMETHYST_SHARD, "crescent_spear"),
                rule("Emberfang", new EmberfangRecipeDiscovery(availability)::discoverFor, Material.MAGMA_BLOCK, "emberfang"),
                rule("Iron Greatsword", new GreatswordRecipeDiscovery(availability)::discoverFor, Material.IRON_INGOT, "iron_greatsword"),
                rule("Diamond Greatsword", new GreatswordRecipeDiscovery(availability)::discoverFor, Material.DIAMOND, "diamond_greatsword"),
                rule("Netherite Greatsword", new GreatswordRecipeDiscovery(availability)::discoverFor, Material.NETHERITE_INGOT, "netherite_greatsword"),
                rule("Katana", new KatanaRecipeDiscovery(availability)::discoverFor, Material.IRON_INGOT, "katana"),
                rule("Iron Scythe", new ScytheRecipeDiscovery(availability)::discoverFor, Material.IRON_INGOT, "iron_scythe"),
                rule("Diamond Scythe", new ScytheRecipeDiscovery(availability)::discoverFor, Material.DIAMOND, "diamond_scythe"),
                rule("Netherite Scythe", new ScytheRecipeDiscovery(availability)::discoverFor, Material.NETHERITE_INGOT, "netherite_scythe"),
                rule("Solar Shield", new SolarShieldRecipeDiscovery(plugin, availability)::discoverFor, Material.ECHO_SHARD, "solar_shield"),
                rule("Stormcleaver", new StormcleaverRecipeDiscovery(availability)::discoverFor, Material.CONDUIT, "stormcleaver"),
                rule("Throwing Knife", new ThrowingKnifeRecipeDiscovery(availability)::discoverFor, Material.IRON_INGOT, "throwing_knife"),
                rule("Wind Blades with breeze rod", new WindBladeRecipeDiscovery(availability)::discoverFor, Material.BREEZE_ROD, "iron_wind_blade", "diamond_wind_blade"),
                rule("Netherite Wind Blade", new WindBladeRecipeDiscovery(availability)::discoverFor, Material.NETHERITE_INGOT, "netherite_wind_blade"));
    }

    private static Arguments rule(String name, Consumer<Player> discovery, Material material, String... recipeNames) {
        return Arguments.of(name, discovery, material, List.of(recipeNames));
    }
}
