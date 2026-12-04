package net.clot.vientelex;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public class VietnameseIMEClient {

    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "key.vientelex.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F8,
            "key.categories.vientelex"
    );

    public static boolean shouldHideBadge(Screen screen) {
        return screen instanceof TitleScreen
                || screen instanceof PauseScreen
                || screen instanceof RealmsNotificationsScreen
                || screen instanceof LevelLoadingScreen
                || screen instanceof ReceivingLevelScreen
                || screen instanceof ProgressScreen
                || screen instanceof ConnectScreen
                || screen instanceof GenericWaitingScreen
                || screen instanceof DisconnectedScreen;
    }

    public static void toggleAndNotify(Minecraft mc, boolean playSound) {
        boolean enabled = VietnameseIME.toggle();
        if (mc != null) {
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        Component.translatable(enabled ? "message.vientelex.enabled" : "message.vientelex.disabled"),
                        true
                );
            }
            if (playSound && mc.getSoundManager() != null) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
        }
    }
}
