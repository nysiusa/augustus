package net.augustus.events;

public class EventMove extends Event {
   private float yaw;
   private float friction;
   public float forward = 0.0F;
   public float strafe = 0.0F;
   public boolean PRE;
   private double x;
   private double y;
   private double z;
   private boolean jump;
   private boolean sneak;
   private double sneakSlowDownMultiplier;

   public EventMove(float rotationYaw, float friction, float forward, float strafe, boolean b) {
   }

   public boolean isPre() {
      return this.PRE;
   }

   public boolean isPost() {
      return !this.PRE;
   }

   public EventMove(float yaw, float friction) {
      this.yaw = yaw;
      this.friction = friction;
   }

   public EventMove(boolean PRE) {
      this.PRE = PRE;
   }

   public float getForward() {
      return this.forward;
   }

   public float getStrafe() {
      return this.strafe;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }

   public boolean isJump() {
      return this.jump;
   }

   public boolean isSneak() {
      return this.sneak;
   }

   public double getSneakSlowDownMultiplier() {
      return this.sneakSlowDownMultiplier;
   }

   public void setForward(float forward) {
      this.forward = forward;
   }

   public void setStrafe(float strafe) {
      this.strafe = strafe;
   }

   public void setPRE(boolean PRE) {
      this.PRE = PRE;
   }

   public void setX(double x) {
      this.x = x;
   }

   public void setY(double y) {
      this.y = y;
   }

   public void setZ(double z) {
      this.z = z;
   }

   public void setJump(boolean jump) {
      this.jump = jump;
   }

   public void setSneak(boolean sneak) {
      this.sneak = sneak;
   }

   public void setSneakSlowDownMultiplier(double sneakSlowDownMultiplier) {
      this.sneakSlowDownMultiplier = sneakSlowDownMultiplier;
   }

   public EventMove(float yaw, float friction, float forward, float strafe, boolean PRE, double x, double y, double z, boolean jump, boolean sneak, double sneakSlowDownMultiplier) {
      this.yaw = yaw;
      this.friction = friction;
      this.forward = forward;
      this.strafe = strafe;
      this.PRE = PRE;
      this.x = x;
      this.y = y;
      this.z = z;
      this.jump = jump;
      this.sneak = sneak;
      this.sneakSlowDownMultiplier = sneakSlowDownMultiplier;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   public float getYaw() {
      return this.yaw;
   }

   public void setFriction(float friction) {
      this.friction = friction;
   }

   public float getFriction() {
      return this.friction;
   }
}
