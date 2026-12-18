package pepin.pepeforge.weapons.crescentkhopesh;

import java.util.Arrays;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CrescentKhopeshRecipesTest {
    private ServerMock server;
    private World world;
    private ItemAvailabilityService availability;
    private CrescentKhopeshRecipes recipes;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("crescent_khopesh_recipes");
        ItemFactory factory = mock(ItemFactory.class);
        availability = mock(ItemAvailabilityService.class);
        when(availability.isRecipeEnabled(CrescentKhopeshDefinition.ITEM_ID)).thenReturn(true);
        when(factory.create(CrescentKhopeshDefinition.ITEM_ID)).thenReturn(new ItemStack(Material.IRON_SWORD));
        recipes = new CrescentKhopeshRecipes(MockBukkit.createMockPlugin(), factory, availability);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void recipeUsesAmethystMembraneIronAndStickInBothOrientations() {
        recipes.registerAll();

        ShapedRecipe registered = assertInstanceOf(ShapedRecipe.class,
                server.getRecipe(CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH));
        assertArrayEquals(new String[]{" AA", "MI ", "SM "}, registered.getShape());
        for (boolean mirrored : new boolean[]{false, true}) {
            Recipe match = server.getCraftingRecipe(matrix(mirrored), world);
            assertNotNull(match, mirrored ? "mirrored" : "canonical");
            assertEquals(CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH, assertInstanceOf(Keyed.class, match).getKey());
        }
    }

    @Test
    void previousLayoutAndDisabledRecipeDoNotCraft() {
        recipes.registerAll();
        ItemStack[] previous = new ItemStack[9];
        Arrays.fill(previous, new ItemStack(Material.AIR));
        previous[1] = new ItemStack(Material.AMETHYST_SHARD);
        previous[3] = new ItemStack(Material.PHANTOM_MEMBRANE);
        previous[4] = new ItemStack(Material.AMETHYST_SHARD);
        previous[5] = new ItemStack(Material.PHANTOM_MEMBRANE);
        previous[7] = new ItemStack(Material.STICK);
        assertNull(server.getCraftingRecipe(previous, world));

        when(availability.isRecipeEnabled(CrescentKhopeshDefinition.ITEM_ID)).thenReturn(false);
        recipes.registerAll();
        assertNull(server.getRecipe(CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH));
        assertNull(server.getCraftingRecipe(matrix(false), world));
    }

    /** {@code " AA" / "MI " / "SM "}, or its mirror image. */
    private static ItemStack[] matrix(boolean mirrored) {
        ItemStack[] matrix = new ItemStack[9];
        Arrays.fill(matrix, new ItemStack(Material.AIR));
        put(matrix, mirrored, 0, 1, Material.AMETHYST_SHARD);
        put(matrix, mirrored, 0, 2, Material.AMETHYST_SHARD);
        put(matrix, mirrored, 1, 0, Material.PHANTOM_MEMBRANE);
        put(matrix, mirrored, 1, 1, Material.IRON_INGOT);
        put(matrix, mirrored, 2, 0, Material.STICK);
        put(matrix, mirrored, 2, 1, Material.PHANTOM_MEMBRANE);
        return matrix;
    }

    private static void put(ItemStack[] matrix, boolean mirrored, int row, int column, Material material) {
        matrix[row * 3 + (mirrored ? 2 - column : column)] = new ItemStack(material);
    }
}
