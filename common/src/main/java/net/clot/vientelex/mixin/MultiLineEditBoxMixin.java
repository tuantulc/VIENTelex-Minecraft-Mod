package net.clot.vientelex.mixin;

import net.clot.vientelex.VietnameseIME;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiLineEditBox.class)
public abstract class MultiLineEditBoxMixin {

    @Shadow @Final private MultilineTextField textField;

    private static boolean isAllowedChatCharacter(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void onCharTyped(char codePoint, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        MultiLineEditBox self = (MultiLineEditBox) (Object) this;
        if (!self.visible || !self.isFocused() || !isAllowedChatCharacter(codePoint)) {
            return;
        }
        if (this.textField.hasSelection()) {
            return;
        }

        VietnameseIME.ProcessResult result = VietnameseIME.processInput(this.textField.value(), this.textField.cursor(), codePoint);
        if (result != null) {
            this.textField.setValue(result.newText);
            this.textField.setSelecting(false);
            this.textField.seekCursor(Whence.ABSOLUTE, result.newCursor);
            cir.setReturnValue(true);
        }
    }
}
