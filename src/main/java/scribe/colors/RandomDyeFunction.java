package scribe.colors;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import scribe.compat.DyedItemColor;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public final class RandomDyeFunction extends LootItemConditionalFunction {
	public static final LootItemFunctionType TYPE = new LootItemFunctionType(new Serializer());
	private static final List<DyeColor> EVERY_DYE = List.of(DyeColor.values());
	private final int min;
	private final int max;

	private RandomDyeFunction(LootItemCondition[] conditions, int min, int max) {
		super(conditions);
		this.min = min;
		this.max = max;
	}

	@Override
	public LootItemFunctionType getType() {
		return TYPE;
	}

	@Override
	protected ItemStack run(ItemStack stack, LootContext context) {
		RandomSource random = context.getRandom();
		int count = min >= max ? min : min + random.nextInt(max - min + 1);
		if (count <= 0) {
			return stack;
		}
		List<DyeColor> mixed = new ArrayList<>(count);
		while (mixed.size() < count) {
			mixed.add(EVERY_DYE.get(random.nextInt(EVERY_DYE.size())));
		}
		scribe.compat.DyedItemColor dye = DyedItemColor.applyDyes(stack, mixed);
		if (dye != null) {
			scribe.compat.ScribeComponents.set(stack, scribe.compat.DataComponents.DYED_COLOR, dye);
		}
		return stack;
	}

	public static class Serializer extends LootItemConditionalFunction.Serializer<RandomDyeFunction> {
		@Override
		public void serialize(JsonObject json, RandomDyeFunction value, JsonSerializationContext ctx) {
			super.serialize(json, value, ctx);
			json.addProperty("min", value.min);
			json.addProperty("max", value.max);
		}

		@Override
		public RandomDyeFunction deserialize(JsonObject json, JsonDeserializationContext ctx, LootItemCondition[] conditions) {
			int min = GsonHelper.getAsInt(json, "min", 1);
			int max = GsonHelper.getAsInt(json, "max", min);
			return new RandomDyeFunction(conditions, min, max);
		}
	}
}
