# Eclipsia: Reino do Eclipse (Fabric)

Port do mod Eclipsia de NeoForge para **Fabric** (Minecraft 26.4).

## Como compilar
Requisitos: **JDK 25**.

    ./gradlew build        # Windows: gradlew.bat build

O mod sai em `build/libs/eclipsia-1.0.0.jar`. Precisa do **Fabric Loader >= 0.20.1** e do **Fabric API** na pasta `mods`.

Para testar: `./gradlew runClient`

## Versões
Minecraft 26.4 · Loader 0.20.1 · Fabric API 0.169.3+26.4 · Loom 1.19 · Gradle 9.8.2

## O que mudou em relação à versão NeoForge
| NeoForge | Fabric |
|---|---|
| `DeferredRegister` | `Registry.register` em `ModBlocks/ModItems/ModEntities` |
| `@Mod` + `neoforge.mods.toml` | `ModInitializer` + `fabric.mod.json` |
| `EntityAttributeCreationEvent` | `FabricDefaultAttributeRegistry` |
| `RegisterSpawnPlacementsEvent` | `SpawnPlacements.register` |
| `LivingDamageEvent.Pre` (Sol Negro / Besouro) | override de `getDamageAfterMagicAbsorb` nas entidades |
| `LivingDamageEvent.Post` | `ServerLivingEntityEvents.AFTER_DAMAGE` + `AFTER_DEATH` |
| `PlayerTickEvent.Post` | `ServerTickEvents.END_SERVER_TICK` |
| `DependentDeferredRegister` / `RegisterLayerDefinitions` | `EntityRenderers.register(BuiltInClientRegistries...)` + `ModelLayerRegistry` |
| `CreativeModeTab.builder().withTabsBefore` | `FabricCreativeModeTab.builder()` (a aba vai para o fim) |

Assets e dados (`assets/`, `data/`) são os mesmos do mod original.
