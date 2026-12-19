package dev.infinity.client;

import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Infinity Client bosh menyusi.
 *
 * Ko'rinish (glass dizayn) to'liq shu yerda chiziladi. Bosish (click) uchun ko'rinmas
 * oddiy Minecraft tugmalari ishlatiladi, shuning uchun bosish mantig'i ishonchli.
 */
public class InfinityTitleScreen extends Screen {

    // ====== SHU YERDA O'ZGARTIRING ======
    private static final String DISCORD_URL = "";   // masalan "https://discord.gg/xxxxx"
    private static final String YOUTUBE_URL = "";   // masalan "https://youtube.com/@kanalingiz"
    private static final String SKIN_URL = "https://www.minecraft.net/en-us/msaprofile/mygames/editskin";
    private static final String CLIENT_NAME = "Infinity Client";
    private static final String CLIENT_VERSION = "v1.0";
    private static final String MC_VERSION = "26.3";
    private static final String PREMIUM_TEXT = "Premium User";
    // ====================================

    private static final String MOD_ID = "infinityclient";

    private static final Identifier BACKGROUND = tex("background");
    private static final Identifier LOGO = tex("logo");
    private static final int BG_W = 1672, BG_H = 941;
    private static final int LOGO_W = 1200, LOGO_H = 340;

    // Ranglar (ARGB)
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_SOFT = 0xFFC9B6FF;
    private static final int GLASS = 0x70141030;
    private static final int GLASS_HOVER = 0x90332070;
    private static final int GLASS_TOP = 0x22FFFFFF;
    private static final int BORDER = 0x50B9A0FF;
    private static final int BORDER_HOVER = 0xFFC9A8FF;
    private static final int PRIMARY = 0xC05B34D0;
    private static final int PRIMARY_HOVER = 0xE07A4CF0;
    private static final int PRIMARY_BORDER = 0xFFC8A6FF;

    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Minecraft Realms", "Options...", "Quit Game"};
    private static final String[] ICONS = {"play", "people", "globe", "gear", "exit"};
    private static final String[] SMALL_ICONS = {"discord", "youtube", "shirt", "palette"};

    private final int[][] menuRects = new int[5][4];
    private final int[][] smallRects = new int[4][4];

    // FPS hisoblagich
    private int frames = 0;
    private int fps = 0;
    private long lastFpsTime = System.nanoTime();

    public InfinityTitleScreen() {
        super(Component.literal(CLIENT_NAME));
    }

    private static Identifier tex(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/" + path + ".png");
    }

