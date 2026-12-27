package scribe.ink;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.friendly.ByteBuf;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import scribe.colors.DyeCarry;

public class InkRecipe {
	private InkRecipe() {}

	public static final MapCodec<InkRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Ingredient.CODEC.fieldOf("ingredients").forGetter(r -> r.ingredients),
		Ingredient.CODEC.fieldOf("ink").forGetter(r -> r.ink),
		Codec.INT.fieldOf("generation").orElse(0).forGetter(r -> r.generation)
	).apply(i, InkRecipe::new));

	public static final StreamCodec<ByteBuf, InkRecipe> STREAM_CODEC = StreamCodec.composite(
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredients,
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.ink,
		Codec.INT_STREAM_CODEC, r -> r.generation,
		InkRecipe::new);

	public static final RecipeSerializer<InkRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final List<Ingredient> ingredients;
	private final Ingredient ink;
	private final int generation;

	public InkRecipe(List<Ingredient> ingredients, Ingredient ink, int generation) {
		this.ingredients = List.copyOf(ingredients);
		this.ink = ink;
		this.generation = generation;
	}

	public List<Ingredient> ingredients() {
		return this.ingredients;
	}

	public Ingredient ink() {
		return this.ink;
	}

	public int generation() {
		return this.generation;
	}

	public static boolean matches(List<Ingredient> ingredients, Ingredient ink, NonNullList<ItemStack> inputs) {
		if (inputs.size() != ingredients.size() + 1) {
			return false;
		}
		boolean inked = false;
		List<ItemStack> others = java.util.Collections.emptyList();
		for (ItemStack stack : inputs) {
			if (stack.isEmpty()) {
				continue;
			}
			if (!inked && InkPots.isInk(stack) && ink.test(stack)) {
				inked = true;
			}
		}
		return inked;
	}

	public static ItemStack assemble(List<Ingredient> ingredients, Ingredient ink, ItemStack result) {
		return DyeCarry.crafted(result, ingredients, ink);
	}
}