package net.clot.vientelex.mixin;

import net.clot.vientelex.VietnameseIME;
import net.minecraft.client.gui.font.TextFieldHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Mixin(TextFieldHelper.class)
public abstract class TextFieldHelperMixin {

    @Shadow @Final private Supplier<String> getMessageFn;
    @Shadow @Final private Consumer<String> setMessageFn;
    @Shadow @Final private Predicate<String> stringValidator;
    @Shadow private int cursorPos;
    @Shadow private int selectionPos;

    private static boolean isAllowedChatCharacter(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void onCharTyped(char codePoint, CallbackInfoReturnable<Boolean> cir) {
        if (!isAllowedChatCharacter(codePoint)) {
            return;
        }
        if (this.handleTelexChar(codePoint)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "insertText(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void onInsertText(String text, CallbackInfo ci) {
        if (text == null || text.length() != 1) {
            return;
        }
        char codePoint = text.charAt(0);
        if (!isAllowedChatCharacter(codePoint)) {
            return;
        }
        if (this.handleTelexChar(codePoint)) {
            ci.cancel();
        }
    }

    private boolean handleTelexChar(char codePoint) {
        if (this.cursorPos != this.selectionPos) {
            return false;
        }
        String currentText = this.getMessageFn.get();
        if (currentText == null) {
            return false;
        }
        VietnameseIME.ProcessResult result = VietnameseIME.processInput(currentText, this.cursorPos, codePoint);
        if (result != null) {
            if (this.stringValidator.test(result.newText)) {
                this.setMessageFn.accept(result.newText);
                this.cursorPos = result.newCursor;
                this.selectionPos = result.newCursor;
            }
            return true;
        }
        return false;
    }
}
