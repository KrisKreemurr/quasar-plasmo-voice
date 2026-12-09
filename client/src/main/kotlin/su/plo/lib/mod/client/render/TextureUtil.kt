package su.plo.lib.mod.client.render

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import su.plo.voice.BaseVoice
import java.util.Base64

import net.minecraft.client.renderer.texture.DynamicTexture

private val LOGGER = BaseVoice.createLogger("TextureUtil")

fun registerBase64Texture(
    texture: String,
    textureLocation: Identifier,
): Identifier {
    val base64string = texture.substringAfter("base64;").replace("\n", "")

    // register base64 icon in minecraft resources
    Minecraft.getInstance().execute {
        val image =
            try {
                readBase64Image(base64string)
            } catch (e: Exception) {
                LOGGER.warn("Failed to decode base64 texture {}", textureLocation, e)
                return@execute
            }

        Minecraft.getInstance().textureManager.register(
            textureLocation,
            DynamicTexture(
                { textureLocation.toDebugFileName() },
                image
            )
        )
    }

    return textureLocation
}

private fun readBase64Image(base64string: String): NativeImage =
    NativeImage.read(Base64.getDecoder().decode(base64string))
