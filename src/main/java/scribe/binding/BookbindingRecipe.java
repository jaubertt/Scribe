package scribe.binding;

import scribe.compat.ScribeComponents;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import scribe.config.ScribeConfig;

public final class BookbindingRecipe implements SmithingRecipe {
	public enum Part {
		STRAP("strap"),
		TRIM("trim"),
		CLASP("clasp");

		private final String name;

		Part(String name) {
			this.name = name;
		}

		public String getSerializedName() {
			return this.name;
		}

		public static Part byName(String name) {
			for (Part part : values()) {
				if (part.name.equals(name)) {
					return part;
				}
			}
			return STRAP;
		}
	}

	public static final RecipeSerializer<BookbindingRecipe> SERIALIZER = new Serializer();

	private final ResourceLocation id;
	private final Part part;
	private final Optional<Ingredient> template;
	private final Ingredient base;
	private final Optional<Ingredient> addition;

	private BookbindingRecipe(ResourceLocation id, Part part, Optional<Ingredient> template, Ingredient base, Optional<Ingredient> addition) {
		this.id = id;
		this.part = part;
		this.template = part == Part.TRIM ? Optional.empty() : template;
		this.base = base;
		this.addition = addition;
	}

	public static BookbindingRecipe of(Part part, Optional<Ingredient> template, Ingredient base, Optional<Ingredient> addition) {
		return new BookbindingRecipe(new ResourceLocation("scribe", "bookbinding_" + part.getSerializedName()), part, template, base, addition);
	}

	public Part part() {
		return this.part;
	}

	@Override
	public boolean matches(Container input, Level level) {
		return ScribeConfig.get().bookbindingOn() && this.next(input) != null;
	}

	@Override
	public ItemStack assemble(Container input, RegistryAccess registryAccess) {
		Binding next = this.next(input);
		if (next == null) {
			return ItemStack.EMPTY;
		}
		ItemStack book = input.getItem(1).copyWithCount(1);
		next.applyTo(book);
		return book;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess registryAccess) {
		return new ItemStack(Items.WRITABLE_BOOK);
	}

	@Override
	public ResourceLocation getId() {
		return this.id;
	}

	private @Nullable Binding next(Container input) {
		ItemStack templateItem = input.getItem(0);
		ItemStack book = input.getItem(1);
		ItemStack additionItem = input.getItem(2);
		if (!this.base.test(book) || !this.matchesAddition(additionItem) || !Bookbinding.isBindable(book)) {
			return null;
		}
		if (this.part != Part.CLASP && this.addition.isEmpty()) {
			return null;
		}
		boolean leather = !templateItem.isEmpty() && this.template.isPresent() && this.template.get().test(templateItem);
		if (this.part == Part.TRIM ? !templateItem.isEmpty() : !leather) {
			return null;
		}
		Binding current = Binding.of(book);
		Binding next = switch (this.part) {
			case STRAP -> {
				net.minecraft.world.item.DyeColor dye = additionItem.getItem() instanceof net.minecraft.world.item.DyeItem di ? di.getDyeColor() : null;
				yield dye == null ? null : current.withStrap(dye);
			}
			case TRIM -> {
				ResourceKey<TrimMaterial> material = Bookbinding.canTrim(book) ? materialOf(additionItem) : null;
				yield material == null ? null : current.withTrim(material);
			}
			case CLASP -> clasp(book, current, additionItem);
		};
		return next == null || next.equals(current) ? null : next;
	}

	private boolean matchesAddition(ItemStack stack) {
		return this.addition.isEmpty() ? stack.isEmpty() : this.addition.get().test(stack);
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
		// 1.20.1 port: trim material data component API differs; disable trim binding detection for now.
		return null;
	}

	@Override
	public boolean isTemplateIngredient(ItemStack stack) {
		return this.template.isPresent() && this.template.get().test(stack);
	}

	@Override
	public boolean isBaseIngredient(ItemStack stack) {
		return this.base.test(stack);
	}

	@Override
	public boolean isAdditionIngredient(ItemStack stack) {
		return this.addition.isPresent() && this.addition.get().test(stack);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	static class Serializer implements RecipeSerializer<BookbindingRecipe> {
		@Override
		public BookbindingRecipe fromJson(ResourceLocation id, JsonObject json) {
			Part part = Part.byName(GsonHelper.getAsString(json, "part", "strap"));
			Ingredient template = json.has("template") ? Ingredient.fromJson(json.get("template")) : Ingredient.EMPTY;
			Ingredient base = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "base"));
			Ingredient addition = json.has("addition") ? Ingredient.fromJson(json.get("addition")) : Ingredient.EMPTY;
			return new BookbindingRecipe(id, part, Optional.ofNullable(template.isEmpty() ? null : template), base, Optional.ofNullable(addition.isEmpty() ? null : addition));
		}

		@Override
		public @Nullable BookbindingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
			Part part = Part.values()[buf.readVarInt()];
			Optional<Ingredient> template = buf.readBoolean() ? Optional.of(Ingredient.fromNetwork(buf)) : Optional.empty();
			Ingredient base = Ingredient.fromNetwork(buf);
			Optional<Ingredient> addition = buf.readBoolean() ? Optional.of(Ingredient.fromNetwork(buf)) : Optional.empty();
			return new BookbindingRecipe(id, part, template, base, addition);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, BookbindingRecipe recipe) {
			buf.writeVarInt(recipe.part.ordinal());
			buf.writeBoolean(recipe.template.isPresent());
			recipe.template.ifPresent(i -> i.toNetwork(buf));
			recipe.base.toNetwork(buf);
			buf.writeBoolean(recipe.addition.isPresent());
			recipe.addition.ifPresent(i -> i.toNetwork(buf));
		}
	}
}