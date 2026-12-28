package scribe.network;

import scribe.BookLimits;
import scribe.Scribe;
import scribe.binding.CoverEdit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;

public final class Payloads {
	private Payloads() {
	}

	public static void register() {
		ScribeNet.register(SetBookmark.TYPE, SetBookmark.class, SetBookmark::encode, SetBookmark::decode);
		ScribeNet.register(SignDetailsPayload.TYPE, SignDetailsPayload.class, SignDetailsPayload::encode, SignDetailsPayload::decode);
		ScribeNet.register(LecternEdit.TYPE, LecternEdit.class, LecternEdit::encode, LecternEdit::decode);
		ScribeNet.register(CoverEditPayload.TYPE, CoverEditPayload.class, CoverEditPayload::encode, CoverEditPayload::decode);
		ScribeNet.register(SaveDesign.TYPE, SaveDesign.class, SaveDesign::encode, SaveDesign::decode);
		ScribeNet.register(SaveDetails.TYPE, SaveDetails.class, SaveDetails::encode, SaveDetails::decode);
		ScribeNet.register(CoverDesignerSave.TYPE, CoverDesignerSave.class, CoverDesignerSave::encode, CoverDesignerSave::decode);
		ScribeNet.register(Reading.TYPE, Reading.class, Reading::encode, Reading::decode);
		ScribeNet.register(ReadingState.TYPE, ReadingState.class, ReadingState::encode, ReadingState::decode);
		ScribeNet.register(PageTurn.TYPE, PageTurn.class, PageTurn::encode, PageTurn::decode);
		ScribeNet.register(PageTurned.TYPE, PageTurned.class, PageTurned::encode, PageTurned::decode);
		ScribeNet.register(LecternLeaves.TYPE, LecternLeaves.class, LecternLeaves::encode, LecternLeaves::decode);
		ScribeNet.register(LecternLeavesTurned.TYPE, LecternLeavesTurned.class, LecternLeavesTurned::encode, LecternLeavesTurned::decode);
		ScribeNet.register(LecternState.TYPE, LecternState.class, LecternState::encode, LecternState::decode);
		ScribeNet.register(LecternWriter.TYPE, LecternWriter.class, LecternWriter::encode, LecternWriter::decode);
		ScribeNet.register(LecternPen.TYPE, LecternPen.class, LecternPen::encode, LecternPen::decode);
		ScribeNet.register(ServerFeatures.TYPE, ServerFeatures.class, ServerFeatures::encode, ServerFeatures::decode);
		LibrarianReadingPayload.register();
		ScribeNet.finalizeChannels();
	}

	private static ResourceLocation payloadType(String name) {
		return Scribe.id(name);
	}

	public static boolean hasScribe(ServerPlayer player) {
		try {
			return ScribeNet.canSend(player, ServerFeatures.TYPE);
		} catch (RuntimeException noConnection) {
			return false;
		}
	}

	public record SignDetails(String penName, List<String> subtitle, String corner, String decoration, String decorationLook,
		String spine, String titleColor, String author, String metalwork) {
		public static final int PEN_NAME_MAX = 32;
		public static final int SUBTITLE_MAX = 50;
		private static final int SUBTITLE_LINES_MAX = 8;
		public static final int DESIGN_ID_MAX = 32;
		public static final SignDetails NONE = new SignDetails("", List.of(), "", "", "", "", "", "", "");

		public static void encode(SignDetails msg, FriendlyByteBuf buf) {
			Buf.string(buf, 64, msg.penName());
			Buf.list(buf, SUBTITLE_LINES_MAX, msg.subtitle(), (b, v) -> Buf.string(b, 64, v));
			Buf.string(buf, DESIGN_ID_MAX, msg.corner());
			Buf.string(buf, DESIGN_ID_MAX, msg.decoration());
			Buf.string(buf, DESIGN_ID_MAX, msg.decorationLook());
			Buf.string(buf, DESIGN_ID_MAX, msg.spine());
			Buf.string(buf, DESIGN_ID_MAX, msg.titleColor());
			Buf.string(buf, DESIGN_ID_MAX, msg.author());
			Buf.string(buf, DESIGN_ID_MAX, msg.metalwork());
		}

		public static SignDetails decode(FriendlyByteBuf buf) {
			return new SignDetails(Buf.string(buf, 64), Buf.list(buf, SUBTITLE_LINES_MAX, b -> Buf.string(b, 64)), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX), Buf.string(buf, DESIGN_ID_MAX));
		}

