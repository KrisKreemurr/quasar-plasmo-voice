package su.plo.voice.client.render.voice

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.rendertype.RenderType
import su.plo.lib.mod.client.render.GeometrySubmitContext
import su.plo.lib.mod.client.render.RenderUtil
import su.plo.slib.api.chat.component.McTextComponent

import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.state.level.CameraRenderState

class EntityIconRenderContext(
    override val stack: PoseStack,
    val camera: CameraRenderState,
    override val collector: SubmitNodeCollector,
) : GeometrySubmitContext {
    override fun submitGeometry(renderType: RenderType, write: (PoseStack.Pose, VertexConsumer) -> Unit) {
        collector.submitCustomGeometry(stack, renderType) { pose, buffer -> write(pose, buffer) }
    }
}

fun EntityIconRenderContext.submitText(
    text: McTextComponent,
    x: Int,
    y: Int,
    color: Int,
    backgroundColor: Int,
    light: Int,
    seeThrough: Boolean,
) {
    val charSequence = RenderUtil.getVisualOrderText(text)
    val displayMode = if (seeThrough) Font.DisplayMode.SEE_THROUGH else Font.DisplayMode.NORMAL

    collector.submitText(
        stack,
        x.toFloat(), y.toFloat(),
        charSequence,
        false,
        displayMode,
        light,
        color,
        backgroundColor,
        0,
    )
}
