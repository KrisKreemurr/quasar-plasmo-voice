package su.plo.lib.mod.extensions

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

fun Minecraft.currentScreen(): Screen? =
    this.gui.screen()

fun Minecraft.setCurrentScreen(screen: Screen?) {
    this.gui.setScreen(screen)
}

fun Minecraft.isHudHidden(): Boolean =
    this.gui.hud.isHidden
