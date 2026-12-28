package scribe.colors;

import scribe.compat.ScribeComponents;

import java.util.List;
import java.util.Objects;
import scribe.compat.ForgeEvents;
import net.minecraft.core.BlockPos;
import scribe.compat.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import scribe.compat.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class TableDyeing {
	private TableDyeing() {
	}

	public static void init() {
		ForgeEvents.onUseBlock(TableDyeing::use);
		// 1.20.1 port: loot table load hook differs; color-keeping disabled for now
		// ForgeEvents.onLootTableLoad((key, table) -> keepColor(key, table));
	}

	public static void keepColor(ResourceKey<LootTable> key, LootTable.Builder table) {
		// Dye color is stored on the block entity NBT, preserved on drop in 1.20.1 via components
	}

	private static InteractionResult use(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator() || player.isSecondaryUseActive() || !player.mayBuild() || !BookDyeing.tables(level)) {
			return InteractionResult.PASS;
		}
		BlockPos pos = hit.getBlockPos();
		if (!(level.getBlockEntity(pos) instanceof EnchantmentTableBlockEntity table)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		DyeItem dyeItem = stack.getItem() instanceof DyeItem ? (DyeItem) stack.getItem() : null;
		@Nullable DyeColor dye = dyeItem != null ? ScribeComponents.get(stack, DataComponents.DYE) : null;
		boolean water = stack.is(Items.POTION) && ScribeComponents.getOrDefault(stack, DataComponents.POTION_CONTENTS, scribe.compat.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.WATER);
		if (dye == null && !water) {
			return InteractionResult.PASS;
		}
		DyedItemColor current = TableDye.get(table);
		DyedItemColor next = water ? null : DyedItemColor.applyDyes(current, dye != null ? List.of(dye) : List.of());
		if (Objects.equals(current, next)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		TableDye.set(table, next);
		BlockState state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
		if (water) {
			level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
		} else {
			level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
			stack.shrink(1);
		}
		return InteractionResult.SUCCESS;
	}
}