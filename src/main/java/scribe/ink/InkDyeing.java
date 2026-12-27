package scribe.ink;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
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
import org.jspecify.annotations.Nullable;

public class InkDyeing extends ShapelessRecipe {
	public static final MapCodec<InkDyeing> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Codec.INT.fieldOf("id").orElse(0).forGetter(r -> r.id),
		DyeColor.CODEC.fieldOf("color").forGetter(r -> r.color),
		Ingredient.CODEC.fieldOf("ingredients").forGetter(r -> r.ingredients)
	).apply(i, InkDyeing::new));
	public static final StreamCodec<ByteBuf, InkDyeing> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VARINT, r -> r.id,
		DyeColor.STREAM_CODEC, r -> r.color,
		Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredients,
		InkDyeing::new);
	public static final RecipeSerializer<InkDyeing> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final int id;
	private final DyeColor color;
	private final Ingredient ingredients;

	public InkDyeing(int id, DyeColor color, Ingredient ingredients) {
		super(ingredients, new ItemStack(Items.INK_SACK));
		this.id = id;
		this.color = color;
		this.ingredients = ingredients;
	}

	public DyeColor color() {
		return this.color;
	}

	@Override
	public boolean matches(NonNullList<ItemStack> ingredients, Level level) {
		return colorOf(ingredients) == this.color;
	}

	public static @Nullable DyeColor colorOf(NonNullList<ItemStack> ingredients) {
		if (ingredients.size() != 2) {
			return null;
		}
		ItemStack pot = ItemStack.EMPTY;
		ItemStack dye = ItemStack.EMPTY;
		for (ItemStack stack : ingredients) {
			if (stack.isEmpty()) {
				continue;
			}
			if (InkPots.isInk(stack)) {
				pot = stack;
			} else {
				dye = stack;
			}
		}
		if (pot.isEmpty() || !InkPots.isPlainDye(dye)) {
			return null;
		}
		scribe.compat.DataComponents.DYE dyeComponent = scribe.compat.ScribeComponents.get(dye, scribe.compat.DataComponents.DYE);
		return dyeComponent != null && dyeComponent == InkPots.color(pot) ? dyeComponent : null;
	}

	@Override
	public ItemStack assemble(NonNullList<ItemStack> ingredients) {
		return InkPots.make(this.color);
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems() {
		return NonNullList.withSize(2, ItemStack.EMPTY);
	}

	@Override
	public RecipeSerializer<InkDyeing> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public List<RecipeDisplay> display() {
		List<SlotDisplay> pots = new ArrayList<>();
		for (DyeColor other : DyeColor.values()) {
			if (other != this.color) {
				pots.add(new SlotDisplay.ItemStackSlotDisplay(InkPots.template(other)));
			}
		}
		return List.of(new ShapelessCraftingRecipeDisplay(List.of(new SlotDisplay.ItemSlotDisplay(Items.DYE.pick(this.color)), new SlotDisplay.Composite(pots)),
			new SlotDisplay.ItemStackSlotDisplay(InkPots.template(this.color)), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
	}

	private static List<Item> otherDyes(DyeColor color) {
		List<Item> dyes = new ArrayList<>();
		for (DyeColor other : DyeColor.values()) {
			if (other != color) {
				dyes.add(Items.DYE.pick(other));
			}
		}
		return dyes;
	}
}