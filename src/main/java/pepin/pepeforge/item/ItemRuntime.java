package pepin.pepeforge.item;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.text.ConfiguredItemTexts;
import pepin.pepeforge.item.factory.BaseItemBuilder;
import pepin.pepeforge.item.factory.DefaultItemRegistryFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.emberfang.EmberfangItemUpdater;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;
import pepin.pepeforge.weapons.katana.KatanaVisualUpdater;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.rapier.IceRapierSettings;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.rapier.RapierSettings;
import pepin.pepeforge.weapons.solarshield.SolarShieldVisualUpdater;

import java.util.Objects;

public record ItemRuntime(
        ItemRegistry registry,
        ItemFactory factory,
        ItemIdentificationService identification,
        ItemAvailabilityService availability,
        RapierItemUpdater rapierUpdater,
        KatanaVisualUpdater katanaUpdater,
        SolarShieldVisualUpdater solarShieldUpdater,
        EmberfangItemUpdater emberfangUpdater,
        ConfiguredItemUpdater configuredUpdater) {

    public ItemRuntime {
        Objects.requireNonNull(registry);
        Objects.requireNonNull(factory);
        Objects.requireNonNull(identification);
        Objects.requireNonNull(availability);
        Objects.requireNonNull(rapierUpdater);
        Objects.requireNonNull(katanaUpdater);
        Objects.requireNonNull(solarShieldUpdater);
        Objects.requireNonNull(emberfangUpdater);
        Objects.requireNonNull(configuredUpdater);
    }

    public static ItemRuntime create(JavaPlugin plugin, PluginLang lang, ItemTextRenderer textRenderer,
                                     CrimsonSwordManager crimsonSwordManager,
                                     ObsidianGlaiveItemState glaiveItemState,
                                     RapierSettings rapierSettings, IceRapierSettings iceRapierSettings,
                                     CrescentKhopeshSettings khopeshSettings,
                                     EmberfangSettings emberfangSettings) {
        BaseItemBuilder builder = new BaseItemBuilder(new NamespacedKey(plugin, "item_id"), lang,
                () -> plugin.getConfig().getBoolean("translations.use_client_side", true),
                () -> plugin.getConfig().getString("translations.server_language", "en_us"));
        RapierItemUpdater rapierUpdater = new RapierItemUpdater(plugin, lang, textRenderer, rapierSettings,
                iceRapierSettings);
        KatanaVisualUpdater katanaUpdater = new KatanaVisualUpdater(plugin);
        SolarShieldVisualUpdater solarShieldUpdater = new SolarShieldVisualUpdater(plugin);
        EmberfangItemUpdater emberfangUpdater = new EmberfangItemUpdater(plugin, textRenderer, emberfangSettings);
        ItemRegistry registry = DefaultItemRegistryFactory.create(builder, textRenderer, glaiveItemState,
                rapierUpdater, khopeshSettings, crimsonSwordManager, solarShieldUpdater, emberfangUpdater);
        ConfiguredItemUpdater configuredUpdater = new ConfiguredItemUpdater(new NamespacedKey(plugin, "item_id"),
                ConfiguredItemTexts.create(plugin::getConfig, textRenderer, glaiveItemState.settings(),
                        khopeshSettings, rapierUpdater, crimsonSwordManager, emberfangUpdater));
        return new ItemRuntime(registry, new ItemFactory(registry, configuredUpdater::refresh),
                new ItemIdentificationService(plugin, registry, lang),
                new ItemAvailabilityService(plugin, registry), rapierUpdater, katanaUpdater,
                solarShieldUpdater, emberfangUpdater, configuredUpdater);
    }
}
