package su.plo.lib.mod.client.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import su.plo.lib.mod.client.Inputs;
import su.plo.lib.mod.client.gui.TooltipData;
import su.plo.lib.mod.extensions.MinecraftKt;
import su.plo.lib.mod.client.render.gui.GuiRenderContext;
import lombok.Getter;
import lombok.ToString;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.plo.lib.mod.client.render.RenderUtil;
import su.plo.voice.client.ModVoiceClient;

import java.util.List;
import java.util.Optional;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.client.gui.GuiGraphicsExtractor;

@ToString
public final class ScreenWrapper
        extends Screen {

    public static void openScreen(@Nullable GuiScreen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        if (screen == null) {
            minecraft.execute(() -> MinecraftKt.setCurrentScreen(minecraft, null));
            return;
        }

        ScreenWrapper wrapped = new ScreenWrapper(screen);

        wrapped.screen.screen = wrapped;
        minecraft.execute(() -> MinecraftKt.setCurrentScreen(minecraft, wrapped));
    }

    public static Optional<ScreenWrapper> getCurrentWrappedScreen() {
        Screen screen = MinecraftKt.currentScreen(Minecraft.getInstance());
        if (screen instanceof ScreenWrapper) {
            return Optional.of((ScreenWrapper) screen);
        }

        return Optional.empty();
    }

    @Getter
    private final GuiScreen screen;

    private boolean ignoreFirstMove = true;

    private int lastMouseX;
    private int lastMouseY;
    private float lastPartialTicks;

    private ScreenWrapper(@NotNull GuiScreen screen) {
        super(RenderUtil.getTextConverter().convert(screen.getTitle()));

        this.screen = screen;
    }

    // Screen override
    @NotNull
    @Override
    public Component getTitle() {
        if (screen == null) {
            return super.getTitle();
        }

        return RenderUtil.getTextConverter().convert(screen.getTitle());
    }

    @Override
    public void tick() {
        screen.tick();
    }

    @Override
    protected void init() {
        screen.init();

        ModVoiceClient.INSTANCE.getEventBus().unregister(
                ModVoiceClient.INSTANCE,
                this
        );
        ModVoiceClient.INSTANCE.getEventBus().register(
                ModVoiceClient.INSTANCE,
                this
        );
    }

    @Override
    protected void repositionElements() {
        screen.repositionElements();
    }

    @Override
    public void rebuildWidgets() {
        super.rebuildWidgets();
    }

    @Override
    public void removed() {
        ModVoiceClient.INSTANCE.getEventBus().unregister(
                ModVoiceClient.INSTANCE,
                this
        );

        screen.removed();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        // 26.4: the mouse and partial ticks come from the extractor.
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        float partialTicks = guiGraphics.partialTicks();
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        lastPartialTicks = partialTicks;
        GuiRenderContext context = new GuiRenderContext(guiGraphics);
        screen.render(context, mouseX, mouseY, partialTicks);
    }

    public void extractBackground(@NotNull GuiRenderContext context) {
        context.flush();
        super.extractBackground(context.getMcContext());
        context.flush();
    }

//    @Override
//    protected void updateNarratedWidget(@NotNull NarrationElementOutput narrationOutput) {
//        screen.updateNarratedWidget(new ModScreenNarrationOutput(narrationOutput));
//    }

    // ContainerEventHandler override
     @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean bl) {
        screen.mouseClicked(event.x(), event.y(), event.button());
        return false;
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent event) {
        screen.mouseReleased(event.x(), event.y(), event.button());
        return false;
    }

    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent event, double deltaX, double deltaY) {
        screen.mouseDragged(event.x(), event.y(), event.button(), deltaX, deltaY);
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double delta) {
        screen.mouseScrolled(mouseX, mouseY, delta);
        return false;
    }

    @Override
    public boolean charTyped(@NotNull CharacterEvent event) {
        return screen.charTyped((char) event.codepoint(), 0);
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        return innerKeyPressed(event.key(), event.keycode(), event.modifiers());
    }

    @Override
    public boolean isInputCaptured() {
        return screen.capturesInput();
    }

    private boolean innerKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 0) {
            return false;
        }

        if (screen.keyPressed(keyCode, modifiers)) {
            return true;
        }

        if (shouldCloseOnEsc() && keyCode == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }

        if (keyCode == InputConstants.KEY_TAB) {
            boolean shiftKeyDown = Inputs.hasShiftDown();

            return screen.changeFocus(!shiftKeyDown);
        }

        return false;
    }

     @Override
     public boolean keyReleased(@NotNull KeyEvent event) {
         if (screen.keyReleased(event.key(), (char) 0, event.modifiers())) {
             return false;
         }

         super.keyReleased(event);
         return false;
     }

    // MinecraftScreen impl
    @Override
    public boolean shouldCloseOnEsc() {
        return screen.shouldCloseOnEsc();
    }

    @Override
    public void onClose() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> MinecraftKt.setCurrentScreen(minecraft, null));
    }

    public void renderTooltipWrapped(
            @NotNull GuiRenderContext context,
            @NotNull TooltipData tooltip
    ) {
        context.getMcContext().setTooltipForNextFrame(
                tooltip.getLines(),
                tooltip.getX(),
                tooltip.getY()
        );
    }

//    @RequiredArgsConstructor
//    class ModScreenNarrationOutput implements NarrationOutput {
//
//        private final NarrationElementOutput narrationOutput;
//
//        @Override
//        public void add(@NotNull Type type, @NotNull MinecraftTextComponent component) {
//            narrationOutput.add(
//                    NarratedElementType.valueOf(type.name()),
//                    textConverter.convert(component)
//            );
//        }
//
//        @Override
//        public NarrationOutput nest() {
//            return new ModScreenNarrationOutput(narrationOutput.nest());
//        }
//    }
}
