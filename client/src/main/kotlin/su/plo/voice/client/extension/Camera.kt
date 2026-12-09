package su.plo.voice.client.extension

import net.minecraft.client.Camera
import net.minecraft.world.phys.Vec3

import net.minecraft.client.renderer.state.level.CameraRenderState

fun CameraRenderState.position(): Vec3 =
    pos

fun Camera.position(): Vec3 =
    this.position()
