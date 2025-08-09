package name.projectiletail

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.impl.client.rendering.EntityRendererRegistryImpl
import net.minecraft.client.render.entity.ArrowEntityRenderer
import net.minecraft.client.render.entity.DragonFireballEntityRenderer
import net.minecraft.client.render.entity.EntityRenderer
import net.minecraft.client.render.entity.EntityRendererFactory
import net.minecraft.client.render.entity.FlyingItemEntityRenderer
import net.minecraft.client.render.entity.ItemEntityRenderer
import net.minecraft.client.render.entity.SpectralArrowEntityRenderer
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityType
import net.minecraft.entity.FlyingItemEntity
import net.minecraft.entity.ItemEntity
import net.minecraft.entity.projectile.ArrowEntity
import net.minecraft.entity.projectile.DragonFireballEntity
import net.minecraft.entity.projectile.SpectralArrowEntity

object ProjectileTailClient : ClientModInitializer {
    fun <T: Entity,V> registerTail(type: EntityType<T>, tailRenderer: TailRenderer<T>, renderer: TailRenderer<T>.(EntityRendererFactory.Context)->V)
    where V:TailRenderer<T>,V:EntityRenderer<T>{
        EntityRendererRegistryImpl.register(type) { tailRenderer.renderer(it) }
    }
    fun <T> registerItemTail(type: EntityType<T>, tailRenderer: TailRenderer<T>)
    where T:Entity,T: FlyingItemEntity{
        registerTail(type,tailRenderer){
            object : FlyingItemEntityRenderer<T>(it), TailRenderer<T> by this {}
        }
    }

    override fun onInitializeClient() {
        registerTail(EntityType.ARROW,{ render(10,0.1) }) {
            object : ArrowEntityRenderer(it) , TailRenderer<ArrowEntity> by this {}
        }
        registerTail(EntityType.SPECTRAL_ARROW,{ render(10,0.1) }) {
            object : SpectralArrowEntityRenderer(it) , TailRenderer<SpectralArrowEntity> by this {}
        }
        registerTail(EntityType.ITEM,{ render(10,0.1,0.4) }) {
            object : ItemEntityRenderer(it), TailRenderer<ItemEntity> by this {}
        }
        registerItemTail(EntityType.SNOWBALL) { render(10,0.1,0.2) }
        registerItemTail(EntityType.EGG) { render(10,0.1,0.2) }
        registerItemTail(EntityType.FIREBALL) { render(10,0.1,0.2) }
        registerItemTail(EntityType.SMALL_FIREBALL) { render(10,0.1,0.2) }
        registerTail(EntityType.DRAGON_FIREBALL,{ render(10,0.1,0.2) }) {
            object : DragonFireballEntityRenderer(it), TailRenderer<DragonFireballEntity> by this {}
        }
        registerItemTail(EntityType.POTION) { render(10,0.1) }
    }
}