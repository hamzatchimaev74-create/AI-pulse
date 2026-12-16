package com.example.flyvisual;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class FlyVisualMod implements ClientModInitializer {
    public static KeyBinding openGuiKey;
    public static KeyBinding zoomKey;
    public static KeyBinding freeLookKey;

    public static final List<Long> leftClicks = new ArrayList<>();
    public static final List<Long> rightClicks = new ArrayList<>();
    private static final Set<Integer> pressedKeys = new HashSet<>();
    private static boolean prevLmb = false, prevRmb = false;
    private static Integer savedFov = null;

    public static boolean isFreeLooking = false;
    public static float freeLookYaw = 0f, freeLookPitch = 0f;
    public static final long sessionStartTime = System.currentTimeMillis();
    public static int killsCount = 0;
    private static LivingEntity lastTarget = null;
    private static long lastAutoGG = 0;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("flyvisual", "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.flyvisual.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.flyvisual.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
        freeLookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.flyvisual.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, cat));

        ClientSendMessageEvents.ALLOW_CHAT.register(msg -> !CommandManager.handleChat(msg));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (ModuleManager.isEnabled("AutoGG") && System.currentTimeMillis() - lastAutoGG > 5000) {
                String text = message.getString().toLowerCase();
                if (text.contains("победил") || text.contains("victory") || text.contains("winner")) {
                    lastAutoGG = System.currentTimeMillis();
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler().sendChatMessage("gg");
                    }
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                if (entity instanceof LivingEntity living) lastTarget = living;

                if (ModuleManager.isEnabled("HitParticles")) {
                    for (int i = 0; i != 12; i++) {
                        world.addParticleClient(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getHeight() / 2.0, entity.getZ(),
                                (Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4);
                    }
                }
                if (ModuleManager.isEnabled("CritParticles")) {
                    for (int i = 0; i != 10; i++) {
                        world.addParticleClient(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getHeight() / 2.0, entity.getZ(),
                                (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                    }
                }
                if (ModuleManager.isEnabled("HitSound")) {
                    player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.3f);
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            if (client.player == null) return;

            if (client.currentScreen == null) {
                long win = client.getWindow().getHandle();
                for (VisualModule mod : ModuleManager.getAll()) {
                    int code = mod.getKeyCode();
                    if (code != GLFW.GLFW_KEY_UNKNOWN) {
                        boolean down = GLFW.glfwGetKey(win, code) == GLFW.GLFW_PRESS;
                        if (down && !pressedKeys.contains(code)) {
                            mod.toggle();
                            pressedKeys.add(code);
                        } else if (!down) {
                            pressedKeys.remove(code);
                        }
                    }
                }
            }

                        if (lastTarget != null && lastTarget.isDead()) {
                killsCount++;
                if (ModuleManager.isEnabled("KillSound")) {
                    client.player.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.2f);
                }
                if (ModuleManager.isEnabled("KillLightning") && client.world != null) {
                    double kx = lastTarget.getX();
                    double ky = lastTarget.getY();
                    double kz = lastTarget.getZ();

                    WorldRenderer3D.addKillEffect(new net.minecraft.util.math.Vec3d(kx, ky, kz));

                    for (int i = 0; i != 35; i++) {
                        double angle = Math.random() * Math.PI * 2;
                        double speed = 0.1 + Math.random() * 0.25;
                        client.world.addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, kx, ky + 1.0, kz,
                                Math.cos(angle) * speed, 0.15 + Math.random() * 0.35, Math.sin(angle) * speed);
                        client.world.addParticleClient(ParticleTypes.END_ROD, kx, ky + 0.8, kz,
                                (Math.random() - 0.5) * 0.4, Math.random() * 0.5, (Math.random() - 0.5) * 0.4);
                    }
                }
                lastTarget = null;
            }


            if (ModuleManager.isEnabled("NoNausea")) client.player.removeStatusEffect(StatusEffects.NAUSEA);
            if (ModuleManager.isEnabled("NoPortal")) client.player.nauseaIntensity = 0.0f;
            if (ModuleManager.isEnabled("NoBlindness")) client.player.removeStatusEffect(StatusEffects.BLINDNESS);
            if (ModuleManager.isEnabled("NoDarkness")) client.player.removeStatusEffect(StatusEffects.DARKNESS);

            if (ModuleManager.isEnabled("AutoSprint") && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
                client.player.setSprinting(true);
            }

                       if (ModuleManager.isEnabled("FullBright")) {
                client.player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            }


            if (ModuleManager.isEnabled("FreeLook") && freeLookKey.isPressed() && client.currentScreen == null) {
                if (!isFreeLooking) {
                    isFreeLooking = true;
                    freeLookYaw = client.player.getYaw();
                    freeLookPitch = client.player.getPitch();
                }
            } else {
                isFreeLooking = false;
            }

           int baseFov = ModuleManager.isEnabled("CustomFOV") ? 105 : (savedFov != null ? savedFov : client.options.getFov().getValue());
            if (savedFov == null) savedFov = client.options.getFov().getValue();

            double targetFov = (ModuleManager.isEnabled("Zoom") && zoomKey.isPressed()) ? 25.0 : baseFov;
            if (ModuleManager.isEnabled("SmoothZoom")) {
                currentFov += (targetFov - currentFov) * 0.25;
            } else {
                currentFov = targetFov;
            }

            if (Math.abs(currentFov - baseFov) > 0.2 || (ModuleManager.isEnabled("Zoom") && zoomKey.isPressed()) || ModuleManager.isEnabled("CustomFOV")) {
                client.options.getFov().setValue((int) Math.round(currentFov));
            } else if (savedFov != null) {
                client.options.getFov().setValue(savedFov);
                savedFov = null;
            }

            if (ModuleManager.isEnabled("AutoRespawn") && client.currentScreen instanceof DeathScreen) {
                client.player.requestRespawn();
                client.setScreen(null);
            }

            long now = System.currentTimeMillis();
            boolean lmb = client.options.attackKey.isPressed();
            boolean rmb = client.options.useKey.isPressed();
            if (lmb && !prevLmb) leftClicks.add(now);
            if (rmb && !prevRmb) rightClicks.add(now);
            prevLmb = lmb; prevRmb = rmb;
            leftClicks.removeIf(t -> now - t > 1000);
            rightClicks.removeIf(t -> now - t > 1000);

            WorldRenderer3D.onTick(client);
        });

       HudElementRegistry.addLast(Identifier.of("flyvisual", "hud"), (drawContext, tickCounter) -> HudRenderer.render(drawContext));
       WorldRenderEvents.END_MAIN.register(WorldRenderer3D::render);

    }
}