		public SignDetails {
			penName = cleanPenName(penName);
			subtitle = cleanSubtitle(subtitle);
			corner = cleanId(corner);
			decoration = cleanId(decoration);
			decorationLook = cleanId(decorationLook);
			spine = cleanId(spine);
			titleColor = cleanId(titleColor);
			author = cleanId(author);
			metalwork = cleanId(metalwork);
		}

		public SignDetails(String penName, List<String> subtitle, String corner, String decoration, String decorationLook, String spine,
			String titleColor, String author) {
			this(penName, subtitle, corner, decoration, decorationLook, spine, titleColor, author, "");
		}

		public SignDetails(String penName, List<String> subtitle, String corner, String decoration, String decorationLook, String spine,
			String titleColor) {
			this(penName, subtitle, corner, decoration, decorationLook, spine, titleColor, "");
		}

		public SignDetails(String penName, List<String> subtitle) {
			this(penName, subtitle, "", "", "", "", "");
		}

		public SignDetails(String penName, List<String> subtitle, String corner, String decoration) {
			this(penName, subtitle, corner, decoration, "", "", "");
		}

		public boolean hasPenName() {
			return !this.penName.isEmpty();
		}

		public boolean hasSubtitle() {
			return !this.subtitle.isEmpty();
		}

		public boolean hasCorner() {
			return !this.corner.isEmpty();
		}

		public boolean hasDesign() {
			return !this.corner.isEmpty() || !this.decoration.isEmpty() || !this.decorationLook.isEmpty()
				|| !this.spine.isEmpty() || !this.titleColor.isEmpty() || !this.author.isEmpty() || !this.metalwork.isEmpty();
		}

		public SignDetails withText(String penName, List<String> subtitle) {
			return new SignDetails(penName, subtitle, this.corner, this.decoration, this.decorationLook, this.spine, this.titleColor, this.author,
				this.metalwork);
		}

