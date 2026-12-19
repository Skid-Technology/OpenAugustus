package net.augustus.modules.modes.killaura.unoise3;

import net.augustus.settings.NoiseLayerBuilder;
import net.augustus.settings.NoiseLayerSetting;
import net.augustus.settings.VarianceNoiseSetting;
import net.augustus.utils.rotation.HitboxAngleUtil;
import net.augustus.settings.SettingGroup;

public class UNoise3NoiseAimMode extends UNoise3AimMode {
   private VarianceNoiseSetting noise;

   @Override
   public double computeTargetAngle(UNoise3AimContext uNoise3AimContext) {
      double d3 = this.noise.sampleWithVariance(0.5, 0.5);
      return HitboxAngleUtil.lerpRange(this.getEffectiveAngleBounds(uNoise3AimContext, true), d3);
   }

   public UNoise3NoiseAimMode(UNoise3SettingContext uNoise3SettingContext2, boolean flag) {
      super(uNoise3SettingContext2, "Noise", UNoise3AimConstraintType.SURFACE_LIMITER, true, flag);
      SettingGroup settingsGroup2 = this.getSettingsGroup();
      this.noise = new VarianceNoiseSetting(uNoise3SettingContext2.withParentGroup(settingsGroup2), true).named("Noise");
      this.noise.addLayer(this.noise.newLayerBuilder().withDynamicIntervals(true).build());
      this.noise.withVariance(100.0, 1.0, 100.0);
   }

   @Override
   public void stepNoise() {
      this.noise.stepLayers();
   }
}
