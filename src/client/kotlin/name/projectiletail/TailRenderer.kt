package name.projectiletail

import net.minecraft.entity.Entity

fun interface TailRenderer<T: Entity> {
    fun EntityRenderPara<T>.render()
}