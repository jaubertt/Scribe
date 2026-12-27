package scribe.colors;

import scribe.Scribe;
import scribe.compat.ForgeEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;

/** Forge port of ColorSetup: registers loot function type and dye options. */
public final class ColorSetup {
	public static final String SHELF_VARIANTS_MOD = "lolmcbv";
	public static final ResourceLocation BOOKS_PACK = Scribe.id("books");

	private ColorSetup() {
	}

	public static void init() {
		TableDye.register();
		Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Scribe.id("random_dye"), RandomDyeFunction.MAP_CODEC);
		TableDyeing.init();
		if (ModList.get().isLoaded(SHELF_VARIANTS_MOD)) {
			// compat pack for Shelf Variants is loaded from data/scribe/ automatically
		}
	}
}
