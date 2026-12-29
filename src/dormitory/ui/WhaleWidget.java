package dormitory.ui;

import dormitory.model.Bill;
import dormitory.service.BillService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.net.URL;
import java.util.List;

/**
 * 小鲸鱼记账挂件（大肥鱼桌宠）
 *
 * 立绘来源：github.com/MeteorNOX/DeepSeek-Balance-Whale-Widget
 *           assets/DSniang1.png（610×610 透明 PNG）
 * 许可说明：项目代码 MIT，但该立绘属第三方美术素材，仅用于课程学习展示。
 *
 * 功能：气泡常驻显示当前合计金额；点击鲸鱼弹出记账明细面板。
 * 只做前端展示，数据来自 Main 传入的 BillService，不改数据、不保存。
 */
public class WhaleWidget extends JPanel {

    private static final int WIDTH = 152;
    private static final int HEIGHT = 88;

    private final long startMs;
    private final Image portrait;
    private final BillService billService;

    // 统计缓存，由 MainFrame 刷新表格时调用 refresh() 更新
    private double totalElecFee;
    private double totalWaterFee;
    private double totalAll;
    private int billCount;

    public WhaleWidget(BillService billService) {
        this.billService = billService;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startMs = System.currentTimeMillis();

        Image img = null;
        URL url = WhaleWidget.class.getResource("DSniang1.png");
        if (url != null) {
            img = new ImageIcon(url).getImage();
        }
        portrait = img;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showLedger();
            }
        });

        refresh();

        Timer timer = new Timer(30, e -> repaint());
        timer.start();
    }

    /** 从 billService 重新统计（前端只读） */
    public void refresh() {
        if (billService == null) {
            return;
        }
        List<Bill> bills = billService.getAllBills();
        totalElecFee = 0;
        totalWaterFee = 0;
        for (Bill b : bills) {
            totalElecFee += b.getElectricityFee();
            totalWaterFee += b.getWaterFee();
        }
        totalAll = totalElecFee + totalWaterFee;
        billCount = bills.size();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        double t = (System.currentTimeMillis() - startMs) / 1000.0;
        double bob = Math.sin(t * 1.8) * 2.5;           // 上下浮动
        double tilt = Math.sin(t * 1.1) * 0.035;        // 微微摇摆

        // ---- 左侧气泡：显示合计金额 ----
        int bw = 74;
        int bh = 30;
        int bx = 4;
        int by = (getHeight() - bh) / 2 - 4;

        g2.setColor(new Color(255, 255, 255, 238));
        g2.fillRoundRect(bx, by, bw, bh, 10, 10);
        g2.setColor(new Color(198, 210, 228));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(bx, by, bw, bh, 10, 10);

        // 气泡指向鲸鱼的小尖角
        int[] triX = {bx + bw - 1, bx + bw + 6, bx + bw - 1};
        int[] triY = {by + bh / 2 - 5, by + bh / 2, by + bh / 2 + 5};
        g2.setColor(new Color(255, 255, 255, 238));
        g2.fillPolygon(triX, triY, 3);

        g2.setColor(new Color(255, 122, 0));
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        g2.drawString("¥" + String.format("%.2f", totalAll), bx + 6, by + 14);

        g2.setColor(new Color(120, 134, 156));
        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 9));
        g2.drawString("已登记 " + billCount + " 笔", bx + 6, by + 25);

        // ---- 右侧鲸鱼 ----
        int drawSize = 82;
        int wx = getWidth() - drawSize - 2;
        int wy = (getHeight() - drawSize) / 2;

        if (portrait != null) {
            g2.translate(wx + drawSize / 2.0, wy + drawSize / 2.0 + bob);
            g2.rotate(tilt);
            g2.drawImage(portrait, -drawSize / 2, -drawSize / 2, drawSize, drawSize, this);
        } else {
            g2.translate(wx + 9, wy + 12 + bob);
            drawFallback(g2, t);
        }
        g2.dispose();
    }

    /** 点击鲸鱼弹出记账明细 */
    private void showLedger() {
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(new Color(190, 205, 226), 1));

        JPanel card = new JPanel();
        card.setBackground(new Color(250, 252, 255));
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.setLayout(new GridLayout(0, 2, 18, 6));
        card.setPreferredSize(new Dimension(230, 0));

        Font labelFont = new Font("Microsoft YaHei", Font.PLAIN, 11);
        Font valueFont = new Font("Microsoft YaHei", Font.BOLD, 11);

        addRow(card, "小鲸鱼记账", "", labelFont, valueFont, new Color(30, 60, 110), new Color(30, 60, 110));
        addRow(card, "账单笔数", billCount + " 笔", labelFont, valueFont, new Color(110, 122, 140), new Color(20, 22, 26));
        addRow(card, "本月总电费", "¥" + String.format("%.2f", totalElecFee), labelFont, valueFont, new Color(110, 122, 140), new Color(20, 22, 26));
        addRow(card, "本月总水费", "¥" + String.format("%.2f", totalWaterFee), labelFont, valueFont, new Color(110, 122, 140), new Color(20, 22, 26));
        addRow(card, "费用合计", "¥" + String.format("%.2f", totalAll), labelFont, valueFont, new Color(20, 22, 26), new Color(255, 122, 0));

        popup.add(card);
        popup.show(this, getWidth() - 230, getHeight() - 6);
    }

    private void addRow(JPanel panel, String label, String value,
                        Font labelFont, Font valueFont, Color labelColor, Color valueColor) {
        JLabel l = new JLabel(label);
        l.setFont(labelFont);
        l.setForeground(labelColor);
        panel.add(l);

        JLabel v = new JLabel(value);
        v.setFont(valueFont);
        v.setForeground(valueColor);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(v);
    }

    /** 图片缺失时的兜底：简笔鲸鱼（源自 CLxingxi/dsh-balance-whale 的 icon.svg，MIT） */
    static void drawFallback(Graphics2D g2, double t) {
        LinearGradientPaint body = new LinearGradientPaint(
                12.8f, 0f, 51.2f, 64f,
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0x93, 0xB7, 0xFF),
                        new Color(0x5B, 0x7B, 0xFF),
                        new Color(0x2C, 0x42, 0xC2)});

        g2.setPaint(body);

        GeneralPath tail = new GeneralPath();
        tail.moveTo(16, 38);
        tail.curveTo(11, 37, 7, 33, 7, 29);
        tail.curveTo(7, 25, 10, 23, 13, 24);
        tail.curveTo(16, 25, 17, 27, 18, 30);
        tail.curveTo(19, 33, 19, 36, 16, 38);
        tail.closePath();
        g2.fill(tail);

        g2.fill(new Ellipse2D.Float(10, 16, 44, 40));

        GeneralPath belly = new GeneralPath();
        belly.moveTo(32, 52);
        belly.curveTo(23, 52, 16, 47, 14, 39);
        belly.curveTo(18, 34, 25, 32, 32, 32);
        belly.curveTo(39, 32, 46, 34, 50, 39);
        belly.curveTo(48, 47, 41, 52, 32, 52);
        belly.closePath();
        g2.setColor(new Color(0xEA, 0xF1, 0xFF, 242));
        g2.fill(belly);

        g2.setColor(new Color(0x16, 0x20, 0x3F));
        g2.fill(new Ellipse2D.Float(24 - 3.2f, 31 - 3.2f, 6.4f, 6.4f));
        g2.fill(new Ellipse2D.Float(41 - 3.2f, 31 - 3.2f, 6.4f, 6.4f));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(25.2f - 1.2f, 29.6f - 1.2f, 2.4f, 2.4f));
        g2.fill(new Ellipse2D.Float(42.2f - 1.2f, 29.6f - 1.2f, 2.4f, 2.4f));

        GeneralPath mouth = new GeneralPath();
        mouth.moveTo(29, 38);
        mouth.quadTo(32.5f, 42, 36, 38);
        g2.setColor(new Color(0x16, 0x20, 0x3F));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(mouth);

        Ellipse2D.Float coin = new Ellipse2D.Float(54 - 7, 14 - 7, 14, 14);
        g2.setColor(new Color(0xFF, 0xC9, 0x4D));
        g2.fill(coin);
        g2.setColor(new Color(0xF0, 0xA8, 0x00));
        g2.setStroke(new BasicStroke(1.6f));
        g2.draw(coin);
    }
}
