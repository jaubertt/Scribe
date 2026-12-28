package scribe.colors;

import scribe.Scribe;
import scribe.compat.AttachmentRegistry;
import scribe.compat.AttachmentTarget;
import scribe.compat.AttachmentType;
import scribe.compat.ARGB;
import scribe.compat.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class TableDye {
	public static final String LEGACY_KEY = "scribe:color";
	public static final AttachmentType<DyedItemColor> TYPE = AttachmentRegistry.createPersistent(Scribe.id("table_dye"), DyedItemColor.CODEC);

	private TableDye() {
	}

	public static void register() {
	}

	public static @Nullable DyedItemColor get(BlockEntity table) {
		return ((AttachmentTarget) table).getAttached(TYPE);
	}

	public static void set(BlockEntity table, @Nullable DyedItemColor dye) {
		((AttachmentTarget) table).setAttached(TYPE, dye);
	}

	public static int rgb(BlockEntity table) {
		DyedItemColor dye = get(table);
		return dye == null ? BookColors.DEFAULT : ARGB.opaque(dye.rgb());
	}
}
