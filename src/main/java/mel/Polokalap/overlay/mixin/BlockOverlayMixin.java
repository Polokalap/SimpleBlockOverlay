package mel.Polokalap.overlay.mixin;

import mel.Polokalap.overlay.Main;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;
import org.joml.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)

public abstract class BlockOverlayMixin {

    @Inject(method = "drawBlockOutline", at = @At("HEAD"), cancellable = true)
    private void onDrawBlockOutline(MatrixStack matrices, VertexConsumer vertexConsumer, Entity entity, double cameraX, double cameraY, double cameraZ, BlockPos pos, BlockState state, int color, CallbackInfo ci) {

        if (!Main.CONFIG.enabled()) return;

        ci.cancel();

        Box box = state.getOutlineShape(entity.getWorld(), pos).getBoundingBox().offset(
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ
        );

        float shake;
        Random random = new Random();

        if (Main.CONFIG.shake()) shake = (random.nextFloat() / 50.0f) * (random.nextInt(2) == 1 ? -1 : 1);
        else shake = 0.0f;

        shake = shake * Main.CONFIG.shakeAmplifier();

        int multiply = random.nextInt(2) == 1 ? -1 : 1;

        //         box.minX + shake, box.minY + shake * multiply, box.minZ + shake,
        //         box.maxX + shake, box.maxY + shake * multiply, box.maxZ + shake,

        Box shakenBox = new Box(
                box.minX + shake, box.minY + shake * multiply, box.minZ + shake,
                box.maxX + shake, box.maxY + shake * multiply, box.maxZ + shake
        );

        drawBoxOutline(shakenBox, matrices.peek().getPositionMatrix(), vertexConsumer,
                Main.CONFIG.color().red(),
                Main.CONFIG.color().green(),
                Main.CONFIG.color().blue(),
                Main.CONFIG.color().alpha()
        );


    }

    private void drawBoxOutline(Box box, Matrix4f matrix, VertexConsumer vertexConsumer, float r, float g, float b, float a) {

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        drawLine(vertexConsumer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);

        drawLine(vertexConsumer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);

        drawLine(vertexConsumer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        drawLine(vertexConsumer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);

    }

    private void drawLine(VertexConsumer vertexConsumer, Matrix4f matrix,

                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float r, float g, float b, float a) {

        float nx = 0f, ny = 1f, nz = 0f;

        vertexConsumer.vertex(matrix, x1, y1, z1).color(r, g, b, a).normal(nx, ny, nz);
        vertexConsumer.vertex(matrix, x2, y2, z2).color(r, g, b, a).normal(nx, ny, nz);

    }

}
