package scribe.ink;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class InkDyeing extends ShapelessRecipe {
	public static final Codec<InkDyeing> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.INT.fieldOf("id").orElse(0).forGetter(r -> r.id),
		DyeColor.CODEC.fieldOf("color").forGetter(r -> r.color),
		Ingredient.CODEC.fieldOf("ingredients").forGetter(r -> r.ingredients)
	).apply(i, InkDyeing::new));

	public static final RecipeSerializer<InkDyeing> SERIALIZER = new RecipeSerializer<InkDyeing>() {
		@Override
		public InkDyeing fromJson(ResourceLocation location, com.google.gson.JsonObject json) {
			int id = json.has("id") ? json.get("id").getAsInt() : 0;
			DyeColor color = DyeColor.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("color")).resultOrThrow();
			Ingredient ingredients = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("ingredients")).resultOrThrow();
			return new InkDyeing(id, color, ingredients);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, InkDyeing recipe) {
			buf.writeInt(recipe.id);
			recipe.color.write(buf);
			buf.writeBoolean(recipe.ingredients.test(net.minecraft.world.item.Items.DYE));
		}

		@Override
		public InkDyeing fromNetwork(ResourceLocation location, FriendlyByteBuf buf) {
			int id = buf.readInt();
			DyeColor color = DyeColor.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, buf.readUtf()).resultOrThrow();
			Ingredient ingredients = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, buf.readUtf()).resultOrThrow();
			return new InkDyeing(id, color, ingredients);
		}

		@Override
		public ResourceLocation getId() {
			return null;
		}
	};

	private final int id;
	private final DyeColor color;
	private final Ingredient ingredients;

	public InkDyeing(int id, DyeColor color, Ingredient ingredients) {
		super(ingredients, new ItemStack(Items.INK_SACK));
		this.id = id;
		this.color = color;
		this.ingredients = ingredients;
	}

	@Override
	public boolean matches(NonNullList<ItemStack> ingredients, Level level) {
		if (ingredients.size() != 2) {
			return false;
		}
		ItemStack pot = ItemStack.EMPTY;
		ItemStack dye = ItemStack.EMPTY;
		for (ItemStack stack : ingredients) {
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(Items.INK_SACK)) {
				pot = stack;
			} else if (stack.getItem() == Items.DYE) {
				dye = stack;
			}
		}
		if (pot.isEmpty() || dye.isEmpty()) {
			return false;
		}
		return true;
	}

	@Override
	public ItemStack assemble(NonNullList<ItemStack> ingredients) {
		return new ItemStack(Items.INK_SACK);
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems() {
		return NonNullList.withSize(2, ItemStack.EMPTY);
	}
}