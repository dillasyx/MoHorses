package one.syx.mohorses.client;

import java.util.List;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CustomData;
import one.syx.mohorses.ModConstants;
import one.syx.mohorses.registry.ItemRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import one.syx.mohorses.client.model.MaggotModel;
import one.syx.mohorses.client.model.MoHorseModel;
import one.syx.mohorses.client.particle.FeatherParticle;
import one.syx.mohorses.client.particle.TinyBatParticle;
import one.syx.mohorses.client.particle.UndeadFleshParticle;
import one.syx.mohorses.client.particle.UnicornStarParticle;
import one.syx.mohorses.client.renderer.DecayingZombieHorseRenderer;
import one.syx.mohorses.registry.ParticleRegistry;
import one.syx.mohorses.client.renderer.MaggotRenderer;
import one.syx.mohorses.client.renderer.MoHorseRenderer;
import one.syx.mohorses.entity.HorseKind;
import one.syx.mohorses.entity.MoHorse;
import one.syx.mohorses.registry.EntityRegistry;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/// Platform-agnostic client registration
public final class ClientRegistration {
    /// Register the entity renderers
    @SuppressWarnings("rawtypes")
    public static void registerRenderers(BiConsumer<EntityType<? extends Entity>, EntityRendererProvider> entityRenderers) {
        entityRenderers.accept(EntityRegistry.MAGGOT.get(), MaggotRenderer::new);
        // Replaces the vanilla zombie horse renderer, to show the rotting stages
        entityRenderers.accept(EntityType.ZOMBIE_HORSE, DecayingZombieHorseRenderer::new);

        EntityRendererProvider<MoHorse> wildNightmare = context -> new MoHorseRenderer(context, HorseKind.NIGHTMARE);

        entityRenderers.accept(EntityRegistry.WILD_NIGHTMARE.get(), wildNightmare);

        EntityRendererProvider<MoHorse> wildUnicorn = context -> new MoHorseRenderer(context, HorseKind.UNICORN);

        entityRenderers.accept(EntityRegistry.WILD_UNICORN.get(), wildUnicorn);

        for (HorseKind kind : HorseKind.values()) {
            EntityRendererProvider<MoHorse> renderer = context -> new MoHorseRenderer(context, kind);

            entityRenderers.accept(EntityRegistry.horse(kind).get(), renderer);
        }
    }

    /// Register the particle providers: takes each particle type and a factory that makes its provider from its sprites
    public static void registerParticles(BiConsumer<ParticleType<SimpleParticleType>, Function<SpriteSet, ParticleProvider<SimpleParticleType>>> registrar) {
        registrar.accept(ParticleRegistry.UNDEAD_FLESH.get(), UndeadFleshParticle.Provider::new);
        registrar.accept(ParticleRegistry.UNICORN_STAR.get(), UnicornStarParticle.Provider::new);
        registrar.accept(ParticleRegistry.FEATHER.get(), FeatherParticle.Provider::new);
        registrar.accept(ParticleRegistry.DARK_FEATHER.get(), FeatherParticle.Provider::new);
        registrar.accept(ParticleRegistry.TINY_BAT.get(), TinyBatParticle.Provider::new);
    }

    /// The Fairy Horse spawn egg: its second layer (wings and mane) in the colour the egg spawns, pink for the plain egg
    public static void registerItemColors(BiConsumer<ItemColor, Item> registrar) {
        registrar.accept((stack, layer) -> {
            if (layer != 1)
                return -1;

            CompoundTag data = stack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY).copyTag();
            DyeColor color = data.contains("FairyColor") ? DyeColor.byName(data.getString("FairyColor"), null) : null;

            return FastColor.ARGB32.opaque(color != null ? color.getTextureDiffuseColor() : 0xF2B8EC);
        }, ItemRegistry.horseSpawnEgg(HorseKind.FAIRY_HORSE).get());
    }

    /// Full amulets show their "_full" texture (see the item models)
    public static void registerItemProperties() {
        for (Supplier<? extends Item> amulet : List.of(ItemRegistry.PET_AMULET, ItemRegistry.PEGASUS_AMULET, ItemRegistry.FAIRY_AMULET, ItemRegistry.BONE_AMULET, ItemRegistry.GHOST_AMULET)) {
            ItemProperties.register(amulet.get(), ModConstants.id("full"), (stack, level, entity, seed) -> stack.has(DataComponents.ENTITY_DATA) ? 1.0F : 0.0F);
        }
    }

    /// Register the model layers of the horse shapes and the maggot
    public static void registerLayerDefinitions(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        MoHorseModel.registerLayers(registrar);
        registrar.accept(MaggotModel.LAYER, MaggotModel::createLayer);
    }
}
