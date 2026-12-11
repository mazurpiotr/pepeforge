package pepin.pepeforge;

import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import pepin.pepeforge.command.PepeForgeCommand;
import pepin.pepeforge.config.ConfigLoadException;
import pepin.pepeforge.config.PluginConfigStore;
import pepin.pepeforge.gui.CustomItemsMenuListener;
import pepin.pepeforge.gui.ConfigMenuListener;
import org.bukkit.entity.Player;
import pepin.pepeforge.item.ItemRuntime;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.recipe.RecipeDiscoveryRefresher;
import pepin.pepeforge.util.combat.TwoHandedEquipmentObserver;
import pepin.pepeforge.util.aura.AuraManager;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.combat.TemporaryShieldManager;
import pepin.pepeforge.util.cooldown.CooldownManager;
import pepin.pepeforge.resourcepack.ResourcePackService;
import pepin.pepeforge.weapons.crescent.CrescentAuraEffect;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.recipe.SmithingUpgradeListener;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.AdvancedPie;
import org.bstats.charts.SimplePie;
import org.bukkit.configuration.ConfigurationSection;
import pepin.pepeforge.stats.StatisticsListener;
import pepin.pepeforge.stats.StatisticsManager;

import pepin.pepeforge.module.ItemModule;
import pepin.pepeforge.tools.chisel.ChiselModule;
import pepin.pepeforge.tools.chisel.ChiselSettings;
import pepin.pepeforge.tools.scythe.ScytheModule;
import pepin.pepeforge.weapons.crescentbow.CrescentBowModule;
import pepin.pepeforge.weapons.crescentspear.CrescentSpearModule;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshModule;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveModule;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveSettings;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordModule;
import pepin.pepeforge.weapons.greatsword.GreatswordModule;
import pepin.pepeforge.weapons.rapier.RapierModule;
import pepin.pepeforge.weapons.rapier.IceRapierSettings;
import pepin.pepeforge.weapons.rapier.RapierSettings;
import pepin.pepeforge.weapons.katana.KatanaModule;
import pepin.pepeforge.weapons.solarshield.SolarShieldModule;
import pepin.pepeforge.weapons.windblade.WindBladeModule;
import pepin.pepeforge.weapons.anchor.AnchorModule;
import pepin.pepeforge.weapons.throwingknife.ThrowingKnifeModule;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverModule;
import pepin.pepeforge.weapons.stormcleaver.StormcleaverAuraEffect;
import pepin.pepeforge.weapons.emberfang.EmberfangModule;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public final class PepeForgePlugin extends JavaPlugin {

    private PluginLang lang;
    private ItemRuntime itemRuntime;
    private CooldownManager cooldownManager;
    private AuraManager auraManager;
    private CrimsonSwordManager crimsonSwordManager;
    private StatisticsManager statsManager;
    private pepin.pepeforge.util.ui.BossBarManager bossBarManager;
    private ResourcePackService resourcePackService;
    private TemporaryShieldManager temporaryShieldManager;
    
    private volatile @NonNull List<@NonNull ItemModule> modules = Objects.requireNonNull(List.of());
    private RecipeDiscoveryRefresher recipeDiscoveryRefresher;
    private TwoHandedEquipmentObserver equipmentObserver;
    private Metrics metrics;
    private volatile ConfigMenuListener configMenuListener;
    private final AtomicBoolean reloading = new AtomicBoolean();
    private volatile @Nullable PluginConfigStore configStore;
    private volatile @Nullable FileConfiguration activeConfig;
    /** Set while {@code config.yml} on disk cannot be parsed; blocks writes that would overwrite it. */
    private volatile boolean configFileInvalid;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        YamlConfiguration loadedConfig = loadConfigFile(
                "PepeForge has been disabled. Fix the file and restart the server.");
        if (loadedConfig == null) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        activateConfig(loadedConfig);

        String version = getDescription().getVersion();
        
        List<String> loadedItems = new ArrayList<>();
        ConfigurationSection itemsSection = getConfig().getConfigurationSection("items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                if (itemsSection.getBoolean(key + ".enabled", true)) {
                    String[] words = key.split("_");
                    StringBuilder formattedKey = new StringBuilder();
                    for (String word : words) {
                        if (!word.isEmpty()) {
                            formattedKey.append(Character.toUpperCase(word.charAt(0)))
                                        .append(word.substring(1))
                                        .append(" ");
                        }
                    }
                    loadedItems.add(formattedKey.toString().trim());
                }
            }
        }
        
        List<String> formattedItemLines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder(" Loaded Tools & Weapons: ");
        for (int i = 0; i < loadedItems.size(); i++) {
            String item = loadedItems.get(i);
            if (currentLine.length() + item.length() > 70) {
                formattedItemLines.add(currentLine.toString());
                currentLine = new StringBuilder("                         "); // padding
            }
            currentLine.append(item);
            if (i < loadedItems.size() - 1) {
                currentLine.append(", ");
            }
        }
        if (currentLine.length() > 0) {
            formattedItemLines.add(currentLine.toString());
        }

        List<String> bootMessage = new ArrayList<>();
        bootMessage.add(" ");
        bootMessage.add("▄▖      ▌    ▄▖        ");
        bootMessage.add("▙▌█▌▛▌█▌ ▛▘  ▙▖▛▌▛▘▛▌█▌");
        bootMessage.add("▌ ▙▖▙▌▙▖ ▄▌  ▌ ▙▌▌ ▙▌▙▖");
        bootMessage.add("    ▌              ▄▌  ");
        bootMessage.add(" ");
        bootMessage.add(" Version: " + version);
        bootMessage.addAll(formattedItemLines);
        bootMessage.add(" ");

        for (String line : bootMessage) {
            getLogger().info(line);
        }
        
        lang = new PluginLang(this);
        ItemTextRenderer textRenderer = new ItemTextRenderer(this, lang);
        crimsonSwordManager = new CrimsonSwordManager(this, textRenderer);
        ObsidianGlaiveSettings obsidianGlaiveSettings = ObsidianGlaiveSettings.fromConfig(getConfig());
        ObsidianGlaiveItemState obsidianGlaiveItemState = new ObsidianGlaiveItemState(this, obsidianGlaiveSettings);
        RapierSettings rapierSettings = RapierSettings.fromConfig(getConfig());
        IceRapierSettings iceRapierSettings = IceRapierSettings.fromConfig(getConfig());
        CrescentKhopeshSettings crescentKhopeshSettings = CrescentKhopeshSettings.fromConfig(getConfig());
        EmberfangSettings emberfangSettings = EmberfangSettings.fromConfig(getConfig());
        ChiselSettings chiselSettings = ChiselSettings.fromConfig(getConfig());
        itemRuntime = ItemRuntime.create(this, lang, textRenderer, crimsonSwordManager,
                obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings);
        equipmentObserver = new TwoHandedEquipmentObserver(this);
        getServer().getPluginManager().registerEvents(equipmentObserver, this);
        statsManager = new StatisticsManager(this);
        getServer().getPluginManager().registerEvents(new DamageFlow(), this);
        getServer().getPluginManager().registerEvents(
                new StatisticsListener(statsManager, itemRuntime.identification()), this);

        boolean migrationEnabled = getConfig().getBoolean("migration.enabled", true);
        pepin.pepeforge.item.ItemMigrator itemMigrator = new pepin.pepeforge.item.ItemMigrator(
                this, itemRuntime.factory(), itemRuntime.identification(), itemRuntime.availability(),
                itemRuntime.rapierUpdater(), itemRuntime.solarShieldUpdater(),
                migrationEnabled, obsidianGlaiveItemState);
        getServer().getPluginManager().registerEvents(new pepin.pepeforge.item.ItemMigrationListener(itemMigrator), this);
        
        cooldownManager = new CooldownManager(this);
        bossBarManager = new pepin.pepeforge.util.ui.BossBarManager(this);
        temporaryShieldManager = new TemporaryShieldManager(this, lang, bossBarManager);
        resourcePackService = new ResourcePackService(this);
        getServer().getPluginManager().registerEvents(resourcePackService, this);
        resourcePackService.start();
        auraManager = new AuraManager(this);
        registerPassiveAuras();

        auraManager.startTask();
        
        registerModules(obsidianGlaiveSettings, obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings, chiselSettings);
        equipmentObserver.start();
        // Shield consumption must follow item damage adjustments at the same event priority.
        getServer().getPluginManager().registerEvents(temporaryShieldManager, this);

        PepeForgeCommand commandExecutor = new PepeForgeCommand(this, lang, itemRuntime.factory(),
                itemRuntime.registry(), itemRuntime.identification(), itemRuntime.availability(),
                crimsonSwordManager, statsManager, itemMigrator, equipmentObserver);
        PluginCommand command = getCommand("pepeforge");
        if (command != null) {
            command.setExecutor(commandExecutor);
            command.setTabCompleter(commandExecutor);
        }

        getServer().getPluginManager().registerEvents(new CustomItemsMenuListener(lang,
                itemRuntime.identification(), itemRuntime.availability(), equipmentObserver), this);
        registerConfigMenuListener();

        registerRecipeDiscoveryRefresher();
        recipeDiscoveryRefresher.refreshAllOnlinePlayers();

        // Smithing upgrade listener restores custom model data for smithing recipes
        getServer().getPluginManager().registerEvents(new SmithingUpgradeListener(itemRuntime.factory(),
                itemRuntime.identification(), itemRuntime.availability(), itemRuntime.rapierUpdater()), this);

        updateMetrics();
    }

    public synchronized void setMetricsEnabled(boolean enabled) {
        getConfig().set("metrics.enabled", enabled);
        saveConfig();
        updateMetrics();
    }

    private synchronized void updateMetrics() {
        if (!getConfig().getBoolean("metrics.enabled", true)) {
            stopMetrics();
        } else if (metrics == null) {
            int pluginId = 31861;
            metrics = new Metrics(this, pluginId);
            
            metrics.addCustomChart(new AdvancedPie("most_crafted_weapons", () -> statsManager.getCraftedCounts()));
            metrics.addCustomChart(new AdvancedPie("most_given_weapons", () -> statsManager.getGivenCounts()));
            metrics.addCustomChart(new AdvancedPie("disabled_weapons", () -> {
                java.util.Map<String, Integer> map = new java.util.HashMap<>();
                for (String itemId : itemRuntime.registry().itemIds()) {
                    if (!itemRuntime.availability().isEnabled(itemId)) {
                        map.put(itemId, 1);
                    }
                }
                return map;
            }));
            metrics.addCustomChart(new SimplePie("plugin_language", () -> getConfig().getString("translations.server_language", "en_us")));
            metrics.addCustomChart(new SimplePie("use_client_side_translations", () -> String.valueOf(getConfig().getBoolean("translations.use_client_side", true))));
        }
    }

    private synchronized void stopMetrics() {
        if (metrics != null) {
            metrics.shutdown();
            metrics = null;
        }
    }
    
    private void registerModules(ObsidianGlaiveSettings obsidianGlaiveSettings,
            ObsidianGlaiveItemState obsidianGlaiveItemState, RapierSettings rapierSettings,
            IceRapierSettings iceRapierSettings, CrescentKhopeshSettings crescentKhopeshSettings,
            EmberfangSettings emberfangSettings, ChiselSettings chiselSettings) {
        @NonNull List<@NonNull ItemModule> newModules = Objects.requireNonNull(List.of(
                new ChiselModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), chiselSettings),
                new ScytheModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability()),
                new WindBladeModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang, cooldownManager, auraManager),
                new CrescentBowModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability()),
                new CrescentSpearModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang),
                new CrescentKhopeshModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), temporaryShieldManager, auraManager, crescentKhopeshSettings),
                new ObsidianGlaiveModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), equipmentObserver, obsidianGlaiveSettings,
                        obsidianGlaiveItemState),
                new KatanaModule(this, itemRuntime.factory(), lang, cooldownManager, equipmentObserver,
                        itemRuntime.identification(), itemRuntime.availability(), itemRuntime.katanaUpdater()),
                new GreatswordModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang, equipmentObserver),
                new RapierModule(this, itemRuntime.factory(), lang, rapierSettings, iceRapierSettings,
                        itemRuntime.identification(), itemRuntime.availability(), itemRuntime.rapierUpdater()),
                new CrimsonSwordModule(this, itemRuntime.identification(), itemRuntime.availability(),
                        crimsonSwordManager, auraManager),
                new SolarShieldModule(this, itemRuntime.factory(), lang, bossBarManager,
                        itemRuntime.identification(), itemRuntime.availability(),
                        itemRuntime.solarShieldUpdater()),
                new AnchorModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), cooldownManager, lang),
                new ThrowingKnifeModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), cooldownManager),
                new StormcleaverModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang),
                new EmberfangModule(this, itemRuntime.factory(), emberfangSettings,
                        itemRuntime.identification(), itemRuntime.availability(), itemRuntime.emberfangUpdater())));
        modules = newModules;

        for (ItemModule module : newModules) {
            module.onEnable();
        }
    }

    private void registerRecipeDiscoveryRefresher() {
        recipeDiscoveryRefresher = new RecipeDiscoveryRefresher(this, player -> {
            @NonNull List<@NonNull ItemModule> moduleSnapshot = modules ;
            for (ItemModule module : moduleSnapshot) {
                module.discoverRecipesFor(player);
            }
        });
        getServer().getPluginManager().registerEvents(recipeDiscoveryRefresher, this);
    }

    @Override
    public void onDisable() {
        runDisableStep("config menus", this::stopConfigMenus);
        runDisableStep("metrics", this::stopMetrics);
        ResourcePackService packService = resourcePackService;
        if (packService != null) {
            runDisableStep("resource pack service", packService::stop);
        }
        runDisableStep("recipe discovery refresher", this::stopRecipeDiscoveryRefresher);
        TwoHandedEquipmentObserver observer = equipmentObserver;
        if (observer != null) {
            runDisableStep("equipment observer", observer::stop);
        }
        @NonNull List<@NonNull ItemModule> modulesToDisable = modules;
        modules = Objects.requireNonNull(List.of());
        for (ItemModule module : modulesToDisable) {
            runDisableStep("module " + module.getClass().getSimpleName(), module::onDisable);
        }
        AuraManager auras = auraManager;
        if (auras != null) {
            runDisableStep("aura manager", auras::stop);
        }
        CooldownManager cooldowns = cooldownManager;
        if (cooldowns != null) {
            runDisableStep("cooldown manager", cooldowns::clearAll);
        }
        TemporaryShieldManager shields = temporaryShieldManager;
        if (shields != null) {
            runDisableStep("temporary shield manager", shields::stop);
        }
        pepin.pepeforge.util.ui.BossBarManager bossBars = bossBarManager;
        if (bossBars != null) {
            runDisableStep("boss bar manager", bossBars::clearAll);
        }
        StatisticsManager stats = statsManager;
        if (stats != null) {
            runDisableStep("statistics flush", stats::forceSave);
        }
        HandlerList.unregisterAll(this);
    }

    /**
     * Runs one independent shutdown step. A failing step is logged with its stack trace and does not
     * prevent later steps, such as the statistics flush, from running.
     */
    private void runDisableStep(String stepName, Runnable step) {
        try {
            step.run();
        } catch (RuntimeException exception) {
            getLogger().log(Level.SEVERE, "Failed to stop " + stepName + " during plugin disable", exception);
        }
    }

    public ReloadResult reloadPlugin() {
        if (!reloading.compareAndSet(false, true)) {
            return ReloadResult.IN_PROGRESS;
        }
        try {
            // Parse before tearing anything down so an invalid file keeps the current runtime intact.
            YamlConfiguration loadedConfig = loadConfigFile(
                    "The reload was aborted and the previous configuration remains active. "
                            + "Fix the file and run /pepeforge reload.");
            if (loadedConfig == null) {
                closeConfigMenus();
                return ReloadResult.CONFIG_INVALID;
            }
            reloadRuntime(loadedConfig);
            return ReloadResult.RELOADED;
        } finally {
            reloading.set(false);
        }
    }

    private void reloadRuntime(YamlConfiguration loadedConfig) {
        stopConfigMenus();
        if (statsManager != null) {
            statsManager.forceSave();
        }
        if (resourcePackService != null) {
            resourcePackService.stop();
        }
        stopRecipeDiscoveryRefresher();
        if (equipmentObserver != null) {
            equipmentObserver.stop();
        }
        HandlerList.unregisterAll(this);
        if (auraManager != null) {
            auraManager.stop();
        }
        if (cooldownManager != null) {
            cooldownManager.clearAll();
        }
        @NonNull List<@NonNull ItemModule> modulesToDisable = modules;
        modules = Objects.requireNonNull(List.of());
        for (ItemModule module : modulesToDisable) {
            module.onDisable();
        }
        if (temporaryShieldManager != null) {
            temporaryShieldManager.stop();
        }
        if (bossBarManager != null) {
            bossBarManager.clearAll();
        }

        activateConfig(loadedConfig);

        getServer().getPluginManager().registerEvents(new DamageFlow(), this);
        lang = new PluginLang(this);
        ItemTextRenderer textRenderer = new ItemTextRenderer(this, lang);
        crimsonSwordManager = new CrimsonSwordManager(this, textRenderer);
        ObsidianGlaiveSettings obsidianGlaiveSettings = ObsidianGlaiveSettings.fromConfig(getConfig());
        ObsidianGlaiveItemState obsidianGlaiveItemState = new ObsidianGlaiveItemState(this, obsidianGlaiveSettings);
        RapierSettings rapierSettings = RapierSettings.fromConfig(getConfig());
        IceRapierSettings iceRapierSettings = IceRapierSettings.fromConfig(getConfig());
        CrescentKhopeshSettings crescentKhopeshSettings = CrescentKhopeshSettings.fromConfig(getConfig());
        EmberfangSettings emberfangSettings = EmberfangSettings.fromConfig(getConfig());
        ChiselSettings chiselSettings = ChiselSettings.fromConfig(getConfig());
        itemRuntime = ItemRuntime.create(this, lang, textRenderer, crimsonSwordManager,
                obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings);
        equipmentObserver = new TwoHandedEquipmentObserver(this);
        getServer().getPluginManager().registerEvents(equipmentObserver, this);
        cooldownManager = new CooldownManager(this);
        bossBarManager = new pepin.pepeforge.util.ui.BossBarManager(this);
        temporaryShieldManager = new TemporaryShieldManager(this, lang, bossBarManager);
        resourcePackService = new ResourcePackService(this);
        getServer().getPluginManager().registerEvents(resourcePackService, this);
        resourcePackService.start();

        boolean migrationEnabled = getConfig().getBoolean("migration.enabled", true);
        pepin.pepeforge.item.ItemMigrator itemMigrator = new pepin.pepeforge.item.ItemMigrator(
                this, itemRuntime.factory(), itemRuntime.identification(), itemRuntime.availability(),
                itemRuntime.rapierUpdater(), itemRuntime.solarShieldUpdater(),
                migrationEnabled, obsidianGlaiveItemState);
        
        getServer().getPluginManager().registerEvents(
                new StatisticsListener(statsManager, itemRuntime.identification()), this);
        getServer().getPluginManager().registerEvents(new pepin.pepeforge.item.ItemMigrationListener(itemMigrator), this);
        getServer().getPluginManager().registerEvents(new CustomItemsMenuListener(lang,
                itemRuntime.identification(), itemRuntime.availability(), equipmentObserver), this);
        registerConfigMenuListener();

        getServer().getPluginManager().registerEvents(new SmithingUpgradeListener(itemRuntime.factory(),
                itemRuntime.identification(), itemRuntime.availability(), itemRuntime.rapierUpdater()), this);

        registerPassiveAuras();
        auraManager.startTask();

        registerModules(obsidianGlaiveSettings, obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings, chiselSettings);
        equipmentObserver.start();
        // Shield consumption must follow item damage adjustments at the same event priority.
        getServer().getPluginManager().registerEvents(temporaryShieldManager, this);
        registerRecipeDiscoveryRefresher();

        PepeForgeCommand commandExecutor = new PepeForgeCommand(this, lang, itemRuntime.factory(),
                itemRuntime.registry(), itemRuntime.identification(), itemRuntime.availability(),
                crimsonSwordManager, statsManager, itemMigrator, equipmentObserver);
        PluginCommand command = getCommand("pepeforge");
        if (command != null) {
            command.setExecutor(commandExecutor);
            command.setTabCompleter(commandExecutor);
        }

        recipeDiscoveryRefresher.refreshAllOnlinePlayers();
        updateMetrics();
    }

    public void openConfigMenu(Player player) {
        if (configFileInvalid) {
            player.sendMessage(lang.message("messages.config.config_invalid"));
            return;
        }
        ConfigMenuListener listener = configMenuListener;
        if (!reloading.get() && listener != null) {
            listener.open(player);
        }
    }

    /**
     * Returns the active configuration, loading it strictly on first use. It is replaced only after
     * {@code config.yml} parses successfully, so a broken file on disk never replaces the settings in use.
     */
    @Override
    public @NonNull FileConfiguration getConfig() {
        FileConfiguration config = activeConfig;
        if (config == null) {
            reloadConfig();
            config = activeConfig;
            if (config == null) {
                throw new IllegalStateException("PepeForge configuration could not be loaded from "
                        + configStore().configFile());
            }
        }
        return config;
    }

    /**
     * Re-reads {@code config.yml} strictly. On a parse error the previous configuration stays active.
     */
    @Override
    public void reloadConfig() {
        YamlConfiguration loadedConfig = loadConfigFile("The previous configuration remains active.");
        if (loadedConfig != null) {
            activeConfig = loadedConfig;
            configFileInvalid = false;
        }
    }

    /**
     * Saves the active configuration unless {@code config.yml} on disk is known to be unparseable; writing then
     * would overwrite the file the administrator is fixing.
     */
    @Override
    public void saveConfig() {
        if (configFileInvalid) {
            getLogger().warning("Skipped saving " + PluginConfigStore.CONFIG_FILE
                    + " because the file on disk could not be parsed. Fix it and run /pepeforge reload.");
            return;
        }
        super.saveConfig();
    }

    private @Nullable YamlConfiguration loadConfigFile(String failureOutcome) {
        try {
            return configStore().load();
        } catch (ConfigLoadException exception) {
            configFileInvalid = true;
            configStore().reportLoadFailure(exception, failureOutcome);
            return null;
        }
    }

    private void activateConfig(YamlConfiguration loadedConfig) {
        activeConfig = loadedConfig;
        configFileInvalid = false;
        migrateAnchorMechanicConfig();
        loadedConfig.options().copyDefaults(true);
        saveConfig();
        configStore().rememberLastGood();
    }

    private PluginConfigStore configStore() {
        PluginConfigStore store = configStore;
        if (store == null) {
            store = new PluginConfigStore(getDataFolder().toPath(), () -> getResource("config.yml"), getLogger());
            configStore = store;
        }
        return store;
    }

    private void closeConfigMenus() {
        ConfigMenuListener listener = configMenuListener;
        if (listener != null) {
            listener.closeAll();
        }
    }

    private void registerConfigMenuListener() {
        configMenuListener = new ConfigMenuListener(this, itemRuntime.registry(), itemRuntime.factory(),
                itemRuntime.identification(), itemRuntime.availability(), lang);
        getServer().getPluginManager().registerEvents(configMenuListener, this);
    }

    private void stopConfigMenus() {
        ConfigMenuListener listener = configMenuListener;
        configMenuListener = null;
        if (listener != null) {
            listener.stop();
        }
    }

    private void stopRecipeDiscoveryRefresher() {
        if (recipeDiscoveryRefresher != null) {
            recipeDiscoveryRefresher.stop();
            recipeDiscoveryRefresher = null;
        }
    }

    private void registerPassiveAuras() {
        auraManager.registerPassiveAura(new CrescentAuraEffect(
                itemRuntime.identification(), itemRuntime.availability()));
        auraManager.registerPassiveAura(new StormcleaverAuraEffect(this,
                itemRuntime.identification(), itemRuntime.availability()));
    }

    public PluginLang getPluginLang() {
        return lang;
    }

    private void migrateAnchorMechanicConfig() {
        String[] keys = {
                "ability_cooldown",
                "snare_duration",
                "snare_cooldown",
                "ability_range",
                "snare_enabled",
                "hook_enabled"
        };

        boolean changed = false;
        for (String key : keys) {
            String oldPath = "items.anchor." + key;
            String newPath = "mechanics.anchor." + key;
            if (!getConfig().isSet(oldPath)) {
                continue;
            }

            if (!getConfig().isSet(newPath)) {
                getConfig().set(newPath, getConfig().get(oldPath));
            }
            getConfig().set(oldPath, null);
            changed = true;
        }

        if (changed) {
            saveConfig();
        }
    }
}
