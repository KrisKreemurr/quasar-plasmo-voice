package su.plo.lib.mod.client.render.gui

import su.plo.lib.mod.client.ResourceLocationUtil
import su.plo.lib.mod.client.render.shader.SolidColorShader

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines
import su.plo.voice.client.mixin.accessor.RenderPipelinesAccessor


class GuiColorPipeline(
    val mc: RenderPipeline,
)

class GuiTexturePipeline(
    val mc: RenderPipeline,
)

object GuiPipelines {
    private val SOLID_COLOR_LOCATION = ResourceLocationUtil.mod("pipeline/gui_texture_solid_color")

    @JvmField val COLOR = GuiColorPipeline(RenderPipelines.GUI)
    @JvmField val COLOR_OVERLAY = COLOR
    @JvmField val TEXTURE = GuiTexturePipeline(RenderPipelines.GUI_TEXTURED)
    @JvmField val TEXTURE_OVERLAY = TEXTURE
    @JvmField val TEXTURE_SOLID_COLOR = GuiTexturePipeline(
        RenderPipeline.builder(RenderPipelinesAccessor.plasmovoice_guiTexturedSnippet())
            .withLocation(SOLID_COLOR_LOCATION)
            .withVertexShader(SolidColorShader.LOCATION)
            .withFragmentShader(SolidColorShader.LOCATION)
            .build()
    )

}
