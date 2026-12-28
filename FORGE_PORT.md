# Scribe for Forge 1.20.1 (work in progress)

This branch is a port of Scribe (Fabric / Minecraft 26.3) to **Forge 1.20.1 / Java 17**.
It keeps the original mod id (`scribe`), authorship and MIT license for the code.
The upstream project is https://github.com/jaubertt/Scribe .

## Build setup

- ForgeGradle `[6.0,6.2)`, Forge `47.4.0` (runtime range `[47,)`), Minecraft `1.20.1`, Java 17.
- Mixin `0.8.5` + MixinExtras `0.4.1` (JarJar'd), official mappings.
- `src/client/java` and `src/client/resources` are added to `sourceSets.main` so the
  common and client sources compile into a single Forge jar (client code must be
  gated with `DistExecutor` / `@EventBusSubscriber(Dist.CLIENT)` on dedicated servers).
- `fabric.mod.json` was removed so Connector does not attempt to load this jar as a Fabric mod.

```bat
set JAVA_HOME=C:\Program Files\Java\jdk-17
gradlew build
```

## Status

Mechanical preparation done:

- Forge build skeleton (`build.gradle`, `settings.gradle`, `gradle.properties`,
  `META-INF/mods.toml`, `pack.mcmeta`).
- Mixin configs updated to `JAVA_17` and wired to `scribe.refmap.json`.
- Java 21+ syntax (record patterns, pattern switch) lowered to Java 17.
- `Identifier` -> `ResourceLocation` across 36 files.

Remaining compile errors (measured on all 249 Java files, ~36k lines): **~3125**,
grouped roughly as:

| Area | Typical errors | What is needed |
|---|---|---|
| Data components (`DataComponents`, `WrittenBookContent`, `Filterable`, `world.item.component`) | ~550 | 1.20.1 has no data components; replace with NBT-based book data / custom capability |
| Client rendering 26.3 (`GuiGraphicsExtractor`, `RenderPipelines`, `SubmitNodeCollector`, `BookModel`, `KeyEvent`, `FabricRenderState`) | ~700 | Rewrite against 1.20.1 `GuiGraphics`, `RenderType`, `KeyMapping`, entity state |
| Fabric API (events, networking, attachments, commands, rendering registries, resources) | ~400 | Replace with Forge events, `SimpleChannel`, capability/saved data, `RegisterCommandsEvent`, etc. |
| Network codecs (`StreamCodec`, `ByteBufCodecs`, `RegistryFriendlyByteBuf`, `CustomPacketPayload`) | ~200 | Forge `SimpleChannel` + `FriendlyByteBuf` serializers |
| Resources / item models (19 `assets/scribe/items/*.json`, atlas overrides, pack format 15) | - | Convert to 1.20.1 `models/item/*.json` + overrides, remove 26.3 atlases |
| Mixins targeting 26.3 vanilla classes (59 configs) | ~300 | Remap/prune mixins whose targets do not exist in 1.20.1 |

## Next steps

- [ ] Forge `@Mod` entrypoint and client/server proxy setup
- [ ] Book data storage replacement (NBT / capability) for 1.20.1
- [ ] Forge networking (`SimpleChannel`) replacing all ~20 Fabric payloads
- [ ] Forge event bridge for commands, interactions, lifecycle, tooltips, colors
- [ ] Mixin targets remapped to 1.20.1 (or replaced with Forge events)
- [ ] Client screens, key handling, renderers ported to 1.20.1
- [ ] Resource pack / item models converted to 1.20.1 format
- [ ] Runtime test in a Forge 1.20.1 client and server
- [ ] Compatibility check with Scholar (Scribe's `breaks` list includes `scholar`,
      which many 1.20.1 modpacks already use)

## License note

Code is MIT (see `LICENSE`, copyright Jaubert). Art (`.png`, models, resourcepacks)
is All Rights Reserved in upstream; do not redistribute modified art without the
author's written permission.
