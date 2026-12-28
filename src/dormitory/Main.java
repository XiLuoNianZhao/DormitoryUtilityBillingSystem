package dormitory;

import dormitory.service.BillService;
import dormitory.ui.MainFrame;

import javax.swing.*;

public class Main {
    
    public static void main(String[] args) {
        BillService billService = new BillService();
        billService.loadBills();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(billService);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            if (frame.getWidth() == 0 || frame.getHeight() == 0) {
                frame.setSize(900, 600);
            }
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
