package name.projectiletail.mixin.client;

import name.projectiletail.HasPositionQueue;
import name.projectiletail.HistoryPosQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin implements HasPositionQueue {
    @Unique
    HistoryPosQueue projectileTail$historyPosQueue;

    @Override
    public HistoryPosQueue getHistoryPosQueue() {
        return projectileTail$historyPosQueue;
    }

    @Override
    public void setHistoryPosQueue(HistoryPosQueue historyPosQueue) {
        projectileTail$historyPosQueue = historyPosQueue;
    }
}