    private static Identifier icon(String name) {
        return tex("icons/" + name);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        int w = this.width;
        int h = this.height;

        int btnW = Math.max(150, Math.min(260, (int) (w * 0.34)));
        int btnH = Math.max(20, Math.min(26, (int) (h * 0.075)));
        int gap = Math.max(4, btnH / 5);
        int startX = (w - btnW) / 2;
        int startY = (int) (h * 0.42);

        Runnable[] actions = {
                () -> this.minecraft.gui.setScreen(new SelectWorldScreen(this)),
                () -> this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this)),
                () -> this.minecraft.gui.setScreen(new RealmsMainScreen(this)),
                () -> this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options)),
                () -> this.minecraft.stop()
        };

        for (int i = 0; i < 5; i++) {
            int y = startY + i * (btnH + gap);
            menuRects[i] = new int[]{startX, y, btnW, btnH};
            final Runnable action = actions[i];
            this.addRenderableWidget(Button.builder(Component.empty(), b -> action.run())
                    .bounds(startX, y, btnW, btnH).build());
        }

        // Pastki o'ngdagi 4 ta kichik tugma
        int s = 22;
        int sGap = 5;
        int sx = w - 8 - (4 * s + 3 * sGap);
        int sy = h - 8 - s;
        Runnable[] smallActions = {
                () -> openLink(DISCORD_URL),
                () -> openLink(YOUTUBE_URL),
                () -> openLink(SKIN_URL),
                () -> { /* palitra: keyingi versiyada rang mavzusi */ }
        };
        for (int i = 0; i < 4; i++) {
            int x = sx + i * (s + sGap);
            smallRects[i] = new int[]{x, sy, s, s};
            final Runnable action = smallActions[i];
            this.addRenderableWidget(Button.builder(Component.empty(), b -> action.run())
                    .bounds(x, sy, s, s).build());
        }
    }

    private void openLink(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        ConfirmLinkScreen.confirmLinkNow(this, url);
    }

    private static boolean inside(int[] r, int mx, int my) {
        return mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    private void text(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(this.font, s, x, y, color, true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // FPS hisoblash
        frames++;
        long now = System.nanoTime();
        if (now - lastFpsTime >= 1_000_000_000L) {
            fps = frames;
            frames = 0;
            lastFpsTime = now;
        }

        int w = this.width;
        int h = this.height;

        drawBackground(g, w, h);
        drawLogo(g, w, h);
        drawMenu(g, mouseX, mouseY);
        drawProfile(g);
        drawFps(g, w);
        drawVersionBadge(g, h);
        drawSmallButtons(g, mouseX, mouseY);
    }

    private void drawBackground(GuiGraphicsExtractor g, int w, int h) {
        // Rasmni ekranni to'ldiradigan qilib (cover) joylashtirish
        float screenAspect = (float) w / (float) h;
        float texAspect = (float) BG_W / (float) BG_H;
        int rw;
        int rh;
        float u = 0f;
        float v = 0f;
        if (screenAspect > texAspect) {
            rw = BG_W;
            rh = Math.round(BG_W / screenAspect);
            v = (BG_H - rh) / 2f;
        } else {
            rh = BG_H;
            rw = Math.round(BG_H * screenAspect);
            u = (BG_W - rw) / 2f;
        }
        g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, 0, 0, u, v, w, h, rw, rh, BG_W, BG_H);
        // Matn o'qilishi uchun yengil qoraytirish
        g.fillGradient(0, 0, w, h, 0x28000010, 0x80000018);
    }

    private void drawLogo(GuiGraphicsExtractor g, int w, int h) {
        int lw = Math.min((int) (w * 0.5), 300);
        int lh = lw * LOGO_H / LOGO_W;
        int lx = (w - lw) / 2;
        int ly = Math.max(4, (int) (h * 0.05));
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, lx, ly, 0, 0, lw, lh, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
    }

    private void drawMenu(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        for (int i = 0; i < 5; i++) {
            int[] r = menuRects[i];
            boolean hover = inside(r, mouseX, mouseY);
            boolean primary = i == 0;
            int body = primary ? (hover ? PRIMARY_HOVER : PRIMARY) : (hover ? GLASS_HOVER : GLASS);
            int border = primary ? PRIMARY_BORDER : (hover ? BORDER_HOVER : BORDER);
            Glass.panel(g, r[0], r[1], r[2], r[3], 5, body, GLASS_TOP, border);

            int is = r[3] - 8;
            g.blit(RenderPipelines.GUI_TEXTURED, icon(ICONS[i]), r[0] + 10, r[1] + 4, 0, 0, is, is, 128, 128, 128, 128);

            int ty = r[1] + (r[3] - this.font.lineHeight) / 2 + 1;
            int tw = this.font.width(LABELS[i]);
            text(g, LABELS[i], r[0] + (r[2] - tw) / 2, ty, TEXT);
            text(g, ">", r[0] + r[2] - 14, ty, hover ? TEXT : TEXT_SOFT);

            if (i == 2) {
                int cs = is - 2;
                g.blit(RenderPipelines.GUI_TEXTURED, icon("crown"), r[0] + r[2] - 14 - cs - 8, r[1] + (r[3] - cs) / 2,
                        0, 0, cs, cs, 128, 128, 128, 128);
            }
        }
    }

    private void drawProfile(GuiGraphicsExtractor g) {
        String name = this.minecraft.getUser().getName();
        int nameW = this.font.width(name);
        int tagW = this.font.width(PREMIUM_TEXT) + 12;
        int cardW = 34 + Math.max(nameW, tagW) + 12;
        int cardH = 34;
        Glass.panel(g, 8, 8, cardW, cardH, 6, GLASS, GLASS_TOP, BORDER);

        // Avatar: bosh harf
        Glass.panel(g, 12, 12, 26, 26, 4, 0xB05A32C8, GLASS_TOP, PRIMARY_BORDER);
        String letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        int lw = this.font.width(letter);
        text(g, letter, 12 + (26 - lw) / 2, 12 + (26 - this.font.lineHeight) / 2 + 1, TEXT);

        text(g, name, 44, 13, TEXT);
        g.blit(RenderPipelines.GUI_TEXTURED, icon("crown"), 44, 25, 0, 0, 8, 8, 128, 128, 128, 128);
        text(g, PREMIUM_TEXT, 55, 25, TEXT_SOFT);
    }

    private void drawFps(GuiGraphicsExtractor g, int w) {
        String s = "FPS: " + fps;
        int tw = this.font.width(s);
        int cw = tw + 16;
        int x = w - 8 - cw;
        Glass.panel(g, x, 8, cw, 20, 5, GLASS, GLASS_TOP, BORDER);
        text(g, s, x + 8, 8 + (20 - this.font.lineHeight) / 2 + 1, TEXT);
    }

    private void drawVersionBadge(GuiGraphicsExtractor g, int h) {
        String l1 = CLIENT_NAME + " " + CLIENT_VERSION;
        String l2 = "for Minecraft " + MC_VERSION;
        int tw = Math.max(this.font.width(l1), this.font.width(l2));
        int cw = 34 + tw + 10;
        int ch = 30;
        int y = h - 8 - ch;
        Glass.panel(g, 8, y, cw, ch, 6, GLASS, GLASS_TOP, BORDER);
        g.blit(RenderPipelines.GUI_TEXTURED, icon("star"), 14, y + 5, 0, 0, 20, 20, 128, 128, 128, 128);
        text(g, l1, 40, y + 6, TEXT);
        text(g, l2, 40, y + 17, TEXT_SOFT);
    }

    private void drawSmallButtons(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        for (int i = 0; i < 4; i++) {
            int[] r = smallRects[i];
            boolean hover = inside(r, mouseX, mouseY);
            Glass.panel(g, r[0], r[1], r[2], r[3], 5, hover ? GLASS_HOVER : GLASS, GLASS_TOP, hover ? BORDER_HOVER : BORDER);
            int is = r[3] - 8;
            g.blit(RenderPipelines.GUI_TEXTURED, icon(SMALL_ICONS[i]), r[0] + 4, r[1] + 4, 0, 0, is, is, 128, 128, 128, 128);
        }
    }
}
