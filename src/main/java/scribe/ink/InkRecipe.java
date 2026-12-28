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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class InkRecipe {
	public static final Codec<InkRecipe> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.fieldOf("format").orElse("crafting_with_ink").forGetter(r -> r.format),
		Ingredient.CODEC.fieldOf("ingredient").orElse(Ingredient.EMPTY).forGetter(r -> r.ingredient),
		DyeColor.CODEC.fieldOf("color").forGetter(r -> r.color),
		Ingredient.CODEC.fieldOf("inputs").orElse(List.of()).forGetter(r -> r.inputs)
	).apply(i, new InkRecipe()));

	public static final RecipeSerializer<InkRecipe> SERIALIZER = new RecipeSerializer<InkRecipe>() {
		@Override
		public InkRecipe fromJson(ResourceLocation location, com.google.gson.JsonObject json) {
			String format = json.has("format") ? json.get("format").getAsString() : "crafting_with_ink";
			Ingredient ingredient = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("ingredient")).resultOrThrow();
			DyeColor color = DyeColor.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("color")).resultOrThrow();
			Ingredient inputs = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("inputs")).resultOrThrow();
			return new InkRecipe(format, ingredient, color, inputs);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, InkRecipe recipe) {
			buf.writeUtf(recipe.format);
			recipe.color.write(buf);
			buf.writeBoolean(recipe.ingredient.test(net.minecraft.world.item.Items.STICK));
			buf.writeBoolean(recipe.inputs.test(net.minecraft.world.item.Items.DYE));
		}

		@Override
		public InkRecipe fromNetwork(ResourceLocation location, FriendlyByteBuf buf) {
			String format = buf.readUtf();
			boolean hasIngredient1 = buf.readBoolean();
			boolean hasIngredient2 = buf.readBoolean();
			Ingredient ingredient = Ingredient.EMPTY;
			Ingredient inputs = Ingredient.EMPTY;
			if (hasIngredient1) ingredient = Ingredient.of(net.minecraft.world.item.Items.STICK);
			if (hasIngredient2) inputs = Ingredient.of(net.minecraft.world.item.Items.DYE);
			return new InkRecipe(format, ingredient, DyeColor.WHITE, inputs);
		}

		@Override
		public ResourceLocation getId() {
			return null;
		}
	};

	private final String format;
	private final Ingredient ingredient;
	private final DyeColor color;
	private final Ingredient inputs;

	private InkRecipe() {
		this.format = "crafting_with_ink";
		this.ingredient = Ingredient.EMPTY;
		this.color = DyeColor.WHITE;
		this.inputs = Ingredient.EMPTY;
	}

	public InkRecipe(String format, Ingredient ingredient, DyeColor color, Ingredient inputs) {
		this.format = format;
		this.ingredient = ingredient;
		this.color = color;
		this.inputs = inputs;
	}
}