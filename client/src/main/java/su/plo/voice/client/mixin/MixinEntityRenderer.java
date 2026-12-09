package su.plo.voice.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import su.plo.lib.mod.client.render.entity.EntityRenderState;
import su.plo.voice.client.render.voice.EntityIconStateExtractor;
import su.plo.voice.client.render.voice.EntityIconRenderer;
import su.plo.voice.client.render.voice.EntityIconRenderContext;
import su.plo.voice.client.render.voice.EntityVoiceIconState;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import su.plo.voice.client.render.EntityRenderStateAccessor;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {
    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    public void createRenderState(Entity entity, float f, CallbackInfoReturnable<net.minecraft.client.renderer.entity.state.EntityRenderState> cir) {
        EntityVoiceIconState voiceIconState = EntityIconStateExtractor.extract(entity);

        EntityRenderStateAccessor entityRenderStateAccessor = (EntityRenderStateAccessor) cir.getReturnValue();
        entityRenderStateAccessor.plasmovoice_setEntityVoiceIcon(voiceIconState);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    public void submit(
            net.minecraft.client.renderer.entity.state.EntityRenderState mcEntityRenderState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState cameraRenderState,
            CallbackInfo ci
    ) {
        if ((Object) this instanceof DisplayRenderer) return;

        EntityRenderStateAccessor entityRenderStateAccessor = (EntityRenderStateAccessor) mcEntityRenderState;
        EntityVoiceIconState voiceIconState = entityRenderStateAccessor.plasmovoice_getEntityVoiceIconState();

        if (voiceIconState == null) return;

        EntityRenderState entityRenderState = new EntityRenderState(mcEntityRenderState);

        EntityIconRenderContext context = new EntityIconRenderContext(poseStack, cameraRenderState, submitNodeCollector);
        EntityIconRenderer.render(entityRenderState, voiceIconState, context);
    }

}
