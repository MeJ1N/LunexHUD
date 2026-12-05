package dev.lunex.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class LunexMenuScreen extends Screen {

    private String status = "";
    private int top;

    public LunexMenuScreen() {
        super(Text.literal("Lunex Visuals"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        top = this.height / 2 - 105;
        int y = top;

        // aspect ratio buttons
        int bw = 60;
        int gap = 6;
        int startX = cx - (bw * 3 + gap * 2) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("4:3"), b -> setRatio(4, 3))
                .dimensions(startX, y + 18, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("16:9"), b -> setRatio(16, 9))
                .dimensions(startX + bw + gap, y + 18, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("16:5"), b -> setRatio(16, 5))
                .dimensions(startX + (bw + gap) * 2, y + 18, bw, 20).build());

        int ty = y + 50;
        toggle(cx, ty,       "Панель",          () -> LunexSettings.showPanel,   v -> LunexSettings.showPanel = v);
        toggle(cx, ty + 24,  "Список эффектов", () -> LunexSettings.showEffects, v -> LunexSettings.showEffects = v);
        toggle(cx, ty + 48,  "Target ESP",      () -> LunexSettings.targetEsp,   v -> LunexSettings.targetEsp = v);
        toggle(cx, ty + 72,  "Fullbright",      () -> LunexSettings.fullbright,  v -> LunexSettings.fullbright = v);
        toggle(cx, ty + 96,  "No Fire",         () -> LunexSettings.noFire,      v -> LunexSettings.noFire = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(cx - 93, ty + 130, 186, 20).build());
    }

    private void toggle(int cx, int y, String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(cx - 93, y, 186, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ВКЛ" : "ВЫКЛ"));
    }

    private void setRatio(int rw, int rh) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Window window = mc.getWindow();
        if (window.isFullscreen()) {
            status = "Выйди из полноэкранного режима (F11)";
            return;
        }
        int h = window.getHeight();
        int w = Math.round(h * rw / (float) rh);
        GLFWVidMode mode = GLFW.glfwGetVideoMode(GLFW.glfwGetPrimaryMonitor());
        if (mode != null && w > mode.width()) {
            w = mode.width();
            h = Math.round(w * rh / (float) rw);
        }
        GLFW.glfwSetWindowSize(window.getHandle(), w, h);
        status = "Окно: " + w + "x" + h + " (" + rw + ":" + rh + ")";
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = this.width / 2;
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Lunex Visuals"), cx, top - 14, 0xFFA58BFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Соотношение сторон"), cx, top + 6, 0xFFFFFFFF);
        if (!status.isEmpty()) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status), cx, top + 50 + 130 + 26, 0xFFB0B0B0);
        }
    }
}
