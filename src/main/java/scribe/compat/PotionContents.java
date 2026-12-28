package scribe.compat;

import com.mojang.serialization.Codec;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Minimal 1.20.1 equivalent of 26.3's PotionContents, used to detect water bottles. */
public record PotionContents(@Nullable Potion potion, List<MobEffectInstance> customEffects) {
	public static final PotionContents EMPTY = new PotionContents(null, List.of());
	public static final Codec<PotionContents> CODEC = Codec.STRING.xmap(
		name -> new PotionContents(null, List.of()), contents -> "");

	public static PotionContents of(ItemStack stack) {
		return new PotionContents(PotionUtils.getPotion(stack), List.of());
	}

	public boolean is(Potion potion) {
		return this.potion == potion;
	}
}
