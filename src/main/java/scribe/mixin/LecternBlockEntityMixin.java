package scribe.mixin;

import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import scribe.LibrarianLecterns.Hold;
import scribe.access.LecternAccess;

@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityMixin implements LecternAccess {
	@Unique
	private boolean scribe$closed;
	@Unique
	private int scribe$coverDye = -1;
	@Unique
	private Hold scribe$librarian;

	@Override
	public void scribe$bookEdited() {
		// TODO(1.20.1-port): mark/resend as needed.
	}

	@Override
	public int scribe$coverDye() {
		return this.scribe$coverDye;
	}

	@Override
	public boolean scribe$isClosed() {
		return this.scribe$closed;
	}

	@Override
	public void scribe$setClosed(boolean closed) {
		this.scribe$closed = closed;
	}

	@Override
	public Hold scribe$librarian() {
		return this.scribe$librarian;
	}

	@Override
	public void scribe$setLibrarian(Hold hold) {
		this.scribe$librarian = hold;
	}
}
