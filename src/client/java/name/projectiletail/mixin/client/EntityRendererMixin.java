package name.projectiletail.mixin.client;

import name.projectiletail.EntityRenderPara;
import name.projectiletail.TailRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity> {
    @Inject(method = "render",at = @At("HEAD"))
    @SuppressWarnings("unchecked")
    void renderProjectileTail(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci){
        if(this instanceof TailRenderer<?>){
            ((TailRenderer<T>) this).render(new EntityRenderPara<T>(
                    entity,yaw,tickDelta,matrices,vertexConsumers,light
            ));
        }
    }
}
