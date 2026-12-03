package com.mapacheteam.globosextra.client;

import com.mapacheteam.globosextra.entity.GloboEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Dibuja el globo atado por su base a la punta del pilar: inclinado hacia donde mira la entidad (como en la captura),
 * crece desde la punta y gira en un 8 (infinito) suave y continuo alrededor de esa inclinación.
 */
public class GloboRenderer extends GeoEntityRenderer<GloboEntity> {
    /** Inclinación fija del globo (grados). */
    private static final float LEAN = 42f;

    public GloboRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new SimpleModel<>("globo"));
    }

    @Override
    public void render(GloboEntity g, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        float t = (g.tickCount + pt) * 0.05f;               // ~6 s por vuelta del 8
        float size = Mth.lerp(pt, g.renderSizeO, g.renderSize);
        ps.pushPose();
        ps.translate(0, Mth.sin(t * 1.3f) * 0.02f, 0);
        ps.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, g.leanYawO, g.leanYaw))); // se inclina lejos de la silla
        ps.mulPose(Axis.XP.rotationDegrees(LEAN));                    // inclinación base
        ps.mulPose(Axis.XP.rotationDegrees(Mth.sin(t) * 7f));         // el 8: un eje a frecuencia simple...
        ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 2f) * 5f));    // ...y el otro al doble
        ps.scale(size, size, size);
        super.render(g, yaw, pt, ps, buf, light);
        ps.popPose();
    }
}
