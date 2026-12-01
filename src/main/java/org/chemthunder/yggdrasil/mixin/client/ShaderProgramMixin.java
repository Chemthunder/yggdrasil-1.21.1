package org.chemthunder.yggdrasil.mixin.client;

import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourceFactory;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.util.interfaces.YggUniformsAccessor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * @author AcoYT
 */
@Mixin(ShaderProgram.class)
public abstract class ShaderProgramMixin implements YggUniformsAccessor {
    @Shadow public abstract @Nullable GlUniform getUniform(String name);

    @Unique private GlUniform yggdrasil$worldBoxPosition;
    @Unique private GlUniform yggdrasil$worldBoxRadius;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void yggdrasil$storeUniforms(ResourceFactory factory, String name, VertexFormat format, CallbackInfo ci) {
        yggdrasil$worldBoxPosition = this.getUniform("WorldBoxPosition");
        yggdrasil$worldBoxRadius = this.getUniform("WorldBoxRadius");
    }

    @Inject(
            method = "initializeUniforms",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setupShaderLights(Lnet/minecraft/client/gl/ShaderProgram;)V"
            )
    )
    private void yggdrasil$initCustomUniforms(VertexFormat.DrawMode drawMode, Matrix4f viewMatrix, Matrix4f projectionMatrix, Window window, CallbackInfo ci) {
        //if (yggdrasil$worldBoxPosition != null) {
        //    yggdrasil$worldBoxPosition.set(YggdrasilClient.getBoxPos());
        //}

        if (yggdrasil$worldBoxRadius != null) {
            yggdrasil$worldBoxRadius.set(YggdrasilClient.getBoxRadius());
        }
    }

    @Override
    public GlUniform yggdrasil$getWorldBoxPosition() {
        return yggdrasil$worldBoxPosition;
    }

    @Override
    public GlUniform yggdrasil$getWorldBoxRadius() {
        return yggdrasil$worldBoxRadius;
    }
}
