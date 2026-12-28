package scribe.ink;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import scribe.colors.DyeCarry;

public class InkRecipe {
	private InkRecipe() {}

	public static boolean matches(List<Ingredient> ingredients, Ingredient ink, NonNullList<ItemStack> inputs) {
		if (inputs.size() != ingredients.size() + 1) {
			return false;
		}
		boolean inked = false;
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
		return DyeCarry.crafted(result, new net.minecraft.world.SimpleContainer(ingredients.toArray(new ItemStack[0])));
	}
}