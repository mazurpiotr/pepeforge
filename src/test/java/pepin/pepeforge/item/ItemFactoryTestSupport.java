package pepin.pepeforge.item;

import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.text.ItemTextRenderer;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.weapons.crimsonsword.CrimsonSwordManager;
import pepin.pepeforge.weapons.crescentkhopesh.CrescentKhopeshSettings;
import pepin.pepeforge.weapons.emberfang.EmberfangSettings;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveSettings;
import pepin.pepeforge.weapons.rapier.IceRapierSettings;
import pepin.pepeforge.weapons.rapier.RapierSettings;

public final class ItemFactoryTestSupport {
    private ItemFactoryTestSupport() {
    }

    public static ItemFactory create(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson) {
        return createRuntime(plugin, lang, crimson).factory();
    }

    public static ItemFactory create(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson,
                                     ItemTextRenderer renderer) {
        return createRuntime(plugin, lang, crimson, renderer).factory();
    }

    public static ItemFactory create(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson,
                                     ItemTextRenderer renderer, ObsidianGlaiveItemState glaiveState) {
        return createRuntime(plugin, lang, crimson, renderer, glaiveState).factory();
    }

    public static ItemRuntime createRuntime(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson) {
        return createRuntime(plugin, lang, crimson, new ItemTextRenderer(plugin, lang));
    }

    public static ItemRuntime createRuntime(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson,
                                            ItemTextRenderer renderer) {
        return createRuntime(plugin, lang, crimson, renderer,
                new ObsidianGlaiveItemState(plugin, ObsidianGlaiveSettings.fromConfig(plugin.getConfig())));
    }

    public static ItemRuntime createRuntime(JavaPlugin plugin, PluginLang lang, CrimsonSwordManager crimson,
                                            ItemTextRenderer renderer, ObsidianGlaiveItemState glaiveState) {
        CrimsonSwordManager crimsonManager = crimson != null ? crimson
                : org.mockito.Mockito.mock(CrimsonSwordManager.class);
        return ItemRuntime.create(plugin, lang, renderer, crimsonManager, glaiveState,
                RapierSettings.fromConfig(plugin.getConfig()),
                IceRapierSettings.fromConfig(plugin.getConfig()), CrescentKhopeshSettings.fromConfig(plugin.getConfig()),
                EmberfangSettings.fromConfig(plugin.getConfig()));
    }
}
