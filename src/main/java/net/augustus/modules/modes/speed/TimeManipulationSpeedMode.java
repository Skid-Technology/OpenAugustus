package net.augustus.modules.modes.speed;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventTimer;
import net.augustus.modules.movement.Speed;

public class TimeManipulationSpeedMode extends SpeedMode {
   public TimeManipulationSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      if (!ClientManagers.moduleManager.timeManipulation.isToggled()) {
         this.speed.sendChatMessage("Please activate module Timemanipulation");
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onTimer(EventTimer event) {
      event.setTimerSpeed(Math.max(0.1F, (float)ClientManagers.moduleManager.speed.timeManipulationTimer.getValue()));
      event.setExtraTicks((int)ClientManagers.moduleManager.speed.timeManipulationTPTicks.getValue());
   }
}
