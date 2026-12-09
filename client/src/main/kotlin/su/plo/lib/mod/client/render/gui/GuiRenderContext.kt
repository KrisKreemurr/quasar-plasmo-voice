package su.plo.lib.mod.client.render.gui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.locale.Language
import net.minecraft.network.chat.FormattedText
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import su.plo.lib.mod.client.gui.widget.GuiWidgetTexture
import su.plo.lib.mod.client.render.Colors
import su.plo.lib.mod.client.render.Colors.times
import su.plo.lib.mod.client.render.RenderUtil
import su.plo.lib.mod.client.render.ScissorState
import su.plo.lib.mod.client.render.shader.SolidColorShader
import su.plo.slib.api.chat.component.McTextComponent
import su.plo.voice.client.mixin.accessor.GuiGraphicsAccessor
import java.awt.Color

import com.mojang.blaze3d.platform.cursor.CursorType

import org.joml.Matrix3x2fStack


private const val ICON_SHADOW_BRIGHTNESS = 0.25

class GuiRenderContext(
    val mcContext: GuiGraphicsExtractor,
) {
    val stack: Matrix3x2fStack
        get() = mcContext.pose()

    private val scissorStack: ArrayDeque<ScissorState> = ArrayDeque()

    fun applyScissorState(state: ScissorState?) {
        if (state != null) {
            scissorStack.add(state)
        } else {
            scissorStack.removeLast()
        }

        if (state != null) {
        // I don't understand why, but mojang subtracts x and y from width and height respectively
            mcContext.enableScissor(state.x, state.y, state.width + state.x, state.height + state.y)
        } else {
            mcContext.disableScissor()
        }
    }

    fun getScissorState(): ScissorState? =
        scissorStack.lastOrNull()

    fun flush() {
        mcContext.nextStratum();
    }

    @JvmOverloads
    fun blit(
        textureLocation: Identifier,
        x: Int,
        y: Int,
        u: Float,
        v: Float,
        width: Int,
        height: Int,
        textureWidth: Int,
        textureHeight: Int,
        color: Color = Colors.WHITE,
        pipeline: GuiTexturePipeline = GuiPipelines.TEXTURE,
    ) = blit(
        textureLocation,
        x,
        y,
        width,
        height,
        u,
        v,
        width,
        height,
        textureWidth,
        textureHeight,
        color,
        pipeline,
    )

    @JvmOverloads
    fun blit(
        textureLocation: Identifier,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        u: Float,
        v: Float,
        regionWidth: Int,
        regionHeight: Int,
        textureWidth: Int,
        textureHeight: Int,
        color: Color = Colors.WHITE,
        pipeline: GuiTexturePipeline = GuiPipelines.TEXTURE,
    ) = blitUv(
        textureLocation,
        x,
        x + width,
        y,
        y + height,
        u / textureWidth,
        (u + regionWidth) / textureWidth,
        v / textureHeight,
        (v + regionHeight) / textureHeight,
        color,
        pipeline,
    )

    @JvmOverloads
    fun blitUv(
        textureLocation: Identifier,
        x0: Int,
        x1: Int,
        y0: Int,
        y1: Int,
        u0: Float,
        u1: Float,
        v0: Float,
        v1: Float,
        color: Color = Colors.WHITE,
        pipeline: GuiTexturePipeline = GuiPipelines.TEXTURE,
    ) {
        val accessor = mcContext as GuiGraphicsAccessor
        accessor.plasmovoice_innerBlit(pipeline.mc, textureLocation, x0, x1, y0, y1, u0, u1, v0, v1, color.rgb)
    }

    @JvmOverloads
    fun blitIcon(
        icon: Identifier,
        x: Int,
        y: Int,
        width: Int,
        height: Int = width,
        color: Color = Colors.WHITE,
        shadowColor: Color? = color,
        shadowOffsetX: Int = 1,
        shadowOffsetY: Int = 1,
    ) {
        if (shadowColor != null && SolidColorShader.isAvailable()) {
            blitUv(
                icon,
                x + shadowOffsetX,
                x + shadowOffsetX + width,
                y + shadowOffsetY,
                y + shadowOffsetY + height,
                0f, 1f, 0f, 1f,
                shadowColor * ICON_SHADOW_BRIGHTNESS,
                GuiPipelines.TEXTURE_SOLID_COLOR,
            )
        }

        blitUv(icon, x, x + width, y, y + height, 0f, 1f, 0f, 1f, color)
    }

    fun blitSprite(
        sprite: GuiWidgetTexture,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
    ) {
        mcContext.blitSprite(GuiPipelines.TEXTURE.mc, sprite.location, x, y, width, height)
    }

    @JvmOverloads
    fun drawString(
        text: McTextComponent,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
        seeThrough: Boolean = false,
    ): Int = drawString(RenderUtil.getVisualOrderText(text), x, y, color, dropShadow, seeThrough)

    @JvmOverloads
    fun drawString(
        text: FormattedCharSequence,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
        seeThrough: Boolean = false,
    ): Int {
        val font = Minecraft.getInstance().font
        mcContext.text(font, text, x, y, color.rgb, dropShadow)

        return RenderUtil.getStringX(text, x, dropShadow)
    }

    @JvmOverloads
    fun drawString(
        text: String,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
        seeThrough: Boolean = false,
    ): Int = drawString(
        Language.getInstance().getVisualOrder(FormattedText.of(text)),
        x,
        y,
        color,
        dropShadow,
        seeThrough,
    )

    @JvmOverloads
    fun drawCenteredString(
        text: McTextComponent,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
    ): Int = drawCenteredString(RenderUtil.getVisualOrderText(text), x, y, color, dropShadow)

    @JvmOverloads
    fun drawCenteredString(
        text: String,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
    ): Int = drawString(
        text,
        x - RenderUtil.getStringWidth(text) / 2,
        y,
        color,
        dropShadow,
    )

    @JvmOverloads
    fun drawCenteredString(
        text: FormattedCharSequence,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
    ): Int = drawString(
        text,
        x - RenderUtil.getTextWidth(text) / 2,
        y,
        color,
        dropShadow,
    )

    @JvmOverloads
    fun drawStringMultiLineCentered(
        text: McTextComponent,
        width: Int,
        y: Int,
        yGap: Int,
        color: Color,
        dropShadow: Boolean = true,
    ): Int {
        val lines = RenderUtil.splitLines(text, width)
        val lineHeight = RenderUtil.getFontHeight()

        lines.forEachIndexed { index, line ->
            val lineY = (lineHeight + yGap) * index

            drawCenteredString(
                line,
                width / 2,
                y + lineY + lineHeight,
                color,
                dropShadow
            )
        }

        return lines.size
    }

    @JvmOverloads
    fun drawStringMultiLine(
        text: McTextComponent,
        x: Int,
        y: Int,
        color: Color,
        width: Int,
        dropShadow: Boolean = true,
    ): Int  {
        val lines = RenderUtil.splitLines(text, width)
        val lineHeight = RenderUtil.getFontHeight()

        lines.forEachIndexed { index, line ->
            val lineY = lineHeight * index

            drawString(
                line,
                x,
                y + lineY + lineHeight - 1,
                color,
                dropShadow
            )
        }

        return lines.size
    }

    @JvmOverloads
    fun drawOrderedString(
        text: McTextComponent,
        width: Int,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
    ) {
        drawString(
            RenderUtil.getTruncatedText(text, width),
            x,
            y,
            color,
            dropShadow
        )
    }

    @JvmOverloads
    fun drawCenteredOrderedString(
        text: McTextComponent,
        width: Int,
        x: Int,
        y: Int,
        color: Color,
        dropShadow: Boolean = true,
    ) {
        drawCenteredString(
            RenderUtil.getTruncatedText(text, width),
            x,
            y,
            color,
            dropShadow
        )
    }

    @JvmOverloads
    fun fill(
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int,
        color: Color,
        pipeline: GuiColorPipeline = GuiPipelines.COLOR,
    ) {
        mcContext.fill(pipeline.mc, x0, y0, x1, y1, color.rgb)
    }

    fun fillGradient(
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int,
        startColor: Color,
        endColor: Color,
    ) {
        mcContext.fillGradient(x0, y0, x1, y1, startColor.rgb, endColor.rgb)
    }

    fun requestCursor(cursorType: CursorType) {
        mcContext.requestCursor(cursorType)
    }

    fun requestCursor(cursor: GuiCursor) {
        mcContext.requestCursor(cursor.mc())
    }

}
