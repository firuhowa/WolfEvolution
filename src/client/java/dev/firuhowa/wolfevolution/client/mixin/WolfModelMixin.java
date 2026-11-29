
package dev.firuhowa.wolfevolution.client.mixin;

import dev.firuhowa.wolfevolution.client.AdultWolfModelAccess;
import dev.firuhowa.wolfevolution.client.WolfRenderStateAccess;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WolfModel.class)
public abstract class WolfModelMixin {

    @Shadow @Final protected ModelPart head;
    @Shadow @Final protected ModelPart body;
    @Shadow @Final protected ModelPart rightHindLeg;
    @Shadow @Final protected ModelPart leftHindLeg;
    @Shadow @Final protected ModelPart rightFrontLeg;
    @Shadow @Final protected ModelPart leftFrontLeg;
    @Shadow @Final protected ModelPart tail;

    @Unique
    private float wolfevolution$sleepAnimationTime;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void wolfevolution$applySleepingPose(
            WolfRenderState state,
            CallbackInfo info
    ) {
        WolfRenderStateAccess sleepState =
                (WolfRenderStateAccess) state;

        if (!sleepState.wolfevolution$isSleeping()) {
            wolfevolution$sleepAnimationTime = 0.0F;
            return;
        }

        if (!((Object) this instanceof AdultWolfModel)) {
            return;
        }

        AdultWolfModel adultModel = (AdultWolfModel) (Object) this;

        AdultWolfModelAccess adult =
                (AdultWolfModelAccess) (Object) this;

        ModelPart root = adultModel.root();
        ModelPart upperBody = adult.wolfevolution$getUpperBody();
        ModelPart realHead = adult.wolfevolution$getRealHead();
        ModelPart realTail = adult.wolfevolution$getRealTail();

        wolfevolution$sleepAnimationTime += 0.05F;

        float progress =
                (wolfevolution$sleepAnimationTime - 5.0F) / 5.0F;

        progress = Math.max(0.0F, Math.min(1.0F, progress));

        progress = progress * progress * (3.0F - 2.0F * progress);

        float breathing = (float) Math.sin(
                wolfevolution$sleepAnimationTime
        );

        float breathingAmount = breathing * 0.025F;

        int pose = sleepState.wolfevolution$getSleepPose();

        if (pose == 1) {
            // =================================
            // 姿勢A：横向きで丸くなって眠る
            // =================================

            body.y += 1.5F + breathingAmount;
            upperBody.y += 1.5F + breathingAmount;

            body.zRot = -0.08F;
            upperBody.zRot = -0.08F;

            rightFrontLeg.xRot = -0.65F * progress;
            leftFrontLeg.xRot = -0.45F * progress;

            rightFrontLeg.zRot = 0.28F * progress;
            leftFrontLeg.zRot = -0.28F * progress;

            rightHindLeg.xRot = -0.35F * progress;
            leftHindLeg.xRot = -0.60F * progress;

            rightHindLeg.zRot = 0.40F * progress;
            leftHindLeg.zRot = -0.45F * progress;

            head.y += 1.0F;
            head.z -= 0.5F;
            head.xRot = 0.30F;

            realHead.xRot = 0.12F;

            tail.xRot = 0.45F;
            tail.zRot = 0.15F * progress;

            realTail.zRot = 0.18F * progress;

            float tailMovement =
                    (float) Math.sin(
                            wolfevolution$sleepAnimationTime * 0.2F
                    ) * 0.025F;

            realTail.yRot += tailMovement * progress;

            upperBody.y += breathingAmount;

            root.zRot = (float) (Math.PI / 2.0D) * progress;
            root.y += 20.0F * progress;

        } else {
            // =================================
            // 姿勢B：お腹を下につけて眠る
            // =================================

            body.y += 1.5F + breathingAmount;
            upperBody.y += 1.5F + breathingAmount;

            body.zRot = 0.0F;
            upperBody.zRot = 0.0F;

            // 前脚を胸の下へ折りたたむ
            rightFrontLeg.xRot = -1.05F * progress;
            leftFrontLeg.xRot = -1.05F * progress;

            rightFrontLeg.zRot = 0.12F * progress;
            leftFrontLeg.zRot = -0.12F * progress;

            // 後ろ脚を体の横に自然にたたむ
            rightHindLeg.xRot = 0.35F * progress;
            leftHindLeg.xRot = 0.35F * progress;

            rightHindLeg.zRot = 0.18F * progress;
            leftHindLeg.zRot = -0.18F * progress;

            // 頭を少し下げる
            head.y += 0.8F;
            head.z -= 0.4F;
            head.xRot = 0.20F;

            realHead.xRot = 0.10F;

            // しっぽを自然に後ろへ伸ばす
            tail.xRot = 0.25F;
            tail.zRot = 0.0F;

            realTail.xRot = 0.15F;
            realTail.zRot = 0.0F;

            float tailMovement =
                    (float) Math.sin(
                            wolfevolution$sleepAnimationTime * 0.2F
                    ) * 0.015F;

            realTail.yRot += tailMovement * progress;

            upperBody.y += breathingAmount;

            // うつ伏せなので胴体は横に倒さない
            root.zRot = 0.0F;
        }
    }
}
