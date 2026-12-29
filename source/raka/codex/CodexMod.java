package raka.codex;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("codex")
public class CodexMod {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("codex");
    public static final DeferredItem<Item> SIGIL = ITEMS.registerSimpleItem("sigil", new Item.Properties().rarity(Rarity.UNCOMMON));

    public CodexMod(IEventBus bus) {
        ITEMS.register(bus);
        if (FMLEnvironment.dist.isClient()) Narrator.init();
    }
}
