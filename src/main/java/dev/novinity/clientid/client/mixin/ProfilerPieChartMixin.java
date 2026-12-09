package dev.novinity.clientid.client.mixin;

import dev.novinity.clientid.client.ClientIDClient;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.util.profiling.ProfileResults;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ProfilerPieChart.class)
public class ProfilerPieChartMixin {
    @Inject(method = "setPieChartResults", at = @At("HEAD"), cancellable = true)
    private void onSetPieChartResults(ProfileResults results, CallbackInfo ci) {
        if (ClientIDClient.pieChartDisabled) ci.cancel();
    }
}
