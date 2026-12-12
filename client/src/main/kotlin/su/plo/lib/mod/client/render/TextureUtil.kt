package su.plo.lib.mod.client.render

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import su.plo.voice.BaseVoice
import java.util.Base64

import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureHandle
import net.minecraft.client.renderer.texture.TextureResources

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

        // 26.4: DynamicTexture is gone. Upload once, and free the GPU texture when the manager releases it.
        val resources = image.use { TextureResources.from2dImage({ textureLocation.toDebugFileName() }, it) }
        Minecraft.getInstance().textureManager.registerProvider(
            textureLocation,
            object : ExternalTextureProvider(resources) {
                override fun releaseTexture(texture: TextureHandle) {
                    resources.close()
                }
            }
        )
    }

    return textureLocation
}

private fun readBase64Image(base64string: String): NativeImage =
    NativeImage.read(Base64.getDecoder().decode(base64string))
