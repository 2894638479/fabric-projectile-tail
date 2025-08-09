package name.projectiletail

import net.minecraft.client.MinecraftClient
import net.minecraft.client.render.OverlayTexture
import net.minecraft.client.render.RenderLayer
import net.minecraft.client.render.TexturedRenderLayers
import net.minecraft.client.render.VertexConsumerProvider
import net.minecraft.client.texture.SpriteAtlasTexture
import net.minecraft.client.util.math.MatrixStack
import net.minecraft.entity.Entity
import net.minecraft.util.Identifier
import net.minecraft.util.math.MathHelper
import net.minecraft.util.math.Vec3d
import java.awt.Color

class EntityRenderPara<T: Entity>(
    val entity:T,
    val entityYaw: Float,
    val partialTicks: Float,
    val matrixStack: MatrixStack,
    val vertexConsumerProvider: VertexConsumerProvider,
    val packedLightIn: Int
) {
    fun Entity.queue(size:Int) = (this as? HasPositionQueue)?.let {
        it.historyPosQueue?.also {
            require(it.size == size)
        } ?: HistoryPosQueue(size).apply {
            it.historyPosQueue = this
        }
    }
    fun render(delayTicks:Int = 10,width:Double = 0.1,offsetY:Double = 0.0,color:T.()-> Color = {Color.WHITE}){
        require(delayTicks > 1)
        val queue = entity.queue(delayTicks + 1) ?: return
        queue.checkOrAdd(entity.world.time, entity.pos.add(0.0,offsetY,0.0))
        val list = queue.lastPointList(entity.world.time,delayTicks,partialTicks,width)
        val consumer = vertexConsumerProvider.getBuffer(TexturedRenderLayers
            .getEntityTranslucentCull())
        val id = Identifier("block/white_concrete")
        val atlas = MinecraftClient.getInstance().getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).apply(id)
        val atlasU = atlas.run {minU+maxU} / 2
        val atlasV = atlas.run {minV+maxV} / 2
        matrixStack.push()
        matrixStack.translate(
            -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderX, entity.x),
            -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderY, entity.y),
            -MathHelper.lerp(partialTicks.toDouble(), entity.lastRenderZ, entity.z)
        )
        val matrix = matrixStack.peek().positionMatrix
        val normalMatrix = matrixStack.peek().normalMatrix
        val entityColor = entity.color()
        fun vertex(pos:Vec3d, normal:Vec3d){
            consumer.vertex(matrix,pos.x.toFloat(),pos.y.toFloat(),pos.z.toFloat())
                .color(entityColor.red,entityColor.green,entityColor.blue, 100)
                .texture(atlasU,atlasV)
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
            vertex(this.pos.add(normList[normIndex].multiply(this.width)),normList[normIndex])
        var prevV:Vec3d? = null
        list.map {
            fun Vec3d.normalizeOrNull() = normalize().takeUnless{ x==0.0&&y==0.0&&z==0.0 }
            val dir = it.direction.multiply(1000.0).normalizeOrNull() ?: return@map null
            val toCross = prevV?.multiply(-1.0) ?: Vec3d(0.0, 1.0, 0.0)
            val u = dir.crossProduct(toCross).normalizeOrNull()
                ?: dir.crossProduct(Vec3d(1.0,1.0,0.0)).normalizeOrNull()
                ?: dir.crossProduct(Vec3d(0.0,1.0,1.0)).normalize()
            val v = dir.crossProduct(u).normalize()
            prevV = v
            RenderPos(it.width,listOf(u,v,u.multiply(-1.0),v.multiply(-1.0)),it.pos)
        }.filterNotNull().zipWithNext { i,j ->
            require(i.normList.size == j.normList.size)
            (i.normList.indices + 0).zipWithNext { m,n ->
                i.vertex(n)
                i.vertex(m)
                j.vertex(m)
                j.vertex(n)
            }
        }
        matrixStack.pop()
    }
}