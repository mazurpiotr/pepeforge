package pepin.pepeforge.tools.scythe;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.itemmeta.ItemDurabilityCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ScytheListener implements Listener {

    private static final @NonNull EnumMap<@NonNull Material, Material> REPLANT_ITEMS = new EnumMap<>(Material.class);
    private static final @NonNull EnumMap<@NonNull Material, Material> REQUIRED_SOIL = new EnumMap<>(Material.class);

    static {
        REPLANT_ITEMS.put(Material.WHEAT, Material.WHEAT_SEEDS);
        REPLANT_ITEMS.put(Material.CARROTS, Material.CARROT);
        REPLANT_ITEMS.put(Material.POTATOES, Material.POTATO);
        REPLANT_ITEMS.put(Material.BEETROOTS, Material.BEETROOT_SEEDS);
        REPLANT_ITEMS.put(Material.NETHER_WART, Material.NETHER_WART);

        REQUIRED_SOIL.put(Material.WHEAT, Material.FARMLAND);
        REQUIRED_SOIL.put(Material.CARROTS, Material.FARMLAND);
        REQUIRED_SOIL.put(Material.POTATOES, Material.FARMLAND);
        REQUIRED_SOIL.put(Material.BEETROOTS, Material.FARMLAND);
        REQUIRED_SOIL.put(Material.NETHER_WART, Material.SOUL_SAND);
    }

    private static final ThreadLocal<Boolean> PROTECTION_CHECK = ThreadLocal.withInitial(() -> false);

    private final JavaPlugin plugin;
    private final ItemIdentificationService identification;
    private final ItemAvailabilityService availability;

    public ScytheListener(JavaPlugin plugin, ItemIdentificationService identification,
            ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.identification = identification;
        this.availability = availability;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCropBreak(BlockBreakEvent event) {
        if (PROTECTION_CHECK.get()) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        String itemId = identification.getItemId(tool);
        ScytheTier tier = availability.isEnabled(itemId) ? ScytheTier.fromItemId(itemId) : null;
        if (tier == null) {
            return;
        }

        Block center = event.getBlock();
        if (!isRipeSupportedCrop(center)) {
            return;
        }

        event.setCancelled(true);

        World world = center.getWorld();
        List<HarvestEntry> harvestedBlocks = new ArrayList<>();
        for (int x = -tier.radius(); x <= tier.radius(); x++) {
            for (int z = -tier.radius(); z <= tier.radius(); z++) {
                int blockX = center.getX() + x;
                int blockZ = center.getZ() + z;
                // Near a Folia region border, neighbouring crops can belong to another region's thread.
                if (!SchedulerCompat.isOwnedByCurrentRegion(world, blockX >> 4, blockZ >> 4, blockX >> 4,
                        blockZ >> 4)) {
                    continue;
                }
                Block block = world.getBlockAt(blockX, center.getY(), blockZ);
                if (!isRipeSupportedCrop(block)) {
                    continue;
                }
                BlockBreakEvent breakEvent = callBreakEvent(player, block);
                if (breakEvent == null) {
                    continue;
                }
                HarvestEntry entry = prepareHarvest(block, player, tool, breakEvent.isDropItems());
                if (entry != null) {
                    harvestedBlocks.add(entry);
                }
            }
        }

        harvestedBlocks.removeIf(entry -> entry.block.getType() != entry.cropType
                || !isRipeSupportedCrop(entry.block));
        if (harvestedBlocks.isEmpty()) {
            return;
        }

        executeHarvest(harvestedBlocks, player);

        world.playSound(center.getLocation(), Sound.BLOCK_GRASS_BREAK, 1.0f, 1.15f);
        world.playSound(center.getLocation(), Sound.ITEM_HOE_TILL, 0.55f, 1.35f);
        world.spawnParticle(Particle.SWEEP_ATTACK, player.getLocation().add(0.0, 1.0, 0.0), 3, 0.25, 0.2, 0.25, 0.0);

        ItemDurabilityCompat.damage(player, EquipmentSlot.HAND, harvestedBlocks.size());
    }

    private HarvestEntry prepareHarvest(Block block, Player player, ItemStack tool, boolean dropItems) {
        if (!isRipeSupportedCrop(block)) {
            return null;
        }

        List<ItemStack> drops = dropItems ? cloneDrops(block.getDrops(tool, player)) : List.of();
        return new HarvestEntry(block, block.getType(), block.getState(), dropItems, drops);
    }

    private @NonNull EnumMap<@NonNull Material, Integer> collectDrops(List<HarvestEntry> harvestedBlocks) {
        @NonNull
        EnumMap<@NonNull Material, Integer> pooledDrops = new EnumMap<>(Material.class);

        for (HarvestEntry entry : harvestedBlocks) {
            for (ItemStack drop : entry.drops) {
                if (drop == null || drop.getType().isAir() || drop.getAmount() <= 0) {
                    continue;
                }

                @NonNull
                Material material = Objects.requireNonNull(drop.getType());

                pooledDrops.merge(
                        material,
                        drop.getAmount(),
                        (oldAmount, incomingAmount) -> oldAmount + incomingAmount);
            }
        }

        return pooledDrops;
    }

    private void executeHarvest(List<HarvestEntry> harvestedBlocks, Player player) {
        List<HarvestEntry> harvested = new ArrayList<>(harvestedBlocks.size());
        for (HarvestEntry entry : harvestedBlocks) {
            entry.block.setType(Material.AIR, false);
            entry.block.getWorld().spawnParticle(
                    Particle.BLOCK,
                    entry.block.getLocation().add(0.5, 0.5, 0.5),
                    20,
                    0.3, 0.3, 0.3,
                    0.0,
                    entry.cropType.createBlockData());
            harvested.add(entry.withDrops(callDropEvent(entry, player)));
        }

        Map<@NonNull Material, Integer> pooledDrops = collectDrops(harvested);
        if (ConfigSpec.Scythe.REPLANT_ENABLED.read(plugin.getConfig())) {
            for (HarvestEntry entry : harvested) {
                replant(entry, pooledDrops, player);
            }
        }

        for (Map.Entry<@NonNull Material, Integer> pooledDrop : pooledDrops.entrySet()) {
            if (pooledDrop.getValue() <= 0) {
                continue;
            }

            ItemStack stack = new ItemStack(pooledDrop.getKey(), pooledDrop.getValue());
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(stack);
            for (ItemStack leftover : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation().add(0.0, 0.5, 0.0), leftover);
            }
        }
    }

    private void replant(HarvestEntry entry, Map<@NonNull Material, Integer> pooledDrops, Player player) {
        @NonNull Material replantItem = Objects.requireNonNull(REPLANT_ITEMS.get(entry.cropType));
        if (entry.block.getRelative(0, -1, 0).getType() != requiredSoil(entry.cropType)) {
            return;
        }

        boolean creative = player.getGameMode() == GameMode.CREATIVE;
        boolean usePooledDrop = !creative && pooledDrops.getOrDefault(replantItem, 0) > 0;
        boolean useInventory = !creative && !usePooledDrop && hasItem(player, replantItem);
        if (!creative && !usePooledDrop && !useInventory) {
            return;
        }

        BlockState replaced = entry.block.getState();
        entry.block.setType(entry.cropType, false);
        if (entry.block.getBlockData() instanceof Ageable ageable) {
            ageable.setAge(0);
            entry.block.setBlockData(ageable, false);
        }
        boolean paid = canPlaceBlock(player, entry.block, replaced, replantItem)
                && (creative
                        || (usePooledDrop ? consumeOne(pooledDrops, replantItem)
                                : removeOneFromInventory(player, replantItem)));
        if (!paid) {
            replaced.update(true, false);
        }
    }

    private boolean isRipeSupportedCrop(Block block) {
        if (!REPLANT_ITEMS.containsKey(block.getType())) {
            return false;
        }
        if (!(block.getBlockData() instanceof Ageable ageable)) {
            return false;
        }
        return ageable.getAge() >= ageable.getMaximumAge();
    }

    private List<ItemStack> cloneDrops(java.util.Collection<ItemStack> drops) {
        List<ItemStack> result = new ArrayList<>(drops.size());
        for (ItemStack drop : drops) {
            result.add(drop.clone());
        }
        return result;
    }

    private boolean consumeOne(Map<@NonNull Material, Integer> pooledDrops, @NonNull Material material) {
        Integer amount = pooledDrops.get(material);
        if (amount == null || amount <= 0) {
            return false;
        }
        pooledDrops.put(material, amount - 1);
        return true;
    }

    private boolean removeOneFromInventory(Player player, Material material) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int index = 0; index < contents.length; index++) {
            ItemStack stack = contents[index];
            if (stack == null || stack.getType() != material || stack.getAmount() <= 0) {
                continue;
            }

            int nextAmount = stack.getAmount() - 1;
            if (nextAmount <= 0) {
                player.getInventory().setItem(index, null);
            } else {
                stack.setAmount(nextAmount);
            }
            return true;
        }
        return false;
    }

    private boolean hasItem(Player player, Material material) {
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && stack.getType() == material && stack.getAmount() > 0) {
                return true;
            }
        }
        return false;
    }

    private Material requiredSoil(Material cropType) {
        return REQUIRED_SOIL.getOrDefault(cropType, Material.FARMLAND);
    }

    /** Returns the accepted break event, or {@code null} when a listener refused the break. */
    private BlockBreakEvent callBreakEvent(Player player, Block block) {
        PROTECTION_CHECK.set(true);
        try {
            BlockBreakEvent breakEvent = new BlockBreakEvent(block, player);
            Bukkit.getPluginManager().callEvent(breakEvent);
            return breakEvent.isCancelled() ? null : breakEvent;
        } finally {
            PROTECTION_CHECK.set(false);
        }
    }

    /**
     * Fires the drop event vanilla fires after a block breaks, with item entities that are never added to the
     * world, and returns the stacks listeners left. The Scythe then delivers them to the inventory.
     */
    private List<ItemStack> callDropEvent(HarvestEntry entry, Player player) {
        if (!entry.dropItems) {
            return List.of();
        }
        World world = entry.block.getWorld();
        Location location = entry.block.getLocation().add(0.5, 0.5, 0.5);
        List<Item> items = new ArrayList<>(entry.drops.size());
        for (ItemStack drop : entry.drops) {
            if (drop.getType().isAir() || drop.getAmount() <= 0) {
                continue;
            }
            Item item = world.createEntity(location, Item.class);
            item.setItemStack(drop);
            items.add(item);
        }
        if (items.isEmpty()) {
            return List.of();
        }
        BlockDropItemEvent dropEvent = new BlockDropItemEvent(entry.block, entry.stateBefore, player, items);
        Bukkit.getPluginManager().callEvent(dropEvent);
        if (dropEvent.isCancelled()) {
            return List.of();
        }
        List<ItemStack> kept = new ArrayList<>(dropEvent.getItems().size());
        for (Item item : dropEvent.getItems()) {
            kept.add(item.getItemStack().clone());
        }
        return kept;
    }

    /** Fires the place event for the crop already planted in {@code block}, which replaced {@code replaced}. */
    private boolean canPlaceBlock(Player player, Block block, BlockState replaced, Material material) {
        BlockPlaceEvent placeEvent = new BlockPlaceEvent(
                block,
                replaced,
                block.getRelative(BlockFace.DOWN),
                new ItemStack(material),
                player,
                true,
                EquipmentSlot.HAND);
        Bukkit.getPluginManager().callEvent(placeEvent);
        return !placeEvent.isCancelled() && placeEvent.canBuild();
    }


    private static final class HarvestEntry {
        private final Block block;
        private final Material cropType;
        private final BlockState stateBefore;
        private final boolean dropItems;
        private final List<ItemStack> drops;

        private HarvestEntry(Block block, Material cropType, BlockState stateBefore, boolean dropItems,
                List<ItemStack> drops) {
            this.block = block;
            this.cropType = cropType;
            this.stateBefore = stateBefore;
            this.dropItems = dropItems;
            this.drops = drops;
        }

        private HarvestEntry withDrops(List<ItemStack> delivered) {
            return new HarvestEntry(block, cropType, stateBefore, dropItems, delivered);
        }
    }
}
