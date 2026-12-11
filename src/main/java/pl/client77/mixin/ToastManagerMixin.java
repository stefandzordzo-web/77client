package pl.client77.mixin;

import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.client77.module.impl.ErrorKiller;

@Mixin(ToastManager.class)
public class ToastManagerMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void client77$filterToast(Toast toast, CallbackInfo ci) {
        if (ErrorKiller.INSTANCE.shouldBlockToast(toast)) {
            ci.cancel();
        }
    }
}
