package mel.Polokalap.overlay.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import mel.Polokalap.overlay.Main;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;
import org.joml.Random;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalDouble;

@Mixin(WorldRenderer.class)

public abstract class BlockOverlayMixin {

    @Inject(method = "drawBlockOutline", at = @At("HEAD"), cancellable = true)
    private void onDrawBlockOutline(MatrixStack matrices, VertexConsumer vertexConsumer, Entity entity, double camX, double camY, double camZ, BlockPos blockPos, BlockState state, CallbackInfo ci) {

        if (!Main.CONFIG.enabled()) return;

        ci.cancel();

        Box box = state.getOutlineShape(entity.getWorld(), blockPos).getBoundingBox().offset(
                blockPos.getX() - camX,
                blockPos.getY() - camY,
                blockPos.getZ() - camZ
        );

        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float shake;
        Random random = new Random();

        if (Main.CONFIG.shake()) shake = (random.nextFloat() / 50.0f) * (random.nextInt(2) == 1 ? -1 : 1);
        else shake = 0.0f;

        shake = shake * Main.CONFIG.shakeAmplifier();

        int multiply = random.nextInt(2) == 1 ? -1 : 1;

        WorldRenderer.drawBox(
                matrices,
                vertexConsumer,
                box.minX + shake, box.minY + shake * multiply, box.minZ + shake,
                box.maxX + shake, box.maxY + shake * multiply, box.maxZ + shake,
                Main.CONFIG.color().red(), Main.CONFIG.color().green(), Main.CONFIG.color().blue(), Main.CONFIG.color().alpha()
        );

    }

}
