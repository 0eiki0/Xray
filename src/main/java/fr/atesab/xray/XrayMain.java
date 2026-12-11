package fr.atesab.xray;

import com.mojang.blaze3d.platform.InputConstants;
import fr.atesab.xray.color.ColorSupplier;
import fr.atesab.xray.color.IColorObject;
import fr.atesab.xray.color.TextHudBuffer;
import fr.atesab.xray.config.*;
import fr.atesab.xray.screen.XrayMenu;
import fr.atesab.xray.utils.KeyInput;
import fr.atesab.xray.utils.XrayUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents.AfterBlockOutlineExtraction;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class XrayMain implements ClientModInitializer, HudElement, EndTick, AfterBlockOutlineExtraction {
    public static final String MOD_ID = "atianxray";
    public static final String MOD_NAME = "Xray";
    public static final String[] MOD_AUTHORS = {"ATE47", "ThaEin", "ALFECLARE"};
    public static final URL MOD_SOURCE = XrayUtils.soWhat(() -> new URL("https://github.com/ate47/Xray"));
    public static final URL MOD_ISSUE = XrayUtils.soWhat(() -> new URL("https://github.com/ate47/Xray/issues"));
    public static final URL MOD_LINK = XrayUtils
            .soWhat(() -> new URL("https://www.curseforge.com/minecraft/mc-mods/xray-1-13-rift-modloader"));
    private static final int maxFullbrightStates = 20;
    private static final Logger log = LogManager.getLogger(MOD_ID);

    private static XrayMain instance;

    private boolean fullBrightEnable = false;

    private int internalFullbrightState = 0;

    private KeyMapping configKey, fullbrightKey, locationEnableKey;

    private XrayConfig config;

    private int fullbrightColor = 0;

    private final OptionInstance<Double> gammaBypass = new OptionInstance<>("options.gamma", OptionInstance.noTooltip(), (optionText, value) -> Component.empty(), OptionInstance.UnitDouble.INSTANCE.xmap(
            d -> (double) getInternalFullbrightState(), d -> 1
    ), 0.5, value -> {
    });

    private final IColorObject fullbrightMode = new IColorObject() {
        public int getColor() {
            return fullbrightColor;
        }

        public String getModeName() {
            return I18n.get("x13.mod.fullbright");
        }
    };

    /**
     * Toggle fullBright
     */
    public XrayMain fullBright() {
        return fullBright(!fullBrightEnable);
    }

    /**
     * @return the gamma option
     */
    public OptionInstance<Double> getGammaBypass() {
        // force value
        gammaBypass.set(1.0);
        return gammaBypass;
    }

    /**
     * Set fullBright
     */
    public XrayMain fullBright(boolean enable) {
        fullBrightEnable = enable;
        return internalFullbright();
    }

    public static <T> T getBlockNamesCollected(Collection<Block> blocks, Collector<CharSequence, ?, T> collector) {
        // BLOCK
        return blocks.stream().filter(b -> !Blocks.AIR.equals(b)).map(BuiltInRegistries.BLOCK::getKey).map(Objects::toString).collect(collector);
    }

    /**
     * get a list of block names from a list of blocks
     */
    public static List<CharSequence> getBlockNamesToList(Collection<Block> blocks) {
        return getBlockNamesCollected(blocks, Collectors.toList());
    }

    /**
     * get a String of a list of block names join by space from a list of blocks
     */
    public static String getBlockNamesToString(Collection<Block> blocks) {
        return getBlockNamesCollected(blocks, Collectors.joining(" "));
    }

    /**
     * load internal fullbright by checking if a mode is enabled
     */
    public XrayMain internalFullbright() {
        if (fullBrightEnable) {
            if (internalFullbrightState == 0)
                internalFullbrightState = 1;
            return this;
        }
        boolean modeEnabled = config.getSelectedBlockMode() != null;

        if (modeEnabled) {
            internalFullbrightState = maxFullbrightStates;
        } else {
            internalFullbrightState = 0;
        }
        return this;
    }

    public XrayConfig getConfig() {
        return config;
    }

    public boolean isFullBrightEnable() {
        return fullBrightEnable;
    }

    public boolean isInternalFullbrightEnable() {
        return getInternalFullbrightState() != 0;
    }

    /**
     * @return the internalFullbrightEnable
     */
    public float getInternalFullbrightState() {
        return 20f * internalFullbrightState / maxFullbrightStates;
    }

    private static void log(String message) {
        log.info("[{}] {}", log.getName(), message);
    }

    /**
     * Reload modules
     */
    public XrayMain modules() {
        fullBright(isFullBrightEnable());
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.levelExtractor != null)
                mc.levelExtractor.allChanged();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
        return this;
    }

    public void shouldSideBeRendered(BlockState state, BlockState adjacentState, CallbackInfoReturnable<Boolean> ci) {
        if (ci == null)
            ci = new CallbackInfoReturnable<>("shouldSideBeRendered", true);

        for (BlockConfig mode : getConfig().getBlockConfigs()) {
            mode.shouldSideBeRendered(state, adjacentState, ci);
        }
    }

    public static String significantNumbers(double d) {
        boolean a = d < 0;
        if (a) {
            d *= -1;
        }
        int d1 = (int) (d);
        d %= 1;
        String s = String.format("%.3G", d);
        if (s.length() > 0)
            s = s.substring(1);
        if (s.contains("E+"))
            s = String.format(Locale.US, "%.0f", Double.valueOf(String.format("%.3G", d)));
        return (a ? "-" : "") + d1 + s;
    }

    public XrayMain() {
        instance = this;
    }

    /**
     * get this mod
     */
    public static XrayMain getMod() {
        return instance;
    }

    /**
     * Mod config file
     */
    public static File getSaveFile() {
        Minecraft mc = Minecraft.getInstance();
        return new File(mc.gameDirectory, "config/xray2.json");
    }

    /**
     * Load mod configs
     */
    public void loadConfigs() {
        config = XrayConfig.sync(getSaveFile());
    }

    @Override
    public void onEndTick(Minecraft client) {
        if (internalFullbrightState != 0 && internalFullbrightState < maxFullbrightStates) {
            internalFullbrightState++;
        }
    }

    public void onKeyEvent(KeyInput input) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() != null)
            return;

        if (InputConstants.isKeyDown(input.key())) {
            config.getModes().forEach(mode -> mode.onKeyInput(input));
        }

        if (fullbrightKey.consumeClick()) {
            fullBright();
        }
        if (locationEnableKey.consumeClick()) {
            config.getLocationConfig().setEnabled(!config.getLocationConfig().isEnabled());
        }
        if (configKey.consumeClick()) {
            client.gui.setScreen(new XrayMenu(null));
        }

    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        Minecraft mc = Minecraft.getInstance();
        Font render = mc.font;
        LocalPlayer player = mc.player;

        if (!config.getLocationConfig().isEnabled() || player == null || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }

        TextHudBuffer buffer = new TextHudBuffer();

        buffer.newLine();
        if (config.getLocationConfig().isShowMode()) {
            for (AbstractModeConfig cfg : config.getModes()) {
                if (!cfg.isEnabled()) {
                    continue;
                }
                buffer.append(
                        Component.literal("[" + cfg.getModeName() + "] ")
                        .withStyle(s -> s.withColor(cfg.getColor()))
                );
            }
            if (fullBrightEnable) {
                buffer.append(
                        Component.literal("[" + fullbrightMode.getModeName() + "] ")
                                .withStyle(s -> s.withColor(fullbrightMode.getColor()))
                );
            }
        }

        if (config.getLocationConfig().isEnabled()) {
			Component[] format = LocationFormatTool.applyColor(
					getConfig().getLocationConfig().getCompiledFormat().apply(mc, player, mc.level)
			);

            if (config.getLocationConfig().isShowMode() && config.getLocationConfig().isModesOnOwnLine()) {
                buffer.newLineIfNotEmpty();
            }

            if (format.length > 0) {
                buffer.append(format[0]);

                for (int i = 1; i < format.length; i++) {
                    buffer.newLine();
                    buffer.append(format[i]);
                }
            }
        }

        buffer.draw(
                context,
                mc.getWindow().getGuiScaledWidth(),
                mc.getWindow().getGuiScaledHeight(),
                config.getLocationConfig(),
                render
        );
    }

    @Override
    public void afterBlockOutlineExtraction(LevelExtractionContext context, @Nullable HitResult result) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = context.level();
        LocalPlayer player = minecraft.player;

        if (player == null || level == null || config.getEspConfigs().stream().noneMatch(ESPConfig::isEnabled)) {
            return;
        }

        float delta = context.deltaTracker().getGameTimeDeltaPartialTick(false);
        Camera mainCamera = context.camera();
        Vector3fc look = mainCamera.forwardVector();
        // start the tracers a bit in front of the camera
        Vec3 tracerStart = mainCamera.position().add(look.x(), look.y(), look.z());
        float lineWidth = config.getEspLineWidth();

        int maxTracerRange = config.getMaxTracerRange();
        int maxDistanceSquared = maxTracerRange * maxTracerRange;
        int distance = minecraft.options.getEffectiveRenderDistance();
        ChunkPos chunkPos = player.chunkPosition();
        int chunkX = chunkPos.x();
        int chunkZ = chunkPos.z();
        Vec3 playerPos = player.position();

        if (config.getEspConfigs().stream().anyMatch(ESPConfig::hasBlockEsp)) {
            for (int i = chunkX - distance; i <= chunkX + distance; i++) {
                for (int j = chunkZ - distance; j <= chunkZ + distance; j++) {
                    if (maxTracerRange != 0) {
                        double ccx = (i << 4) + 8;
                        double ccz = (j << 4) + 8;
                        // distance to the chunk center minus the chunk half diagonal (8 * sqrt(2) ~= 12)
                        double distanceToChunk = Math.sqrt((playerPos.x - ccx) * (playerPos.x - ccx) + (playerPos.z - ccz) * (playerPos.z - ccz)) - 12;

                        if (distanceToChunk > maxTracerRange) {
                            // ignore this chunk, too far
                            continue;
                        }
                    }

                    ChunkAccess chunk = level.getChunk(i, j, ChunkStatus.FULL, false);
                    if (chunk != null) {
                        chunk.getBlockEntitiesPos().forEach(((blockPos) -> {
                            if ((maxTracerRange != 0 && blockPos.distToCenterSqr(playerPos) > maxDistanceSquared)) {
                                return;
                            }

                            BlockEntity blockEntity = chunk.getBlockEntity(blockPos);

                            if (blockEntity == null) {
                                return;
                            }

                            BlockEntityType<?> type = blockEntity.getType();

                            config.getEspConfigs().stream().filter(esp -> esp.shouldTag(type)).forEach(esp -> {
                                AABB aabb = new AABB(blockPos);
                                renderEsp(aabb, esp.getColor(), esp.hasTracer(), tracerStart, lineWidth);
                            });
                        }));
                    }
                }
            }
        }

        level.entitiesForRendering().forEach(e -> {

            if ((maxTracerRange != 0 && e.distanceToSqr(player) > maxDistanceSquared) || player == e)
                return;

            boolean damage = !config.isDamageIndicatorDisabled() && e instanceof LivingEntity le && le.getLastDamageSource() != null;

            EntityType<?> type = e.getType();

            config.getEspConfigs().stream().filter(esp -> esp.shouldTag(type)).forEach(esp -> {
                double x = e.xo + (e.getX() - e.xo) * delta;
                double y = e.yo + (e.getY() - e.yo) * delta;
                double z = e.zo + (e.getZ() - e.zo) * delta;

                int color = damage ? 0xFFFF0000 : esp.getColor();

                AABB aabb = type.getSpawnAABB(x, y, z);

                renderEsp(aabb, color, esp.hasTracer(), tracerStart, lineWidth);
            });
        });
    }

    private static void renderEsp(AABB aabb, int color, boolean tracer, Vec3 tracerStart, float lineWidth) {
        GizmoProperties box = Gizmos.cuboid(aabb, GizmoStyle.stroke(color, lineWidth));
        box.setAlwaysOnTop();

        if (tracer) {
            GizmoProperties line = Gizmos.line(tracerStart, aabb.getCenter(), color, lineWidth);
            line.setAlwaysOnTop();
        }
    }

    /**
     * Save mod configs
     */
    public void saveConfigs() {
        config.save();
        modules();
    }

    @Override
    public void onInitializeClient() {
        log("Initialization");
        fullbrightColor = ColorSupplier.DEFAULT.getColor();
        loadConfigs();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "xray"));

        fullbrightKey = new KeyMapping("x13.mod.fullbright", InputConstants.KEY_H, category);
        KeyMappingHelper.registerKeyMapping(fullbrightKey);

        locationEnableKey = new KeyMapping("x13.mod.locationEnable", InputConstants.KEY_J, category);
        KeyMappingHelper.registerKeyMapping(locationEnableKey);

        configKey = new KeyMapping("x13.mod.config", InputConstants.KEY_N, category);
        KeyMappingHelper.registerKeyMapping(configKey);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), this);
        ClientTickEvents.END_CLIENT_TICK.register(this);
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(this);
    }
}
