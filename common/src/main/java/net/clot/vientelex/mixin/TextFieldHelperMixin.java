package net.clot.vientelex.mixin;

import net.clot.vientelex.VietnameseIME;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.util.StringUtil;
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

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void onCharTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!event.isAllowedChatCharacter()) {
            return;
        }
        if (this.handleTelexChar((char) event.codepoint())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "insertText(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void onInsertText(String text, CallbackInfo ci) {
        if (text == null || text.length() != 1) {
            return;
        }
        char codePoint = text.charAt(0);
        if (!StringUtil.isAllowedChatCharacter(codePoint)) {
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
