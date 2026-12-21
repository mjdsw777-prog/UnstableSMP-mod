package dev.teowok0k.unstablesmp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ControlCenterScreen extends Screen {
    private static final int PURPLE = 0xFFB66CFF;
    private static final int MUTED = 0xFFB8AFC5;

    public ControlCenterScreen() {
        super(Text.literal("UNSTABLE SMP // CONTROL CENTER"));
    }

    private void command(String value) {
        if (client != null && client.player != null) {
            client.player.networkHandler.sendChatCommand(value);
        }
    }

    private void addAction(String label, String command, int x, int y, int width) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> command(command))
                .dimensions(x, y, width, 22).build());
    }

    @Override
    protected void init() {
        int gap = 8;
        int colWidth = Math.min(172, (width - 48) / 2);
        int left = width / 2 - colWidth - gap / 2;
        int right = width / 2 + gap / 2;
        int y = Math.max(72, height / 2 - 104);

        addAction("SPAWN", "usmp tp spawn", left, y, colWidth);
        addAction("CINDERCREST", "usmp tp cindercrest", right, y, colWidth);
        addAction("SCANDAL", "usmp tp scandal", left, y + 28, colWidth);
        addAction("END BASE", "usmp tp endbase", right, y + 28, colWidth);
        addAction("ORBITAL STATION", "usmp tp orbital", left, y + 56, colWidth);
        addAction("GIVE ORBITAL TOKEN", "usmp orbital", right, y + 56, colWidth);
        addAction("SPAWN VEXBOT", "usmp botspawn", left, y + 84, colWidth);
        addAction("RANDOM BOTS: ON", "usmp bots on", right, y + 84, colWidth);
        addAction("RANDOM BOTS: OFF", "usmp bots off", left, y + 112, colWidth);
        addAction("BOT LIST", "usmp bots list", right, y + 112, colWidth);
        addAction("BUILD ARCHIVE", "usmp archive", left, y + 140, colWidth);
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), button -> {
            if (client != null) client.setScreen(null);
        }).dimensions(right, y + 140, colWidth, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(0, 0, width, height, 0xB8080710);
        int panelW = Math.min(410, width - 24);
        int panelH = Math.min(300, height - 24);
        int x = (width - panelW) / 2;
        int y = (height - panelH) / 2;
        context.fill(x, y, x + panelW, y + panelH, 0xEE151020);
        context.fill(x, y, x + panelW, y + 2, PURPLE);
        context.drawCenteredTextWithShadow(textRenderer, "UNSTABLE SMP", width / 2, 18, PURPLE);
        context.drawCenteredTextWithShadow(textRenderer, "WORLD CONTROL // F9", width / 2, 32, MUTED);
        context.drawCenteredTextWithShadow(textRenderer, "Teleport • Orbitals • VexBot • Build Archive", width / 2, 47, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Admin commands require permission level 2.", width / 2, height - 16, MUTED);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
