package name.projectiletail

import net.minecraft.entity.Entity
import net.minecraft.util.math.Vec3d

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
                    RenderPosItem(item.pos.add(speed.multiply(deltaTick.toDouble())), speed, 0.0)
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