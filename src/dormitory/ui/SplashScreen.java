package dormitory.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/**
 * 启动动画：科幻 HUD 风格的进入界面
 *
 * 4 段分镜（共 4.2 秒）：
 *   01 接收访问 · ACCESS REQUEST
 *   02 读取账单 · READING BILLING DATA
 *   03 核验通过 · VERIFIED
 *   04 欢迎使用 · WELCOME
 *
 * 用法（在 Main 里）：
 *     SplashScreen splash = new SplashScreen();
 *     splash.showSplash(() -> { 打开主窗口 });
 */
public class SplashScreen extends JWindow {

    static final int WIDTH = 860;
    static final int HEIGHT = 480;
    static final int DURATION = 4200;

    private long startMs;
    private final HudPanel panel = new HudPanel();

    public SplashScreen() {
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setContentPane(panel);
    }

    /**
     * 显示动画；动画结束后调用 onFinished
     */
    public void showSplash(Runnable onFinished) {
        startMs = System.currentTimeMillis();
        setVisible(true);

        Timer timer = new Timer(16, e -> {
            panel.repaint();
            if (System.currentTimeMillis() - startMs >= DURATION) {
                ((Timer) e.getSource()).stop();
                dispose();
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        });
        timer.start();
    }

    /** 负责画动画的一帧 */
    private class HudPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            draw(g2, getWidth(), getHeight(), System.currentTimeMillis() - startMs);
            g2.dispose();
        }
    }

    // ==================== 画面 ====================

    private static final String[][] STAGES = {
            {"接收访问", "ACCESS REQUEST", "01 / 04"},
            {"读取账单", "READING BILLING DATA", "02 / 04"},
            {"核验通过", "READ COMPLETE · VERIFIED", "03 / 04"},
            {"欢迎使用", "WELCOME TO THE SYSTEM", "04 / 04"},
    };
    private static final long[] SEG_START = {400, 1300, 2300, 3200};
    private static final long[] SEG_END = {1300, 2300, 3200, 4000};

    private static final Color INK = new Color(20, 22, 26);
    private static final Color MUTED = new Color(110, 118, 128);
    private static final Color ORANGE = new Color(255, 122, 0);

    /**
     * 画一帧；ms 为已播放的毫秒数
     */
    static void draw(Graphics2D g2, int w, int h, long ms) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // ---- 背景：浅灰渐变 ----
        g2.setPaint(new GradientPaint(0, 0, new Color(239, 242, 246), w, h, new Color(219, 225, 232)));
        g2.fillRect(0, 0, w, h);

        // ---- 细网格 ----
        g2.setColor(new Color(0, 0, 0, 9));
        g2.setStroke(new BasicStroke(1f));
        for (int x = 0; x < w; x += 40) {
            g2.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += 40) {
            g2.drawLine(0, y, w, y);
        }

        // ---- 四角 HUD 框线 ----
        g2.setColor(INK);
        g2.setStroke(new BasicStroke(1.6f));
        int m = 18;
        int len = 26;
        g2.drawLine(m, m, m + len, m);
        g2.drawLine(m, m, m, m + len);
        g2.drawLine(w - m, m, w - m - len, m);
        g2.drawLine(w - m, m, w - m, m + len);
        g2.drawLine(m, h - m, m + len, h - m);
        g2.drawLine(m, h - m, m, h - m - len);
        g2.drawLine(w - m, h - m, w - m - len, h - m);
        g2.drawLine(w - m, h - m, w - m, h - m - len);

        // ---- 左上角字标 ----
        g2.setColor(INK);
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 19));
        g2.drawString("DORM BILLING", 34, 52);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        g2.setColor(MUTED);
        g2.drawString("UTILITY  BILLING  SYSTEM", 34, 68);
        g2.setColor(ORANGE);
        g2.drawString("REV 0.1.0 · BOOT", 34, 82);

        // ---- 右上角提示 ----
        g2.setColor(MUTED);
        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        g2.drawString("SYSTEM  INITIALIZING", w - 142, 34);

        // ---- 中央：阶段文字 + 环形 ----
        int cx = w / 2;
        int cy = h / 2 - 6;

        // 当前阶段
        int seg = -1;
        for (int i = 0; i < SEG_START.length; i++) {
            if (ms >= SEG_START[i] && ms < SEG_END[i]) {
                seg = i;
                break;
            }
        }

        // 环形进度（400ms 开始，到 3200ms 走满）
        float progress = clamp01((ms - 400) / 2800f);

        // 外圈底
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(0, 0, 0, 34));
        g2.draw(new Ellipse2D.Float(cx - 150, cy - 150, 300, 300));

        // 内圈细线
        g2.setColor(new Color(0, 0, 0, 20));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new Ellipse2D.Float(cx - 118, cy - 118, 236, 236));

        // 进度弧（12 点钟方向顺时针）
        g2.setColor(INK);
        g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (progress > 0) {
            g2.draw(new Arc2D.Double(cx - 150, cy - 150, 300, 300,
                    90, -360.0 * progress, Arc2D.OPEN));
        }

        // 转动的橙色小点
        double baseAng = Math.toRadians(-90 + ms / 1000.0 * 110);
        for (int i = 0; i < 3; i++) {
            double ang = baseAng + i * Math.PI * 2 / 3;
            int dx = cx + (int) (Math.cos(ang) * 118);
            int dy = cy + (int) (Math.sin(ang) * 118);
            g2.setColor(ORANGE);
            g2.fillOval(dx - 4, dy - 4, 8, 8);
        }

        // 阶段文字
        if (seg >= 0) {
            float a = segAlpha(ms, SEG_START[seg], SEG_END[seg]);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));

            String cn = STAGES[seg][0];
            String en = STAGES[seg][1];

            g2.setColor(INK);
            g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 30));
            drawCentered(g2, cn, cx, cy + 8);

            g2.setColor(MUTED);
            g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
            drawSpacedCentered(g2, en, cx, cy + 30, 3);

            // 两侧短横线
            g2.setColor(new Color(0, 0, 0, 50));
            g2.setStroke(new BasicStroke(1f));
            int lineY = cy + 12;
            g2.drawLine(cx - 150, lineY, cx - 70, lineY);
            g2.drawLine(cx + 70, lineY, cx + 150, lineY);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        // ---- 底部进度条 + 状态 ----
        int bw = 280;
        int bh = 4;
        int bx = w / 2 - bw / 2;
        int by = h - 56;

        g2.setColor(new Color(0, 0, 0, 28));
        g2.fillRoundRect(bx, by, bw, bh, bh, bh);
        g2.setColor(INK);
        g2.fillRoundRect(bx, by, Math.max(bh, (int) (bw * progress)), bh, bh, bh);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        g2.setColor(MUTED);
        String idx = seg >= 0 ? STAGES[seg][2] : "00 / 04";
        g2.drawString(idx + "   " + (seg >= 0 ? STAGES[seg][1] : "STANDBY"), bx, by - 10);

        // ---- 结尾白闪 ----
        if (ms > 3950) {
            int a = (int) Math.min(255, (ms - 3950) / 250.0 * 255);
            g2.setColor(new Color(255, 255, 255, a));
            g2.fillRect(0, 0, w, h);
        }
    }

    // ==================== 小工具 ====================

    private static float segAlpha(long ms, long start, long end) {
        long fade = Math.max(1, (end - start) / 6);
        if (ms < start + fade) {
            return (ms - start) / (float) fade;
        }
        if (ms > end - fade) {
            return Math.max(0f, (end - ms) / (float) fade);
        }
        return 1f;
    }

    private static float clamp01(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    private static void drawCentered(Graphics2D g2, String text, int centerX, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, centerX - fm.stringWidth(text) / 2, y);
    }

    /** 英文大写拉开字距，居中绘制 */
    private static void drawSpacedCentered(Graphics2D g2, String text, int centerX, int y, int spacing) {
        FontMetrics fm = g2.getFontMetrics();
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            total += fm.charWidth(text.charAt(i)) + spacing;
        }
        total -= spacing;

        int x = centerX - total / 2;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            g2.drawString(ch, x, y);
            x += fm.charWidth(text.charAt(i)) + spacing;
        }
    }
}
