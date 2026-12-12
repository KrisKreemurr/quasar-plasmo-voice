package su.plo.lib.mod.client.render.gui

import su.plo.lib.mod.client.ResourceLocationUtil
import su.plo.lib.mod.client.render.shader.SolidColorShader

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant

// 26.4: GUI draws name a GuiPipeline (a pipeline plus its sort key), made once per pipeline.
class GuiColorPipeline(
    val mc: GuiPipeline,
)

class GuiTexturePipeline(
    val mc: GuiPipeline,
)

object GuiPipelines {
    private val SOLID_COLOR_LOCATION = ResourceLocationUtil.mod("pipeline/gui_texture_solid_color")

    @JvmField val COLOR = GuiColorPipeline(GuiPipeline.DEFAULT)
    @JvmField val COLOR_OVERLAY = COLOR
    @JvmField val TEXTURE = GuiTexturePipeline(GuiPipeline.TEXTURED)
    @JvmField val TEXTURE_OVERLAY = TEXTURE

    // Built like vanilla's textured GUI pipeline (RenderPipelines.gui), with our solid-colour shader.
    @JvmField val TEXTURE_SOLID_COLOR = GuiTexturePipeline(
        GuiPipeline.of {
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(SOLID_COLOR_LOCATION)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withColorTargetState(GuiRenderPipelineVariant.TEXTURED.colorTargetState())
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexShader(SolidColorShader.LOCATION)
                .withFragmentShader(SolidColorShader.LOCATION)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .build()
        }
    )
}
