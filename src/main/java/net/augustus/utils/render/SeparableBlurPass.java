package net.augustus.utils.render;

import net.augustus.utils.shader.ShaderProgram;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.shader.Framebuffer;

public class SeparableBlurPass implements BlurPass, MC {
   private final Framebuffer outputFramebuffer;
   private final Framebuffer intermediateFramebuffer;
   private final ShaderProgram blurShader;

   public void applyMaskedBlur(Framebuffer framebuffer, Framebuffer framebuffer2, int n) {
      if (this.blurShader != null) {
         this.intermediateFramebuffer.framebufferClear();
         float f = n;
         BlurPassDirection horizontal = BlurPassDirection.HORIZONTAL;
         this.renderDirectionalPass(f, this.intermediateFramebuffer, framebuffer, horizontal, framebuffer2, true);
         f = (float)n;
         BlurPassDirection vertical = BlurPassDirection.VERTICAL;
         this.renderDirectionalPass(f, framebuffer, this.intermediateFramebuffer, vertical, framebuffer2, false);
      }
   }

   public SeparableBlurPass(ShaderProgram shaderProgram) {
      super();
      this.outputFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, true);
      this.intermediateFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, true);
      this.blurShader = shaderProgram;
   }

   public Framebuffer applyBlurToFramebuffer(Framebuffer framebuffer, int n) {
      return this.outputFramebuffer;
   }

   public void renderDirectionalPass(float f, Framebuffer framebuffer, Framebuffer framebuffer2, BlurPassDirection blurPassDirection, Framebuffer framebuffer3, boolean flag) {
      framebuffer.bindFramebuffer(true);
      this.blurShader.bind();
      this.blurShader.setUniform1f("power", f);
      this.blurShader.bindTextureUniform("tex", framebuffer2);
      float f2 = blurPassDirection.x;
      float f3 = blurPassDirection.y;
      float f4 = f2;
      this.blurShader.setUniform2f("direction", f4, f3);
      f2 = (float)framebuffer.framebufferTextureWidth;
      float framebufferTextureHeight = framebuffer.framebufferTextureHeight;
      float f6 = f2;
      this.blurShader.setUniform2f("resolution", f6, framebufferTextureHeight);
      this.blurShader.bindTextureUniform("mask", framebuffer3);
      int n = flag ? 1 : 0;
      this.blurShader.setUniform1i("isFirstPass", n);
      float framebufferTextureWidth = framebuffer.framebufferTextureWidth;
      float f8 = framebuffer.framebufferTextureHeight;
      this.blurShader.drawQuad(0.0F, 0.0F, framebufferTextureWidth, f8);
      this.blurShader.unbind();
   }
}
