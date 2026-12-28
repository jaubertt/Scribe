package scribe.data;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.OptionalInt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import scribe.Scribe;

public final class SetBookFunction extends LootItemConditionalFunction {
	public static final LootItemFunctionType TYPE = new LootItemFunctionType(new Serializer());
	private final ResourceLocation book;
	private final OptionalInt generation;

	private SetBookFunction(LootItemCondition[] conditions, ResourceLocation book, OptionalInt generation) {
		super(conditions);
		this.book = book;
		this.generation = generation;
	}

	@Override
	public LootItemFunctionType getType() {
		return TYPE;
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		ItemStack bookStack = ScribeBooks.book(this.book);
		if (bookStack == null) {
			Scribe.LOGGER.warn("Loot function scribe:set_book: no data pack has the book {}", this.book);
			return stack;
		}
		ItemStack out = BookData.withGeneration(bookStack, this.generation);
		out.setCount(Math.max(1, stack.getCount()));
		return out;
	}

	public static class Serializer extends LootItemConditionalFunction.Serializer<SetBookFunction> {
		@Override
		public void serialize(JsonObject json, SetBookFunction value, JsonSerializationContext ctx) {
			super.serialize(json, value, ctx);
			json.addProperty("book", value.book.toString());
			value.generation.ifPresent(g -> json.addProperty("generation", g));
		}

		@Override
		public SetBookFunction deserialize(JsonObject json, JsonDeserializationContext ctx, LootItemCondition[] conditions) {
			ResourceLocation book = new ResourceLocation(GsonHelper.getAsString(json, "book"));
			OptionalInt generation = json.has("generation") ? OptionalInt.of(GsonHelper.getAsInt(json, "generation")) : OptionalInt.empty();
			return new SetBookFunction(conditions, book, generation);
		}
	}
}
