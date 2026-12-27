package pl.dctag;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DcTagScreen extends Screen {
    public DcTagScreen() {
        super(Component.literal("Discord Tag"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 100;
        int top = height / 2 - 50;

        EditBox box = new EditBox(font, left, top, 200, 20, Component.literal("Nick"));
        box.setMaxLength(32);
        box.setValue(DcTagClient.nick);
        box.setResponder(value -> DcTagClient.nick = value);
        addRenderableWidget(box);

        addRenderableWidget(Button.builder(iconText(), button -> {
            DcTagClient.icon = (DcTagClient.icon + 1) % DcTagClient.ICON_NAMES.length;
            button.setMessage(iconText());
        }).bounds(left, top + 26, 200, 20).build());

        addRenderableWidget(Button.builder(enabledText(), button -> {
            DcTagClient.enabled = !DcTagClient.enabled;
            button.setMessage(enabledText());
        }).bounds(left, top + 52, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Zapisz"), button -> onClose())
                .bounds(left, top + 78, 200, 20).build());
    }

    private Component iconText() {
        return Component.literal("Ikonka: " + DcTagClient.ICON_NAMES[DcTagClient.icon]);
    }

    private Component enabledText() {
        return Component.literal(DcTagClient.enabled ? "Napis: WLACZONY" : "Napis: WYLACZONY");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, "Discord Tag", width / 2, height / 2 - 84, 0xFFFFFFFF);
        graphics.drawCenteredString(font, DcTagClient.line(), width / 2, height / 2 - 68, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        DcTagClient.save();
        super.onClose();
    }
}
