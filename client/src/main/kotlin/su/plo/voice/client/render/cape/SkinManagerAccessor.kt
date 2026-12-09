package su.plo.voice.client.render.cape

import java.io.File

import net.minecraft.client.renderer.texture.SkinTextureDownloader

interface SkinManagerAccessor {

    fun plasmovoice_skinsCacheFolder(): File

    fun plasmovoice_skinTextureDownloader(): SkinTextureDownloader
}