		public static String cleanId(String raw) {
			if (raw == null || raw.length() > DESIGN_ID_MAX) {
				return "";
			}
			for (int i = 0; i < raw.length(); i++) {
				char c = raw.charAt(i);
				if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_')) {
					return "";
				}
			}
			return raw;
		}

		public static String cleanPenName(String raw) {
			return limit(clean(raw), PEN_NAME_MAX);
		}

		public static String cleanTitle(String raw) {
			return limit(clean(raw), BookLimits.TITLE_CHARS);
		}

		public static String cleanSubtitleText(String raw) {
			return limit(clean(raw), SUBTITLE_MAX);
		}

		public static List<String> cleanSubtitle(List<String> raw) {
			List<String> out = new ArrayList<>();
			int used = 0;
			for (String line : raw) {
				String clean = clean(line);
				if (clean.isEmpty()) {
					continue;
				}
				int room = SUBTITLE_MAX - used - (out.isEmpty() ? 0 : 1);
				if (room <= 0 || out.size() >= SUBTITLE_LINES_MAX) {
					break;
				}
				clean = limit(clean, room);
				out.add(clean);
				used += clean.length() + (out.size() > 1 ? 1 : 0);
			}
			return List.copyOf(out);
		}

		public static int subtitleLength(List<String> lines) {
			return String.join(" ", lines).length();
		}

		private static String clean(String raw) {
			if (raw == null) {
				return "";
			}
			StringBuilder out = new StringBuilder(raw.length());
			for (int i = 0; i < raw.length(); i++) {
				char c = raw.charAt(i);
				if (c == '§') {
					i++;
				} else if (Character.isWhitespace(c)) {
					if (!out.isEmpty() && out.charAt(out.length() - 1) != ' ') {
						out.append(' ');
					}
				} else if (net.minecraft.SharedConstants.isAllowedChatCharacter(c)) {
					out.append(c);
				}
			}
			return out.toString().trim();
		}

		private static String limit(String text, int max) {
			if (text.length() <= max) {
				return text;
			}
			int end = Character.isHighSurrogate(text.charAt(max - 1)) ? max - 1 : max;
			return text.substring(0, end).trim();
		}
	}

	public record SetBookmark(int slot, int page) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("set_bookmark");
		public static void encode(SetBookmark msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			buf.writeVarInt(msg.page());
		}

		public static SetBookmark decode(FriendlyByteBuf buf) {
			return new SetBookmark(buf.readVarInt(), buf.readVarInt());
		}

	}

	public record SignDetailsPayload(int slot, SignDetails details) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("sign_details");
		public static void encode(SignDetailsPayload msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			SignDetails.encode(msg.details(), buf);
		}

		public static SignDetailsPayload decode(FriendlyByteBuf buf) {
			return new SignDetailsPayload(buf.readVarInt(), SignDetails.decode(buf));
		}

	}

	public record LecternEdit(int containerId, List<String> pages, Optional<String> title, SignDetails details) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_edit");
		public static void encode(LecternEdit msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.containerId());
			Buf.list(buf, BookLimits.MAX_PAGES, msg.pages(), (b, v) -> Buf.string(b, BookLimits.PAGE_CHARS, v));
			Buf.optional(buf, msg.title(), (b, v) -> Buf.string(b, BookLimits.TITLE_CHARS, v));
			SignDetails.encode(msg.details(), buf);
		}

		public static LecternEdit decode(FriendlyByteBuf buf) {
			return new LecternEdit(buf.readVarInt(), Buf.list(buf, BookLimits.MAX_PAGES, b -> Buf.string(b, BookLimits.PAGE_CHARS)), Buf.optional(buf, b -> Buf.string(b, BookLimits.TITLE_CHARS)), SignDetails.decode(buf));
		}

	}

	public record CoverEditPayload(int slot, CoverEdit edit) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("cover_edit");
		public static void encode(CoverEditPayload msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			CoverEdit.encode(msg.edit(), buf);
		}

		public static CoverEditPayload decode(FriendlyByteBuf buf) {
			return new CoverEditPayload(buf.readVarInt(), CoverEdit.decode(buf));
		}

	}

	public record SaveDesign(int slot, int containerId, SignDetails details) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("save_design");
		public static void encode(SaveDesign msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			buf.writeVarInt(msg.containerId());
			SignDetails.encode(msg.details(), buf);
		}

		public static SaveDesign decode(FriendlyByteBuf buf) {
			return new SaveDesign(buf.readVarInt(), buf.readVarInt(), SignDetails.decode(buf));
		}

	}

	public record SaveDetails(int slot, int containerId, String title, String subtitle, String penName) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("save_details");
		public static void encode(SaveDetails msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			buf.writeVarInt(msg.containerId());
			Buf.string(buf, 64, msg.title());
			Buf.string(buf, 64, msg.subtitle());
			Buf.string(buf, 64, msg.penName());
		}

		public static SaveDetails decode(FriendlyByteBuf buf) {
			return new SaveDetails(buf.readVarInt(), buf.readVarInt(), Buf.string(buf, 64), Buf.string(buf, 64), Buf.string(buf, 64));
		}

		public SaveDetails {
			title = SignDetails.cleanTitle(title);
			subtitle = SignDetails.cleanSubtitleText(subtitle);
			penName = SignDetails.cleanPenName(penName);
		}

	}

	public record CoverDesignerSave(int slot, String title, SignDetails details, boolean override) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("cover_designer");
		public static void encode(CoverDesignerSave msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.slot());
			Buf.string(buf, 64, msg.title());
			SignDetails.encode(msg.details(), buf);
			buf.writeBoolean(msg.override());
		}

		public static CoverDesignerSave decode(FriendlyByteBuf buf) {
			return new CoverDesignerSave(buf.readVarInt(), Buf.string(buf, 64), SignDetails.decode(buf), buf.readBoolean());
		}

		public CoverDesignerSave {
			title = SignDetails.cleanTitle(title);
		}

		public CoverDesignerSave(int slot, String title, SignDetails details) {
			this(slot, title, details, false);
		}

	}

	public record Reading(boolean reading, boolean offhand) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("reading");
		public static void encode(Reading msg, FriendlyByteBuf buf) {
			buf.writeBoolean(msg.reading());
			buf.writeBoolean(msg.offhand());
		}

		public static Reading decode(FriendlyByteBuf buf) {
			return new Reading(buf.readBoolean(), buf.readBoolean());
		}

	}

	public record ReadingState(int entityId, boolean reading, boolean offhand) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("reading_state");
		public static void encode(ReadingState msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.entityId());
			buf.writeBoolean(msg.reading());
			buf.writeBoolean(msg.offhand());
		}

		public static ReadingState decode(FriendlyByteBuf buf) {
			return new ReadingState(buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
		}

	}

	public record PageTurn(int leaves) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final int MAX_LEAVES = 3;
		public static final ResourceLocation TYPE = payloadType("page_turn");
		public static void encode(PageTurn msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.leaves());
		}

		public static PageTurn decode(FriendlyByteBuf buf) {
			return new PageTurn(buf.readVarInt());
		}

		public PageTurn {
			leaves = Mth.clamp(leaves, -MAX_LEAVES, MAX_LEAVES);
		}

	}

	public record PageTurned(int entityId, int leaves) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("page_turned");
		public static void encode(PageTurned msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.entityId());
			buf.writeVarInt(msg.leaves());
		}

		public static PageTurned decode(FriendlyByteBuf buf) {
			return new PageTurned(buf.readVarInt(), buf.readVarInt());
		}

		public PageTurned {
			leaves = Mth.clamp(leaves, -PageTurn.MAX_LEAVES, PageTurn.MAX_LEAVES);
		}

	}

	public record LecternLeaves(int containerId, int leaves) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_leaves");
		public static void encode(LecternLeaves msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.containerId());
			buf.writeVarInt(msg.leaves());
		}

		public static LecternLeaves decode(FriendlyByteBuf buf) {
			return new LecternLeaves(buf.readVarInt(), buf.readVarInt());
		}

		public LecternLeaves {
			leaves = Mth.clamp(leaves, -PageTurn.MAX_LEAVES, PageTurn.MAX_LEAVES);
		}

	}

	public record LecternLeavesTurned(BlockPos pos, int leaves) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_leaves_turned");
		public static void encode(LecternLeavesTurned msg, FriendlyByteBuf buf) {
			Buf.blockPos(buf, msg.pos());
			buf.writeVarInt(msg.leaves());
		}

		public static LecternLeavesTurned decode(FriendlyByteBuf buf) {
			return new LecternLeavesTurned(Buf.blockPos(buf), buf.readVarInt());
		}

		public LecternLeavesTurned {
			leaves = Mth.clamp(leaves, -PageTurn.MAX_LEAVES, PageTurn.MAX_LEAVES);
		}

	}

	public record LecternState(int containerId, boolean closed, boolean shared) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_state");
		public static void encode(LecternState msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.containerId());
			buf.writeBoolean(msg.closed());
			buf.writeBoolean(msg.shared());
		}

		public static LecternState decode(FriendlyByteBuf buf) {
			return new LecternState(buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
		}

	}

	public record LecternWriter(int containerId, String writer) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_writer");
		public static void encode(LecternWriter msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.containerId());
			Buf.string(buf, 64, msg.writer());
		}

		public static LecternWriter decode(FriendlyByteBuf buf) {
			return new LecternWriter(buf.readVarInt(), Buf.string(buf, 64));
		}

		public boolean yours() {
			return this.writer.isEmpty();
		}

	}

	public record LecternPen(int containerId, boolean writing) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final ResourceLocation TYPE = payloadType("lectern_pen");
		public static void encode(LecternPen msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.containerId());
			buf.writeBoolean(msg.writing());
		}

		public static LecternPen decode(FriendlyByteBuf buf) {
			return new LecternPen(buf.readVarInt(), buf.readBoolean());
		}

	}

	public record ServerFeatures(int flags) implements ScribePacket {
		@Override
		public ResourceLocation type() {
			return TYPE;
		}
		public static final int PEN_NAMES = 1;
		public static final int SUBTITLES = 1 << 1;
		public static final int LECTERN_EDITING = 1 << 2;
		public static final int READING_POSE = 1 << 3;
		public static final int BOOK_INFO = 1 << 4;
		public static final int LECTERN_PAGES = 1 << 5;
		public static final int ENCHANTED_LECTERNS = 1 << 6;
		public static final int BOOKBINDING = 1 << 7;
		public static final int CLOSED_LECTERNS = 1 << 8;
		public static final int SIGN_FORMATTING = 1 << 9;
		public static final int PLACED_BOOKS = 1 << 10;
		public static final int CONTENTS_LINKS = 1 << 11;
		public static final int BOOK_DYEING = 1 << 12;
		public static final int TABLE_DYEING = 1 << 13;
		public static final int READING_LIBRARIANS = 1 << 14;
		public static final ServerFeatures NONE = new ServerFeatures(0);

		public static final ResourceLocation TYPE = payloadType("server_features");
		public static void encode(ServerFeatures msg, FriendlyByteBuf buf) {
			buf.writeVarInt(msg.flags());
		}

		public static ServerFeatures decode(FriendlyByteBuf buf) {
			return new ServerFeatures(buf.readVarInt());
		}

		public boolean has(int flag) {
			return (this.flags & flag) != 0;
		}

	}
}
