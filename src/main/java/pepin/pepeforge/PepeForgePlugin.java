package pepin.pepeforge;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import pepin.pepeforge.command.InactivePepeForgeCommand;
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
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.util.combat.TwoHandedEquipmentObserver;
import pepin.pepeforge.util.aura.AuraManager;
import pepin.pepeforge.util.combat.DamageFlow;
import pepin.pepeforge.util.combat.TemporaryShieldManager;
import pepin.pepeforge.util.cooldown.CooldownManager;
import pepin.pepeforge.resourcepack.ResourcePackService;
import pepin.pepeforge.weapons.crescent.CrescentAuraEffect;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.recipe.AnvilCombineListener;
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

import java.io.IOException;
import java.nio.file.Path;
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
    private volatile TwoHandedEquipmentObserver equipmentObserver;
    private Metrics metrics;
    private volatile ConfigMenuListener configMenuListener;
    private final AtomicBoolean reloading = new AtomicBoolean();
    private volatile @Nullable PluginConfigStore configStore;
    private volatile @Nullable FileConfiguration activeConfig;
    /** Set while {@code config.yml} on disk cannot be parsed; blocks writes that would overwrite it. */
    private volatile boolean configFileInvalid;
    /** Set after a failed reload while the configuration from {@code config.yml} is not active; blocks writes. */
    private volatile boolean configRejected;
    /** Set while a reload prepares a configuration that is not yet written to disk. */
    private volatile boolean configStaged;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        YamlConfiguration loadedConfig = loadConfigFile(
                "PepeForge has been disabled. Fix the file and restart the server.");
        if (loadedConfig == null) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        stageConfig(loadedConfig);
        logBootMessage();
        try {
            startRuntime(prepareRuntime());
        } catch (RuntimeException | LinkageError exception) {
            // Startup boundary: any failure leaves a partial runtime, which onDisable tears down.
            getLogger().log(Level.SEVERE, "PepeForge could not start and has been disabled. "
                    + "Fix the problem above and restart the server.", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        commitConfig();
    }

    private void logBootMessage() {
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
    }

    /**
     * Settings and services derived from the active configuration and language files. Building them does not
     * register anything with the server, so a failure here leaves the running runtime untouched.
     */
    record PreparedRuntime(PluginLang lang, CrimsonSwordManager crimsonSwordManager, ItemRuntime itemRuntime,
            ObsidianGlaiveSettings obsidianGlaiveSettings, ObsidianGlaiveItemState obsidianGlaiveItemState,
            RapierSettings rapierSettings, IceRapierSettings iceRapierSettings,
            CrescentKhopeshSettings crescentKhopeshSettings, EmberfangSettings emberfangSettings,
            ChiselSettings chiselSettings) {
    }

    PreparedRuntime prepareRuntime() {
        PluginLang preparedLang = new PluginLang(this);
        ItemTextRenderer textRenderer = new ItemTextRenderer(this, preparedLang);
        CrimsonSwordManager preparedCrimsonSwordManager = new CrimsonSwordManager(this, textRenderer);
        ObsidianGlaiveSettings obsidianGlaiveSettings = ObsidianGlaiveSettings.fromConfig(getConfig());
        ObsidianGlaiveItemState obsidianGlaiveItemState = new ObsidianGlaiveItemState(this, obsidianGlaiveSettings);
        RapierSettings rapierSettings = RapierSettings.fromConfig(getConfig());
        IceRapierSettings iceRapierSettings = IceRapierSettings.fromConfig(getConfig());
        CrescentKhopeshSettings crescentKhopeshSettings = CrescentKhopeshSettings.fromConfig(getConfig());
        EmberfangSettings emberfangSettings = EmberfangSettings.fromConfig(getConfig());
        ChiselSettings chiselSettings = ChiselSettings.fromConfig(getConfig());
        ItemRuntime preparedItemRuntime = ItemRuntime.create(this, preparedLang, textRenderer,
                preparedCrimsonSwordManager, obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings);
        // Creating every item renders its name and lore, so a broken language template fails before teardown.
        for (String itemId : preparedItemRuntime.registry().itemIds()) {
            preparedItemRuntime.factory().create(itemId);
        }
        return new PreparedRuntime(preparedLang, preparedCrimsonSwordManager, preparedItemRuntime,
                obsidianGlaiveSettings, obsidianGlaiveItemState, rapierSettings, iceRapierSettings,
                crescentKhopeshSettings, emberfangSettings, chiselSettings);
    }

    /**
     * Registers a prepared runtime with the server. On failure, the fields already show every part that was
     * started, so {@link #stopRuntime(boolean)} can tear down the partial runtime.
     */
    void startRuntime(PreparedRuntime prepared) {
        lang = prepared.lang();
        crimsonSwordManager = prepared.crimsonSwordManager();
        itemRuntime = prepared.itemRuntime();
        PluginManager pluginManager = getServer().getPluginManager();

        pluginManager.registerEvents(new DamageFlow(), this);
        equipmentObserver = new TwoHandedEquipmentObserver(this);
        pluginManager.registerEvents(equipmentObserver, this);
        if (statsManager == null) {
            statsManager = new StatisticsManager(this);
        }
        pluginManager.registerEvents(new StatisticsListener(this, statsManager, itemRuntime.identification()), this);

        boolean migrationEnabled = getConfig().getBoolean("migration.enabled", true);
        pepin.pepeforge.item.ItemMigrator itemMigrator = new pepin.pepeforge.item.ItemMigrator(
                this, itemRuntime.factory(), itemRuntime.identification(), itemRuntime.availability(),
                itemRuntime.rapierUpdater(), itemRuntime.solarShieldUpdater(),
                migrationEnabled, prepared.obsidianGlaiveItemState());
        pluginManager.registerEvents(new pepin.pepeforge.item.ItemMigrationListener(itemMigrator), this);
        pluginManager.registerEvents(new pepin.pepeforge.item.ConfiguredItemListener(
                itemRuntime.configuredUpdater()), this);

        cooldownManager = new CooldownManager(this);
        bossBarManager = new pepin.pepeforge.util.ui.BossBarManager(this);
        temporaryShieldManager = new TemporaryShieldManager(this, lang, bossBarManager);
        resourcePackService = new ResourcePackService(this);
        pluginManager.registerEvents(resourcePackService, this);
        resourcePackService.start();
        auraManager = new AuraManager(this);
        registerPassiveAuras();
        auraManager.startTask();

        enableModules(createModules(prepared));
        equipmentObserver.start();
        // Shield consumption must follow item damage adjustments at the same event priority.
        pluginManager.registerEvents(temporaryShieldManager, this);

        PepeForgeCommand commandExecutor = new PepeForgeCommand(this, lang, itemRuntime.factory(),
                itemRuntime.registry(), itemRuntime.identification(), itemRuntime.availability(),
                crimsonSwordManager, statsManager, itemMigrator, equipmentObserver);
        setCommandExecutor(commandExecutor, commandExecutor);

        pluginManager.registerEvents(new CustomItemsMenuListener(lang,
                itemRuntime.identification(), itemRuntime.availability(), equipmentObserver, statsManager), this);
        registerConfigMenuListener();

        registerRecipeDiscoveryRefresher();
        recipeDiscoveryRefresher.refreshAllOnlinePlayers();

        // Smithing upgrade listener restores custom model data for smithing recipes
        pluginManager.registerEvents(new AnvilCombineListener(itemRuntime.identification()), this);
        pluginManager.registerEvents(new pepin.pepeforge.util.combat.TwoHandedSwingListener(
                itemRuntime.identification(), itemRuntime.availability(), this::getConfig), this);
        pluginManager.registerEvents(new SmithingUpgradeListener(itemRuntime.factory(),
                itemRuntime.identification(), itemRuntime.availability(), itemRuntime.rapierUpdater()), this);

        updateMetrics();
    }

    private void setCommandExecutor(CommandExecutor executor, TabCompleter completer) {
        PluginCommand command = getCommand("pepeforge");
        if (command != null) {
            command.setExecutor(executor);
            command.setTabCompleter(completer);
        }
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
    
    private @NonNull List<@NonNull ItemModule> createModules(PreparedRuntime prepared) {
        return Objects.requireNonNull(List.of(
                new ChiselModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), prepared.chiselSettings()),
                new ScytheModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability()),
                new WindBladeModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang, cooldownManager, auraManager),
                new CrescentBowModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability()),
                new CrescentSpearModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang),
                new CrescentKhopeshModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), temporaryShieldManager, auraManager, prepared.crescentKhopeshSettings()),
                new ObsidianGlaiveModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), equipmentObserver, prepared.obsidianGlaiveSettings(),
                        prepared.obsidianGlaiveItemState()),
                new KatanaModule(this, itemRuntime.factory(), lang, cooldownManager, equipmentObserver,
                        itemRuntime.identification(), itemRuntime.availability(), itemRuntime.katanaUpdater()),
                new GreatswordModule(this, itemRuntime.factory(), itemRuntime.identification(),
                        itemRuntime.availability(), lang, equipmentObserver),
                new RapierModule(this, itemRuntime.factory(), lang, prepared.rapierSettings(), prepared.iceRapierSettings(),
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
                new EmberfangModule(this, itemRuntime.factory(), prepared.emberfangSettings(),
                        itemRuntime.identification(), itemRuntime.availability(), itemRuntime.emberfangUpdater())));
    }

    /**
     * Enables modules in order and publishes them once all are enabled. If one fails, the published list holds
     * the modules enabled so far and the failing one, so teardown also disables its partial state.
     */
    void enableModules(@NonNull List<@NonNull ItemModule> newModules) {
        List<@NonNull ItemModule> enabled = new ArrayList<>(newModules.size());
        try {
            for (ItemModule module : newModules) {
                enabled.add(module);
                module.onEnable();
            }
        } finally {
            modules = Objects.requireNonNull(List.copyOf(enabled));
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
        stopRuntime(true);
    }

    /**
     * Stops the active runtime. Each step is isolated, so a failing step does not skip later ones such as the
     * statistics flush. Safe to call for a partially started runtime and more than once.
     *
     * @param shutdown {@code true} when the plugin is disabled; metrics are kept across a reload
     */
    void stopRuntime(boolean shutdown) {
        runStopStep("config menus", this::stopConfigMenus);
        if (shutdown) {
            runStopStep("metrics", this::stopMetrics);
        }
        ResourcePackService packService = resourcePackService;
        resourcePackService = null;
        if (packService != null) {
            runStopStep("resource pack service", packService::stop);
        }
        runStopStep("recipe discovery refresher", this::stopRecipeDiscoveryRefresher);
        TwoHandedEquipmentObserver observer = equipmentObserver;
        equipmentObserver = null;
        if (observer != null) {
            runStopStep("equipment observer", observer::stop);
        }
        // Unregister first so no other region thread delivers events to modules that are being disabled.
        runStopStep("event listeners", () -> HandlerList.unregisterAll(this));
        @NonNull List<@NonNull ItemModule> modulesToDisable = modules;
        modules = Objects.requireNonNull(List.of());
        for (ItemModule module : modulesToDisable) {
            runStopStep("module " + module.getClass().getSimpleName(), module::onDisable);
        }
        AuraManager auras = auraManager;
        auraManager = null;
        if (auras != null) {
            runStopStep("aura manager", auras::stop);
        }
        CooldownManager cooldowns = cooldownManager;
        cooldownManager = null;
        if (cooldowns != null) {
            runStopStep("cooldown manager", cooldowns::clearAll);
        }
        TemporaryShieldManager shields = temporaryShieldManager;
        temporaryShieldManager = null;
        if (shields != null) {
            runStopStep("temporary shield manager", shields::stop);
        }
        pepin.pepeforge.util.ui.BossBarManager bossBars = bossBarManager;
        bossBarManager = null;
        if (bossBars != null) {
            runStopStep("boss bar manager", bossBars::clearAll);
        }
        StatisticsManager stats = statsManager;
        if (stats != null) {
            runStopStep("statistics flush", stats::forceSave);
        }
    }

    /**
     * Runs one independent shutdown step. A failing step is logged with its stack trace and does not
     * prevent later steps from running.
     */
    private void runStopStep(String stepName, Runnable step) {
        try {
            step.run();
        } catch (RuntimeException exception) {
            getLogger().log(Level.SEVERE, "Failed to stop " + stepName, exception);
        }
    }

    /**
     * Reloads configuration and rebuilds the runtime. The new runtime is prepared before the active one is
     * stopped; if it cannot start, the previous configuration is started again, and if that also fails the
     * plugin stays inactive until a later reload succeeds.
     */
    public ReloadResult reloadPlugin() {
        if (!reloading.compareAndSet(false, true)) {
            return ReloadResult.IN_PROGRESS;
        }
        try {
            // Parse before tearing anything down so an invalid file keeps the current runtime intact.
            YamlConfiguration loadedConfig = loadConfigFile(
                    "The reload was aborted and the previous configuration remains active. "
                            + "Fix the file and run /pepeforge reload.");
            closeConfigMenus();
            if (loadedConfig == null) {
                return ReloadResult.CONFIG_INVALID;
            }
            return rebuildRuntime(loadedConfig);
        } finally {
            reloading.set(false);
        }
    }

    private ReloadResult rebuildRuntime(YamlConfiguration loadedConfig) {
        FileConfiguration previousConfig = activeConfig;
        stageConfig(loadedConfig);
        PreparedRuntime prepared;
        try {
            prepared = prepareRuntime();
        } catch (RuntimeException | LinkageError exception) {
            // Reload boundary: report any failure to the sender instead of leaving a half-built runtime.
            getLogger().log(Level.SEVERE, "Reload aborted: the new configuration or language files could not "
                    + "be loaded. The current runtime and configuration remain active.", exception);
            rejectStagedConfig(previousConfig);
            return ReloadResult.VALIDATION_FAILED;
        }

        stopRuntime(false);
        try {
            startRuntime(prepared);
            commitConfig();
            return ReloadResult.RELOADED;
        } catch (RuntimeException | LinkageError exception) {
            getLogger().log(Level.SEVERE, "Reload failed while starting the new configuration. "
                    + "Restoring the previous configuration.", exception);
        }
        stopRuntime(false);
        rejectStagedConfig(previousConfig);

        if (previousConfig != null) {
            try {
                startRuntime(prepareRuntime());
                getLogger().warning("The previous configuration was restored. " + PluginConfigStore.CONFIG_FILE
                        + " on disk is not active; fix it and run /pepeforge reload.");
                return ReloadResult.ROLLED_BACK;
            } catch (RuntimeException | LinkageError exception) {
                getLogger().log(Level.SEVERE, "The previous configuration could not be restored. PepeForge is "
                        + "inactive until /pepeforge reload succeeds.", exception);
            }
            stopRuntime(false);
        }
        PluginLang currentLang = Objects.requireNonNull(lang, "PepeForge language is not loaded");
        InactivePepeForgeCommand inactiveCommand = new InactivePepeForgeCommand(this, currentLang);
        setCommandExecutor(inactiveCommand, inactiveCommand);
        return ReloadResult.FAILED;
    }

    public void refreshEquipmentAfterConfigurationChange() {
        TwoHandedEquipmentObserver observer = equipmentObserver;
        if (observer != null) {
            observer.refreshAfterConfigurationChange();
        }
    }

    public void openConfigMenu(Player player) {
        if (configFileInvalid) {
            player.sendMessage(lang.message("messages.config.config_invalid"));
            return;
        }
        if (configRejected) {
            player.sendMessage(lang.message("messages.config.config_rejected"));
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
     * Saves the active configuration unless it must not reach {@code config.yml}: when the file on disk cannot be
     * parsed or holds a rejected configuration, writing would overwrite the file the administrator is fixing.
     * While a reload is staged, the write is left to {@link #commitConfig()}.
     */
    @Override
    public void saveConfig() {
        if (configFileInvalid) {
            getLogger().warning("Skipped saving " + PluginConfigStore.CONFIG_FILE
                    + " because the file on disk could not be parsed. Fix it and run /pepeforge reload.");
            return;
        }
        if (configRejected) {
            getLogger().warning("Skipped saving " + PluginConfigStore.CONFIG_FILE
                    + " because the last reload failed and the file on disk is not active. "
                    + "Fix it and run /pepeforge reload.");
            return;
        }
        if (configStaged) {
            return;
        }
        Path configFile = configStore().configFile();
        try {
            getConfig().save(configFile.toFile());
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not save config to " + configFile, exception);
        }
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

    /**
     * Makes a parsed configuration active in memory without writing it, so the runtime can be prepared from it.
     */
    private void stageConfig(YamlConfiguration loadedConfig) {
        activeConfig = loadedConfig;
        configFileInvalid = false;
        configStaged = true;
        migrateAnchorMechanicConfig();
        loadedConfig.options().copyDefaults(true);
        ConfigSpec.validate(loadedConfig).forEach(getLogger()::warning);
    }

    /** Writes the staged configuration once its runtime has started and records it as the last good one. */
    private void commitConfig() {
        configStaged = false;
        configRejected = false;
        saveConfig();
        configStore().rememberLastGood();
    }

    /** Restores the previous configuration and blocks writes, because the file on disk is not active. */
    private void rejectStagedConfig(@Nullable FileConfiguration previousConfig) {
        activeConfig = previousConfig;
        configStaged = false;
        configRejected = true;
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
