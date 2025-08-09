package name.projectiletail.mixin.client;

import name.projectiletail.HasPositionQueue;
import name.projectiletail.HistoryPosQueue;
import net.minecraft.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public class EntityMixin implements HasPositionQueue {
    @Unique
    HistoryPosQueue projectileTail$historyPosQueue;

    @Override
    public @Nullable HistoryPosQueue getHistoryPosQueue() {
        return projectileTail$historyPosQueue;
    }

    @Override
    public void setHistoryPosQueue(@Nullable HistoryPosQueue historyPosQueue) {
        projectileTail$historyPosQueue = historyPosQueue;
    }
}