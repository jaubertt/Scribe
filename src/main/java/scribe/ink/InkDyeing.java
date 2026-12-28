package scribe.ink;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class InkDyeing extends CustomRecipe {
	public static final RecipeSerializer<InkDyeing> SERIALIZER = new Serializer();

	private final DyeColor color;

	public InkDyeing(ResourceLocation id, DyeColor color) {
		super(id, CraftingBookCategory.MISC);
		this.color = color == null ? DyeColor.BLACK : color;
	}

	public DyeColor color() {
		return this.color;
	}

	@Override
	public boolean matches(CraftingContainer container, Level level) {
		ItemStack pot = ItemStack.EMPTY;
		ItemStack dye = ItemStack.EMPTY;
		int count = 0;
		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty()) continue;
			count++;
			if (InkPots.isInk(stack)) {
				pot = stack;
			} else {
				dye = stack;
			}
		}
		if (count != 2 || pot.isEmpty() || !InkPots.isPlainDye(dye)) {
			return false;
		}
		Object dyeComponent = scribe.compat.ScribeComponents.get(dye, scribe.compat.DataComponents.DYE);
		Object potColor = InkPots.color(pot);
		return dyeComponent != null && dyeComponent == potColor && dyeComponent == this.color;
	}

	@Override
	public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
		return InkPots.make(this.color);
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	static class Serializer implements RecipeSerializer<InkDyeing> {
		@Override
		public InkDyeing fromJson(ResourceLocation id, JsonObject json) {
			String colorName = json.has("color") ? json.get("color").getAsString() : "black";
			DyeColor color = DyeColor.byName(colorName, DyeColor.BLACK);
			return new InkDyeing(id, color);
		}

		@Override
		public @Nullable InkDyeing fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
			DyeColor color = DyeColor.byId(buf.readVarInt());
			return new InkDyeing(id, color);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, InkDyeing recipe) {
			buf.writeVarInt(recipe.color.getId());
		}
	}
}