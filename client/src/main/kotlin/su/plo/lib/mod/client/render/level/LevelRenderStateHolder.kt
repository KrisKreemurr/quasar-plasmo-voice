package su.plo.lib.mod.client.render.level

import net.minecraft.resources.Identifier

import com.google.common.collect.Maps
import net.minecraft.client.renderer.state.level.LevelRenderState

import net.minecraft.util.context.ContextKey

private val renderStateKeys: MutableMap<Identifier, ContextKey<Any>> = Maps.newConcurrentMap()

class LevelRenderStateHolder(
    val state: LevelRenderState,
) {
    fun set(key: Identifier, value: Any) {
        state.setRenderData(
            renderStateKeys.getOrPut(key) { ContextKey(key) },
            value,
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: Identifier): T? =
        state.getRenderData(renderStateKeys.getOrPut(key) { ContextKey(key) }) as T?
}

