package net.augustus.modules.modes.killaura.unoise3;

import net.augustus.settings.IntervalNoiseSetting;
import net.augustus.settings.NoiseLayerSetting;
import net.augustus.settings.VarianceNoiseSetting;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.rotation.HitboxAngleUtil;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class UNoise3CircleAimMode extends UNoise3AimMode {
   private double currentPhaseRadians;
   public IntervalNoiseSetting radius;
   public IntervalNoiseSetting angleChange;
   public VarianceNoiseSetting center;
   private static long SHARED_SEED = ThreadLocalRandom.current().nextLong();
   private static ArrayList<UNoise3CircleAimMode> INSTANCES = new ArrayList<>();

   public static void clearInstances() {
      INSTANCES.clear();
   }

   @Override
   public void stepNoise() {
      this.radius.stepLayers();
      this.angleChange.stepLayers();
      this.center.stepLayers();
      double d = this.angleChange.sample() / 180.0 * 3.141592653589793;
      this.currentPhaseRadians += d;
   }

   public UNoise3CircleAimMode(UNoise3SettingContext uNoise3SettingContext2, boolean flag) {
      super(uNoise3SettingContext2, "Circle", UNoise3AimConstraintType.SURFACE_LIMITER, true, flag);
      INSTANCES.add(this);
      this.radius = new IntervalNoiseSetting(uNoise3SettingContext2.getModule(), this.getSettingsGroup().getName() + "_radius", this.getSettingsGroup(), false).named("Radius");
      this.radius.withInterval(0.01, 0.5, 0.15, 0.4, (byte)2);
      this.radius.addDefaultLayer();
      this.angleChange = new IntervalNoiseSetting(uNoise3SettingContext2.getModule(), this.getSettingsGroup().getName() + "_angleChange", this.getSettingsGroup(), false).named("Angle rate of change");
      this.angleChange.withInterval(0.01, 180.0, 0.2, 0.4, (byte)2);
      this.angleChange.addDefaultLayer();
      this.center = new VarianceNoiseSetting(uNoise3SettingContext2.getModule(), this.getSettingsGroup().getName() + "_center", this.getSettingsGroup(), false).named("Center");
      this.center.withVariance(0.0, 0.0, 100.0);
      this.center.addDefaultLayer();
      Random rand = new Random(SHARED_SEED);

      for (NoiseLayerSetting noiseLayerSetting : this.radius.getLayers()) {
         noiseLayerSetting.setPhaseOffset(rand.nextFloat() * 200.0F - 100.0F);
      }

      for (NoiseLayerSetting noiseLayerSetting2 : this.angleChange.getLayers()) {
         noiseLayerSetting2.setPhaseOffset(rand.nextFloat() * 200.0F - 100.0F);
      }

      for (NoiseLayerSetting noiseLayerSetting3 : this.center.getLayers()) {
         noiseLayerSetting3.setPhaseOffset(rand.nextFloat() * 200.0F - 100.0F);
      }
   }

   public static void randomizeAllPhases() {
      float f = (float)ThreadLocalRandom.current().nextDouble(-5.0, 5.0);
      float f2 = (float)ThreadLocalRandom.current().nextDouble(-3.141592653589793, 3.141592653589793);

      for (UNoise3CircleAimMode uNoise3CircleAimMode : INSTANCES) {
         uNoise3CircleAimMode.radius.setPhasePosition(f);
         uNoise3CircleAimMode.angleChange.setPhasePosition(f);
         uNoise3CircleAimMode.center.setPhasePosition(f);
         uNoise3CircleAimMode.currentPhaseRadians = (double)f2;
      }
   }

   @Override
   public double computeTargetAngle(UNoise3AimContext uNoise3AimContext) {
      double d = this.radius.sample();
      double d4 = this.center.sampleWithVariance(0.0, 0.5);
      if (uNoise3AimContext.vertical) {
         return HitboxAngleUtil.lerpRange(this.getEffectiveAngleBounds(uNoise3AimContext, true), MathStatisticsUtil.lerp(0.5 - d, 0.5 + d, Math.sin(this.currentPhaseRadians) * 0.5 + 0.5) - d4);
      }

      return HitboxAngleUtil.lerpRange(this.getEffectiveAngleBounds(uNoise3AimContext, true), MathStatisticsUtil.lerp(0.5 - d, 0.5 + d, Math.cos(this.currentPhaseRadians) * 0.5 + 0.5) - d4);
   }
}
