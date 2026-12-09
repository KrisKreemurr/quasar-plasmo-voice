package su.plo.lib.mod.client.render.entity

import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3
import net.minecraft.client.renderer.entity.state.EntityRenderState as McEntityRenderState
import net.minecraft.client.renderer.entity.state.AvatarRenderState

class EntityRenderState(
    private val entityState: McEntityRenderState,
) {
    val distanceToCameraSquared: Double
        get() = entityState.distanceToCameraSq
    val isDiscrete: Boolean
        get() = entityState.isDiscrete
    val nameTag: Component?
        get() = entityState.nameTag
    val nameTagAttachment: Vec3 =
        entityState.nameTagAttachment ?: Vec3(0.0, entityState.boundingBoxHeight.toDouble(), 0.0)
    val hasScoreboardText: Boolean
        get() =
            if (entityState is AvatarRenderState)
                entityState.scoreText != null
            else
                false
    val light: Int
        get() = entityState.lightCoords
}
