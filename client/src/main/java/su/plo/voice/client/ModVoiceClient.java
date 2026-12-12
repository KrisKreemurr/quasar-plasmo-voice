package su.plo.voice.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import su.plo.lib.mod.client.Inputs;
import su.plo.lib.mod.client.render.level.LevelRenderContext;
import su.plo.lib.mod.client.render.level.LevelRenderStateHolder;
import su.plo.slib.api.logging.McLoggerFactory;
import su.plo.slib.mod.logging.Log4jLogger;
import su.plo.voice.client.event.LevelExtractRenderStateEvent;
import su.plo.voice.client.event.LevelRenderEvent;
import su.plo.voice.client.gui.settings.VoiceScreens;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.NotNull;
import su.plo.lib.mod.client.render.RenderUtil;
import su.plo.voice.api.client.audio.device.DeviceFactoryManager;
import su.plo.voice.api.client.connection.ServerConnection;
import su.plo.voice.api.event.EventSubscribe;
import su.plo.voice.client.audio.device.AlInputDeviceFactory;
import su.plo.voice.client.audio.device.AlOutputDeviceFactory;
import su.plo.voice.client.audio.device.JavaxInputDeviceFactory;
import su.plo.voice.client.audio.device.mac.CoreAudioInputDeviceFactory;
import su.plo.voice.util.MacVersionKt;
import su.plo.voice.client.connection.ModClientChannelHandler;
import su.plo.voice.client.event.key.KeyPressedEvent;
import su.plo.voice.client.render.ModHudRenderer;
import su.plo.voice.util.version.PlatformLoader;


import su.plo.slib.mod.channel.ModChannelManager;
import su.plo.voice.server.ModVoiceServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;

import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import su.plo.lib.mod.client.render.feature.SeeThroughGeometryFeatureRenderer;



import su.plo.lib.mod.client.ResourceLocationUtil;


import java.io.File;
import java.util.Optional;

public final class ModVoiceClient extends BaseVoiceClient
{

    // static instance is used for access from mixins
    public static ModVoiceClient INSTANCE;

    private final String modId = "plasmovoice";

    public static final KeyMapping MENU_KEY = new KeyMapping(
            "key.plasmovoice.settings",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_V,
            KeyMapping.Category.register(ResourceLocationUtil.mod("name"))
    );

    private final ModClientChannelHandler handler = new ModClientChannelHandler(this);

    public ModVoiceClient() {
        super(PlatformLoader.NEO_FORGE);

        DeviceFactoryManager factoryManager = getDeviceFactoryManager();

        // OpenAL
        factoryManager.registerDeviceFactory(new AlOutputDeviceFactory(this));
        factoryManager.registerDeviceFactory(new AlInputDeviceFactory(this));

        // JavaX input
        getDeviceFactoryManager().registerDeviceFactory(new JavaxInputDeviceFactory(this));

        // macOS microphone helper
        if (MacVersionKt.isMac() && MacVersionKt.checkMacOsVersion(11, 0)) {
            factoryManager.registerDeviceFactory(new CoreAudioInputDeviceFactory(this));
        }

        INSTANCE = this;
        RenderUtil.getTextConverter().setLanguageSupplier(createLanguageSupplier());

    }

    @Override
    protected void onServerDisconnect() {
        super.onServerDisconnect();
        handler.close();
    }

    @EventSubscribe
    public void onKeyPressed(@NotNull KeyPressedEvent event) {
        if (Minecraft.getInstance().player == null) return;
        if (MENU_KEY.consumeClick()) VoiceScreens.INSTANCE.openSettings(this);

        Inputs.setLastPressedKey(event.getKey());
    }

    @Override
    public @NotNull File getConfigFolder() {
        return new File("config/" + modId);
    }

    @Override
    public Optional<ServerConnection> getServerConnection() {
        return handler.getConnection();
    }


    public void onInitialize() {
        super.onInitialize();
        ModChannelManager.Companion.registerClientHandler(ModVoiceServer.CHANNEL, handler);
    }

    @Override
    public void onShutdown() {
        super.onShutdown();
    }

    @SubscribeEvent
    public void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        onServerDisconnect();
    }

    @SubscribeEvent
    public void onWorldRenderExtractState(ExtractLevelRenderStateEvent event) {
        LevelExtractRenderStateEvent.INSTANCE.getInvoker().onExtract(
                event.getLevel(),
                event.getCamera(),
                event.getDeltaTracker().getRealtimeDeltaTicks(),
                new LevelRenderStateHolder(event.getRenderState())
        );
    }



    @SubscribeEvent
    public void onWorldSubmitGeometry(SubmitCustomGeometryEvent event) {
        LevelRenderEvent.INSTANCE.getInvoker().onRender(
                new LevelRenderContext(
                        event.getPoseStack(),
                        new LevelRenderStateHolder(event.getLevelRenderState()),
                        event.getSubmitNodeCollector()
                )
        );
    }



    @EventBusSubscriber(
            modid = "plasmovoice",
            value = Dist.CLIENT
    )
    public static class ClientEvents {

        @SubscribeEvent
        public static void onKeyMappingsRegister(RegisterKeyMappingsEvent event) {
            event.register(MENU_KEY);
        }

        @SubscribeEvent
        public static void onGuiLayersRegister(RegisterHudLayersEvent event) {
            event.registerAbove(VanillaHudLayers.CHAT, ModHudRenderer.KEY, graphics -> ModHudRenderer.render(graphics, Minecraft.getInstance().getDeltaTracker()));
        }

        @SubscribeEvent
        public static void onFeatureRenderersRegister(RegisterFeatureRenderersEvent event) {
            event.register(SeeThroughGeometryFeatureRenderer.TYPE, new SeeThroughGeometryFeatureRenderer());
        }
    }

}
