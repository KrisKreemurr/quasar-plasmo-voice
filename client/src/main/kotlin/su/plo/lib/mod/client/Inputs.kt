package su.plo.lib.mod.client

import net.minecraft.client.Minecraft
import su.plo.voice.api.client.config.hotkey.Hotkey

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.input.InputQuirks

object Inputs {

    @JvmStatic
    var lastPressedKey: Hotkey.Key? = null

    @JvmStatic
    fun isLastInputKeyboard(): Boolean =
        Minecraft.getInstance().lastInputType.isKeyboard

    @JvmStatic
    @JvmOverloads
    fun hasShiftDown(modifiers: Int? = null): Boolean =
        if (modifiers != null) {
            (modifiers and 1) != 0
        } else {
            Minecraft.getInstance().hasShiftDown()
        }

    @JvmStatic
    fun hasControlDown(modifiers: Int): Boolean =
        (modifiers and InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER) != 0

    @JvmStatic
    fun hasAltDown(modifiers: Int): Boolean =
        (modifiers and 4) != 0

    @JvmStatic
    fun isSelectAll(keyCode: Int, modifiers: Int): Boolean =
        keyCode == InputConstants.KEY_A && hasControlDown(modifiers) && !hasShiftDown(modifiers) && !hasAltDown(modifiers)

    @JvmStatic
    fun isCopy(keyCode: Int, modifiers: Int): Boolean =
        keyCode == InputConstants.KEY_C && hasControlDown(modifiers) && !hasShiftDown(modifiers) && !hasAltDown(modifiers)

    @JvmStatic
    fun isPaste(keyCode: Int, modifiers: Int): Boolean =
        keyCode == InputConstants.KEY_V && hasControlDown(modifiers) && !hasShiftDown(modifiers) && !hasAltDown(modifiers)

    @JvmStatic
    fun isCut(keyCode: Int, modifiers: Int): Boolean =
        keyCode == InputConstants.KEY_X && hasControlDown(modifiers) && !hasShiftDown(modifiers) && !hasAltDown(modifiers)
}
