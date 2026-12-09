package su.plo.lib.mod.client.render.level

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.rendertype.RenderType
import su.plo.lib.mod.client.render.GeometrySubmitContext

import net.minecraft.client.renderer.state.level.CameraRenderState

import net.minecraft.client.renderer.SubmitNodeCollection
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.feature.CustomFeatureRenderer

data class LevelRenderContext(
    override val stack: PoseStack,
    val state: LevelRenderStateHolder,
    override val collector: SubmitNodeCollector,
) : GeometrySubmitContext {
    val camera: CameraRenderState
        get() = state.state.cameraRenderState

    override fun submitGeometry(renderType: RenderType, write: (PoseStack.Pose, VertexConsumer) -> Unit) {
        val collection = collector.order(0) as SubmitNodeCollection
        collection.afterTerrain.submit(
            CustomFeatureRenderer.Submit(stack.last().copy(), renderType) { pose, buffer -> write(pose, buffer) }
        )
    }
}
