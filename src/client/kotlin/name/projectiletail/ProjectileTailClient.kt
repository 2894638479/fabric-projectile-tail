package name.projectiletail

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.impl.client.rendering.EntityRendererRegistryImpl
import net.minecraft.client.render.entity.ArrowEntityRenderer
import net.minecraft.client.render.entity.EntityRenderer
import net.minecraft.client.render.entity.EntityRendererFactory
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityType
import net.minecraft.entity.projectile.ArrowEntity

object ProjectileTailClient : ClientModInitializer {
    fun <T: Entity> registerTail(type: EntityType<T>, renderer:(EntityRendererFactory.Context)->EntityRenderer<T>){
        EntityRendererRegistryImpl.register(type, renderer)
    }

    override fun onInitializeClient() {
        registerTail(EntityType.ARROW) {
            val tailRenderer = TailRenderer<ArrowEntity>{ render(20) }
            object : ArrowEntityRenderer(it) , TailRenderer<ArrowEntity> by tailRenderer {}
        }
    }
}