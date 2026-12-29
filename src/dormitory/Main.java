package dormitory;

import dormitory.service.BillService;
import dormitory.ui.MainFrame;
import dormitory.ui.SplashScreen;

import javax.swing.*;
import java.io.File;
import java.net.URISyntaxException;

public class Main {
    
    public static void main(String[] args) {
        BillService billService = new BillService();
        boolean loaded = billService.loadBills();

        SwingUtilities.invokeLater(() -> {
            if (!loaded) {
                JOptionPane.showMessageDialog(null, "账单数据加载失败！");
                return;
            }
            SplashScreen splashScreen = new SplashScreen();
            splashScreen.showSplash(() -> {
                MainFrame frame = new MainFrame(billService);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                if (frame.getWidth() == 0 || frame.getHeight() == 0) {
                    frame.setSize(900, 600);
                }
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            });
            
        });
    }

    /**
     * 获取数据文件路径
     * <p>
     * 返回File类型
     */
    public static File getDataPath() {
        try {
            File location = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File baseDir = location.isDirectory() ? new File(System.getProperty("user.dir")) : location.getParentFile();
            return new File(baseDir, "data/bills.json");
        } catch (URISyntaxException e) {
            throw new IllegalStateException("获取数据路径失败", e);
        }
    }
}
