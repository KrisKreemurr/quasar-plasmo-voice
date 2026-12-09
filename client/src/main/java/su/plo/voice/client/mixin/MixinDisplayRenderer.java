package su.plo.voice.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.world.entity.Display;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import su.plo.lib.mod.client.render.entity.EntityRenderState;
import su.plo.voice.client.render.voice.EntityIconRenderer;
import su.plo.voice.client.render.voice.EntityIconRenderContext;
import su.plo.voice.client.render.voice.EntityVoiceIconState;

import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import su.plo.voice.client.render.EntityRenderStateAccessor;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;

@Mixin(DisplayRenderer.class)
public abstract class MixinDisplayRenderer {

    @Shadow
    private Quaternionf calculateOrientation(Display.RenderState renderState, DisplayEntityRenderState state, Quaternionf output) {
        throw new AssertionError();
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/DisplayEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("RETURN"))
    public void submit(
            DisplayEntityRenderState displayState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState cameraRenderState,
            CallbackInfo ci
    ) {
        EntityVoiceIconState iconState = plasmovoice_getDisplayIconState(displayState);
        if (iconState == null) return;

        EntityRenderState entityRenderState = new EntityRenderState(displayState);
        EntityIconRenderContext context = new EntityIconRenderContext(poseStack, cameraRenderState, submitNodeCollector);
        EntityIconRenderer.render(entityRenderState, iconState, context);
    }

    @Unique
    private EntityVoiceIconState plasmovoice_getDisplayIconState(DisplayEntityRenderState displayState) {
        EntityVoiceIconState iconState = ((EntityRenderStateAccessor) displayState).plasmovoice_getEntityVoiceIconState();
        Display.RenderState renderState = displayState.renderState;
        if (iconState == null || renderState == null) return iconState;

        Quaternionf orientation = calculateOrientation(renderState, displayState, new Quaternionf());
        return plasmovoice_offsetByTranslation(iconState, renderState.transformation().get(displayState.interpolationProgress), orientation);
    }

    @Unique
    private static EntityVoiceIconState plasmovoice_offsetByTranslation(
            EntityVoiceIconState iconState,
            Transformation transformation,
            Quaternionf orientation
    ) {
        Vector3f offset = orientation.transform(transformation.translation(), new Vector3f());
        return iconState.withOffset(offset.x, offset.y, offset.z);
    }
}
