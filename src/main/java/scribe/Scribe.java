package scribe;

import scribe.binding.Bookbinding;
import scribe.colors.ColorSetup;
import scribe.config.ScribeConfig;
import scribe.network.Payloads;
import scribe.placed.PlacedBooks;
import scribe.server.ServerBooks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Scribe.MOD_ID)
public final class Scribe {
	public static final String MOD_ID = "scribe";
	public static final Logger LOGGER = LoggerFactory.getLogger("Scribe");

	public Scribe() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.register(this);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void onRegister(RegisterEvent event) {
		event.register(Registries.RECIPE_SERIALIZER, helper -> {
			helper.register(Scribe.id("bookbinding"), scribe.binding.BookbindingRecipe.SERIALIZER);
			helper.register(Scribe.id("ink_dyeing"), scribe.ink.InkDyeing.SERIALIZER);
		});
		event.register(Registries.LOOT_FUNCTION_TYPE, helper -> {
			helper.register(Scribe.id("random_dye"), scribe.colors.RandomDyeFunction.TYPE);
		});
	}

	@SubscribeEvent
	public void onCommonSetup(FMLCommonSetupEvent event) {
		ScribeConfig.get();
		ColorSetup.init();
		Bookbinding.init();
		Payloads.register();
		ServerBooks.init();
		LibrarianLecterns.init();
		LibrarianReading.init();
		PlacedBooks.init();
		scribe.ink.InkPots.init();
		scribe.command.ReloadCommand.init();
		scribe.command.AuthorCommand.init();
		scribe.data.ScribeBooks.init();
		scribe.command.BookCommand.init();
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
