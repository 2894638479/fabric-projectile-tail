package name.projectiletail

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.impl.client.rendering.EntityRendererRegistryImpl
import net.minecraft.client.render.OverlayTexture
import net.minecraft.client.render.RenderLayer
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.render.entity.ArrowEntityRenderer
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityType
import net.minecraft.entity.projectile.ArrowEntity
import net.minecraft.util.Identifier
import net.minecraft.util.math.MathHelper
import net.minecraft.util.math.Vec3d

object ProjectileTailClient : ClientModInitializer {
	class RenderPosItem(val pos:Vec3d,val direction:Vec3d,val width: Double)
	class HistoryPosQueue(capacity:Int){
		private class QueueItem(val tick:Long, val pos: Vec3d)
		private val array = Array<QueueItem?>(capacity){null}
        val size get() = array.size
		private var lastIndex = 0
		fun checkOrAdd(tick: Long,entity: Entity){
			val index = (tick % array.size).toInt()
			val item = array[index]
			if(item?.tick != tick){
				array[index] = QueueItem(tick,entity.pos)
				lastIndex = index
			}
		}
		fun lastPointList(tick:Long,ticks:Int, deltaTick:Float, maxWidth: Double): List<RenderPosItem>{
			require(ticks in 2..<array.size)
            val list = mutableListOf<QueueItem>()
			run {
				var last: QueueItem? = null
				iterateHistory {
                    if(last == null && it.tick != tick) return@run
					if(last != null && last.tick != it.tick+1) return@run
					last = it
					list += it
                    if(list.size == ticks+1) return@run
				}
			}
            if(list.size < 2) return listOf()
            fun speed(index:Int) = (list[index-1].pos.add(list[index].pos.multiply(-1.0)))
            return list.mapIndexed { index, item ->
                if(index == 0) {
                    val speed = speed(1)
                    RenderPosItem(
                        list[1].pos.add(speed.multiply(deltaTick.toDouble())),
                        speed.normalize(),
                        maxWidth
                    )
                } else {
                    val width = (1 - (index + deltaTick) / ticks) * maxWidth
                    val speed = speed(index)
                    if(width >= 0) RenderPosItem(item.pos, speed, width)
                    else {
                        RenderPosItem(item.pos.add(speed.multiply(deltaTick.toDouble())),speed,0.0)
                    }
                }
            }
		}
		private inline fun iterateHistory(block:(QueueItem)-> Unit){
			var index = lastIndex
			while(true){
				val item = array[index] ?: break
				block(item)
				index--
				if(index < 0) index += array.size
				if(index == lastIndex) break
			}
		}
	}
	val entityQueueMap = mutableMapOf<Entity, HistoryPosQueue>()
	fun Entity.queue(size:Int) = entityQueueMap[this]?.apply { require(size == this.size) }
		?: HistoryPosQueue(size).also { entityQueueMap[this] = it }

	override fun onInitializeClient() {
		EntityRendererRegistryImpl.register(EntityType.ARROW) {
            object : ArrowEntityRenderer(it) {
                override fun render(
                    entity: ArrowEntity,
                    entityYaw: Float,
                    partialTicks: Float,
                    matrixStack: MatrixStack,
                    vertexConsumerProvider: VertexConsumerProvider,
                    packedLightIn: Int
                ) {
                    val queue = entity.queue(20)
                    queue.checkOrAdd(entity.world.time, entity)
                    val list = queue.lastPointList(entity.world.time,10, partialTicks, 0.3)
                    val consumer = vertexConsumerProvider.getBuffer(RenderLayer
                        .getEntityAlpha(Identifier("textures/block/white_concrete.png")))
                    matrixStack.push()
                    matrixStack.translate(
                        -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderX, entity.x),
                        -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderY, entity.y),
                        -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderZ, entity.z)
                    )
                    val matrix = matrixStack.peek().positionMatrix
                    val normalMatrix = matrixStack.peek().normalMatrix
                    fun vertex(pos:Vec3d, normal:Vec3d){
                        consumer.vertex(matrix,pos.x.toFloat(),pos.y.toFloat(),pos.z.toFloat())
                            .color(255, 255, 255, 128)
                            .texture(0.5f,0.5f)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(packedLightIn)
                            .normal(normalMatrix,normal.x.toFloat(),normal.y.toFloat(),normal.z.toFloat())
                            .next()
                    }
                    class RenderPos(
                        val width: Double,
                        val normList: List<Vec3d>,
                        val pos: Vec3d
                    )
                    fun RenderPos.vertex(normIndex:Int) =
                        vertex(this.pos.add(normList[normIndex].multiply(width)),normList[normIndex])
                    var prevV:Vec3d? = null
                    list.map {
                        fun Vec3d.normalizeOrNull() = normalize().takeUnless{ x==0.0&&y==0.0&&z==0.0 }
                        val dir = it.direction.multiply(1000.0).normalizeOrNull() ?: return@map null
                        val toCross = prevV?.multiply(-1.0) ?: Vec3d(0.0, 1.0, 0.0)
                        val u = dir.crossProduct(toCross).normalizeOrNull()
                            ?: dir.crossProduct(Vec3d(1.0,1.0,0.0)).normalizeOrNull()
                            ?: dir.crossProduct(Vec3d(0.0,1.0,1.0)).normalize()
                        val v = dir.crossProduct(u).normalizeOrNull() ?: error("normalize failed")
                        prevV = v
                        RenderPos(it.width,listOf(u,v,u.multiply(-1.0),v.multiply(-1.0)),it.pos)
                    }.filterNotNull().zipWithNext { i,j ->
                        require(i.normList.size == j.normList.size)
                        (i.normList.indices + 0).zipWithNext { m,n ->
                            i.vertex(m)
                            i.vertex(n)
                            j.vertex(n)
                            j.vertex(m)
                        }
                    }
                    matrixStack.pop()
                    super.render(entity, entityYaw, partialTicks, matrixStack, vertexConsumerProvider, packedLightIn)
                }
            }
        }
    }
}