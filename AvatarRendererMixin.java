package pl.dctag.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.dctag.DcTagClient;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void dctag$addTag(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!DcTagClient.enabled || avatar != client.player || client.options.hideGui || avatar.isInvisible()) return;

        Component name = avatar.getDisplayName();
        if (state.scoreText == null) {
            // dolna linijka: nick z MC, gorna: Discord
            state.scoreText = name;
            state.nameTag = DcTagClient.line();
        } else {
            // serwer juz ma cos pod nickiem: wszystko w jednej linijce
            state.nameTag = Component.empty().append(DcTagClient.line()).append(" | ").append(name);
        }
        state.nameTagAttachment = avatar.getAttachments()
                .getNullable(EntityAttachment.NAME_TAG, 0, avatar.getYRot(partialTick));
    }
}
