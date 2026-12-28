package scribe.binding;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipe;
import org.jspecify.annotations.Nullable;
import scribe.config.ScribeConfig;

public final class BookbindingRecipe implements SmithingRecipe {
	public enum Part {
		STRAP("strap"),
		TRIM("trim"),
		CLASP("clasp");

		public static final Codec<Part> CODEC = Codec.STRING.xmap(part -> Part.values()[Integer.parseInt(part)], part -> String.valueOf(part.ordinal()));

		private final String name;

		Part(String name) {
			this.name = name;
		}

		public String getSerializedName() {
			return this.name;
		}
	}

	public static final MapCodec<BookbindingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Part.CODEC.fieldOf("part").forGetter(r -> r.part),
		Ingredient.CODEC.optionalFieldOf("template").forGetter(r -> r.template),
		Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
		Ingredient.CODEC.optionalFieldOf("addition").forGetter(r -> r.addition)
	).apply(i, BookbindingRecipe::new));

	public static final RecipeSerializer<BookbindingRecipe> SERIALIZER = new RecipeSerializer<BookbindingRecipe>() {
		@Override
		public BookbindingRecipe fromJson(ResourceLocation location, com.google.gson.JsonObject json) {
			Part part = Part.values()[json.has("part") ? json.get("part").getAsInt() : 0];
			Ingredient template = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("template")).orElse(Ingredient.EMPTY);
			Ingredient base = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("base")).resultOrThrow();
			Ingredient addition = Ingredient.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json.get("addition")).orElse(Ingredient.EMPTY);
			return new BookbindingRecipe(part, template, base, addition);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, BookbindingRecipe recipe) {
			recipe.part.ordinal().write(buf);
			buf.writeBoolean(recipe.template.isPresent());
			if (recipe.template.isPresent()) {
				recipe.template.get().toNetwork(buf);
			}
			buf.writeBoolean(recipe.base.isPresent());
			if (recipe.base.isPresent()) {
				recipe.base.toNetwork(buf);
			}
			buf.writeBoolean(recipe.addition.isPresent());
			if (recipe.addition.isPresent()) {
				recipe.addition.get().toNetwork(buf);
			}
		}

		@Override
		public BookbindingRecipe fromNetwork(ResourceLocation location, FriendlyByteBuf buf) {
			Part part = Part.values()[buf.readVarInt()];
			boolean hasTemplate = buf.readBoolean();
			Optional<Ingredient> template = hasTemplate ? Optional.of(Ingredient.CODEC.decode(buf).resultOrThrow()) : Optional.empty();
			boolean hasBase = buf.readBoolean();
			Ingredient base = hasBase ? Ingredient.CODEC.decode(buf).resultOrThrow() : Ingredient.EMPTY;
			boolean hasAddition = buf.readBoolean();
			Optional<Ingredient> addition = hasAddition ? Optional.of(Ingredient.CODEC.decode(buf).resultOrThrow()) : Optional.empty();
			return new BookbindingRecipe(part, template, base, addition);
		}

		@Override
		public ResourceLocation getId() {
			return null;
		}
	};

	private final Part part;
	private final Optional<Ingredient> template;
	private final Ingredient base;
	private final Optional<Ingredient> addition;

	private BookbindingRecipe(Part part, Optional<Ingredient> template, Ingredient base, Optional<Ingredient> addition) {
		this.part = part;
		this.template = part == Part.TRIM ? Optional.empty() : template;
		this.base = base;
		this.addition = addition;
	}

	public static BookbindingRecipe of(Part part, Optional<Ingredient> template, Ingredient base, Optional<Ingredient> addition) {
		return new BookbindingRecipe(part, template, base, addition);
	}

	public Part part() {
		return this.part;
	}

	@Override
	public boolean isTemplateIngredient(ItemStack stack) {
		return false;
	}

	@Override
	public boolean matches(SmithingRecipeInput input, net.minecraft.world.level.Level level) {
		return ScribeConfig.get().bookbindingOn() && this.fits(input);
	}

	@Override
	public boolean isBaseIngredient(ItemStack stack) {
		return this.base.test(stack);
	}

	@Override
	public boolean fits(SmithingRecipeInput input) {
		return this.next(input) != null;
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput input) {
		Binding next = this.next(input);
		if (next == null) {
			return ItemStack.EMPTY;
		}
		ItemStack book = input.base().copyWithCount(1);
		next.applyTo(book);
		return book;
	}

	private @Nullable Binding next(SmithingRecipeInput input) {
		ItemStack book = input.base();
		if (!this.base.test(book) || !Ingredient.testOptionalIngredient(this.addition, input.addition()) || !Bookbinding.isBindable(book)) {
			return null;
		}
		if (this.part != Part.CLASP && this.addition.isEmpty()) {
			return null;
		}
		ItemStack template = input.template();
		boolean leather = !template.isEmpty() && this.template.isPresent() && this.template.get().test(template);
		if (this.part == Part.TRIM ? !template.isEmpty() : !leather) {
			return null;
		}
		Binding current = Binding.of(book);
		Binding next = switch (this.part) {
			case STRAP -> {
				scribe.compat.DyeColor dye = ScribeComponents.get(input.addition(), scribe.compat.DataComponents.DYED_COLOR);
				yield dye == null ? null : current.withStrap(dye);
			}
			case TRIM -> {
				ResourceKey<TrimMaterial> material = Bookbinding.canTrim(book) ? materialOf(input.addition()) : null;
				yield material == null ? null : current.withTrim(material);
			}
			case CLASP -> clasp(book, current, input.addition());
		};
		return next == null || next.equals(current) ? null : next;
	}

	private static @Nullable Binding clasp(ItemStack book, Binding current, ItemStack metal) {
		if (metal.isEmpty()) {
			if (!current.hasStrap()) {
				return current.withStrap(null);
			}
			return Clasp.isLeather(Clasp.shown(current)) ? null : current.withClasp(null);
		}
		ResourceKey<TrimMaterial> material = Bookbinding.canTrim(book) ? materialOf(metal) : null;
		if (material == null) {
			return null;
		}
		if (!current.hasStrap()) {
			return ScribeConfig.get().bookbindingOn() ? current.withStrap(null).withClasp(Clasp.stored(material)) : null;
		}
		return current.withClasp(Clasp.stored(material));
	}

	static @Nullable ResourceKey<TrimMaterial> materialOf(ItemStack item) {
		Holder<TrimMaterial> material = ScribeComponents.get(item, DataComponents.PROVIDES_TRIM_MATERIAL);
		ResourceKey<TrimMaterial> key = material == null ? null : material.unwrapKey().orElse(null);
		return key != null && Bookbinding.isSupported(key) ? key : null;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return this.template;
	}

	@Override
	public Ingredient baseIngredient() {
		return this.base;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return this.addition;
	}

	@Override
	public boolean isAdditionIngredient(ItemStack item) {
		return this.addition.filter(ing -> ing.test(item)).isPresent();
	}

	@Override
	public RecipeSerializer<BookbindingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public net.minecraft.world.item.crafting.display.List<net.minecraft.world.item.crafting.display.RecipeDisplay> display() {
		return net.minecraft.world.item.crafting.display.List.of(
			net.minecraft.world.item.crafting.display.RecipeDisplay.NO_OP,
			net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay.create(Items.SMITHING_TABLE),
			net.minecraft.world.item.crafting.display.RecipeDisplay.NO_OP
		);
	}
}