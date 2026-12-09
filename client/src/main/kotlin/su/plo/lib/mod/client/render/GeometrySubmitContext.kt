package su.plo.lib.mod.client.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.resources.Identifier

import net.minecraft.client.renderer.rendertype.RenderTypes

import net.minecraft.client.renderer.SubmitNodeCollector

import su.plo.lib.mod.client.render.feature.SeeThroughGeometryFeatureRenderer

interface GeometrySubmitContext {
    val stack: PoseStack

    val collector: SubmitNodeCollector

    fun submitGeometry(renderType: RenderType, write: (PoseStack.Pose, VertexConsumer) -> Unit)
}

fun GeometrySubmitContext.submitTexturedGeometry(
    texture: Identifier,
    seeThrough: Boolean,
    write: (PoseStack.Pose, VertexConsumer) -> Unit,
) {
    val renderType = if (seeThrough) RenderTypes.textSeeThrough(texture) else RenderTypes.text(texture)

    if (seeThrough) {
        SeeThroughGeometryFeatureRenderer.submit(collector, stack.last().copy(), renderType) { pose, buffer ->
            write(pose, buffer)
        }
        return
    }

    submitGeometry(renderType, write)
}
