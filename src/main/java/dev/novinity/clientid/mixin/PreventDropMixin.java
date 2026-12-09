package dev.novinity.clientid.mixin;

import dev.novinity.clientid.ClientID;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class PreventDropMixin {
    @Inject(method = "drop(Z)V",
            at = @At("HEAD"),
            cancellable = true)
    private void dropItem(boolean all, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer)(Object)this;
        if (!ClientID.accepted.contains(self)) {
            ci.cancel();
        }
    }
}
