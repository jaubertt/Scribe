package scribe.compat;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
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
import net.minecraftforge.eventbus.api.Event;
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

	public static void onEntityJoinLevel(BiConsumer<Entity, Level> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(EntityJoinLevelEvent e) {
				cb.accept(e.getEntity(), e.getLevel());
			}
		});
	}

	public static void onEntityLeaveLevel(BiConsumer<Entity, Level> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(EntityLeaveLevelEvent e) {
				cb.accept(e.getEntity(), e.getLevel());
			}
		});
	}

	public static void onPlayerJoin(Consumer<ServerPlayer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.PlayerLoggedInEvent e) {
				if (e.getEntity() instanceof ServerPlayer player) {
					cb.accept(player);
				}
			}
		});
	}

	public static void onPlayerClone(BiConsumer<ServerPlayer, ServerPlayer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.Clone e) {
				if (e.getEntity() instanceof ServerPlayer newPlayer && e.getOriginal() instanceof ServerPlayer oldPlayer) {
					cb.accept(newPlayer, oldPlayer);
				}
			}
		});
	}

	public static void onPlayerRespawn(Consumer<ServerPlayer> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerEvent.PlayerRespawnEvent e) {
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

	public static void onUseItem(Function2<Player, InteractionHand, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.RightClickItem e) {
				InteractionResult result = cb.apply(e.getEntity(), e.getHand());
				if (result != null && result != InteractionResult.PASS) {
					e.setCanceled(true);
					e.setCancellationResult(result);
				}
			}
		});
	}

	public static void onLevelTick(Consumer<ServerLevel> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(TickEvent.LevelTickEvent e) {
				if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel level) {
					cb.accept(level);
				}
			}
		});
	}

	public static void onLootTableLoad(BiConsumer<net.minecraft.resources.ResourceLocation, LootTable> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(LootTableLoadEvent e) {
				cb.accept(e.getName(), e.getTable());
			}
		});
	}

	public static void onRegisterCommands(TriConsumer<CommandDispatcher<CommandSourceStack>, CommandBuildContext, Commands.CommandSelection> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(RegisterCommandsEvent e) {
				cb.accept(e.getDispatcher(), e.getBuildContext(), e.getCommandSelection());
			}
		});
	}

	public static void onBuildCreativeModeTab(ResourceKey<CreativeModeTab> tab, BiConsumer<ItemStack, CreativeModeTab.TabVisibility> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(BuildCreativeModeTabContentsEvent e) {
				if (e.getTabKey() == tab) {
					// 1.20.1 port: simplified
				}
			}
		});
	}

	public static void onAddReloadListener(Supplier<PreparableReloadListener> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(AddReloadListenerEvent e) {
				e.addListener(cb.get());
			}
		});
	}

	public static void onUseBlock(Function4<Player, Level, InteractionHand, BlockHitResult, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.RightClickBlock e) {
				if (e.getEntity() != null) {
					InteractionResult result = cb.apply(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
					if (result != null && result != InteractionResult.PASS) {
						e.setCanceled(true);
						e.setCancellationResult(result);
					}
				}
			}
		});
	}

	public static void onUseEntity(Function4<Player, InteractionHand, Entity, @Nullable Vec3, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(PlayerInteractEvent.EntityInteractSpecific e) {
				Player player = e.getEntity();
				if (player != null) {
					InteractionResult result = cb.apply(player, e.getHand(), e.getTarget(), e.getLocalPos());
					if (result != null && result != InteractionResult.PASS) {
						e.setCanceled(true);
						e.setCancellationResult(result);
					}
				}
			}
		});
	}

	public static void onAttackEntity(Function4<Player, InteractionHand, Entity, @Nullable Vec3, InteractionResult> cb) {
		MinecraftForge.EVENT_BUS.register(new Object() {
			@SubscribeEvent
			public void on(AttackEntityEvent e) {
				Player player = e.getEntity();
				if (player != null) {
					InteractionResult result = cb.apply(player, InteractionHand.MAIN_HAND, e.getTarget(), null);
					if (result == InteractionResult.FAIL) {
						e.setCanceled(true);
					}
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
