package scribe.compat;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.commands.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jspecify.annotations.Nullable;

/** Forge event registrations that mirror the Fabric event API Scribe used. */
public final class ForgeEvents {
	private ForgeEvents() {
	}

	public static void onServerStopped(Consumer<MinecraftServer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(ServerStoppedEvent e) {
				cb.accept(e.getServer());
			}
		});
	}

	public static void onServerTick(Consumer<MinecraftServer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(TickEvent.ServerTickEvent e) {
				if (e.phase == TickEvent.Phase.END) {
					cb.accept(e.getServer());
				}
			}
		});
	}

	public static void onLevelTick(Consumer<ServerLevel> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(TickEvent.LevelTickEvent e) {
				if (e.phase == TickEvent.Phase.END) {
					cb.accept((ServerLevel) e.level);
				}
			}
		});
	}

	public static void onEntityJoinLevel(BiConsumer<Entity, ServerLevel> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(EntityJoinLevelEvent e) {
				if (e.getLevel() instanceof ServerLevel level) {
					cb.accept(e.getEntity(), level);
				}
			}
		});
	}

	public static void onEntityLeaveLevel(BiConsumer<Entity, ServerLevel> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(EntityLeaveLevelEvent e) {
				if (e.getLevel() instanceof ServerLevel level) {
					cb.accept(e.getEntity(), level);
				}
			}
		});
	}

	public static void onPlayerStartTracking(BiConsumer<ServerPlayer, Entity> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.StartTracking e) {
				if (e.getEntity() instanceof ServerPlayer player) {
					cb.accept(player, e.getTarget());
				}
			}
		});
	}

	public static void onPlayerStopTracking(BiConsumer<ServerPlayer, Entity> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.StopTracking e) {
				if (e.getEntity() instanceof ServerPlayer player) {
					cb.accept(player, e.getTarget());
				}
			}
		});
	}

	public static void onPlayerLoggedIn(Consumer<ServerPlayer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.PlayerLoggedInEvent e) {
				if (e.getEntity() instanceof ServerPlayer player) {
					cb.accept(player);
				}
			}
		});
	}

	public static void onPlayerLoggedOut(Consumer<ServerPlayer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.PlayerLoggedOutEvent e) {
				if (e.getEntity() instanceof ServerPlayer player) {
					cb.accept(player);
				}
			}
		});
	}

	public static void onLootTableLoad(BiConsumer<net.minecraft.resources.ResourceLocation, net.minecraft.world.level.storage.loot.LootTable.Builder> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(LootTableLoadEvent e) {
				cb.accept(e.getName(), e.getTable());
			}
		});
	}

	public static void onRegisterCommands(TriConsumer<CommandDispatcher<CommandSourceStack>, Commands.CommandSelection, net.minecraft.commands.CommandBuildContext> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(RegisterCommandsEvent e) {
				cb.accept(e.getDispatcher(), e.getCommandSelection(), e.getBuildContext());
			}
		});
	}

	public static void onBuildCreativeModeTab(CreativeModeTab tab, BiConsumer<ItemStack, CreativeModeTab.TabVisibility> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(BuildCreativeModeTabContentsEvent e) {
				if (e.getTabKey() == tab) {
					cb.accept(null, CreativeModeTab.TabVisibility.always);
				}
			}
		});
	}

	public static void onAddReloadListener(Function<ReloadableServerResources, PreparableReloadListener> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(AddReloadListenerEvent e) {
				e.addListener(cb.apply(e.getServerResources()));
			}
		});
	}

	public static void onUseBlock(
			Function4<Player, Level, InteractionHand, BlockHitResult, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.RightClickBlock e) {
				e.setCancellationResult(cb.apply(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec()));
			}
		});
	}

	public static void onUseItem(
			Function2<Player, InteractionHand, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.RightClickItem e) {
				e.setCancellationResult(cb.apply(e.getEntity(), e.getHand()));
			}
		});
	}

	public static void onUseEntity(
			Function4<Player, InteractionHand, Entity, @Nullable Vec3, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.EntityInteractSpecific e) {
				if (e.getEntity() instanceof Player player) {
					e.setCancellationResult(cb.apply(player, e.getHand(), e.getTarget(), e.getLocalPos()));
				}
			}
		});
	}

	public static void onAttackEntity(
			Function4<Player, InteractionHand, Entity, @Nullable Vec3, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(AttackEntityEvent e) {
				if (e.getEntity() instanceof Player player) {
					e.setCanceled(cb.apply(player, InteractionHand.MAIN_HAND, e.getTarget(), null) == InteractionResult.FAIL);
				}
			}
		});
	}

	@FunctionalInterface
	public interface Function2<A, B, R> {
		R apply(A a, B b);
	}

	@FunctionalInterface
	public interface Function4<A, B, C, D, R> {
		R apply(A a, B b, C c, D d);
	}

	@FunctionalInterface
	public interface TriConsumer<A, B, C> {
		void accept(A a, B b, C c);
	}
}
