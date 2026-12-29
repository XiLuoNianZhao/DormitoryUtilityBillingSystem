package dormitory.ui;

import dormitory.model.Bill;

import javax.swing.*;
import java.awt.*;

/**
 * 录入 / 修改 账单的对话框
 * original 为 null 表示录入，否则是修改原记录
 */
public class BillDialog extends JDialog {

    private final JTextField tfDormNo = new JTextField(10);
    private final JTextField tfLastElec = new JTextField(8);
    private final JTextField tfCurElec = new JTextField(8);
    private final JTextField tfElecPrice = new JTextField(8);
    private final JTextField tfLastWater = new JTextField(8);
    private final JTextField tfCurWater = new JTextField(8);
    private final JTextField tfWaterPrice = new JTextField(8);

    private Bill result;

    public BillDialog(JFrame owner, Bill original) {
        super(owner, original == null ? "录入账单" : "修改账单", true);
        initUI();
        if (original != null) {
            fillForm(original);
        }
        pack();
        setLocationRelativeTo(owner);
        setVisible(true);              // 模态：停在这里，关掉窗口才继续往下走
    }

    /** 初始化表单 */
    private void initUI() {
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row1.add(new JLabel("宿舍号"));
        row1.add(tfDormNo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row2.add(new JLabel("电表"));
        row2.add(new JLabel("上月"));
        row2.add(tfLastElec);
        row2.add(new JLabel("本月"));
        row2.add(tfCurElec);
        row2.add(new JLabel("单价"));
        row2.add(tfElecPrice);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row3.add(new JLabel("水表"));
        row3.add(new JLabel("上月"));
        row3.add(tfLastWater);
        row3.add(new JLabel("本月"));
        row3.add(tfCurWater);
        row3.add(new JLabel("单价"));
        row3.add(tfWaterPrice);

        JButton btnOk = new JButton("确定");
        JButton btnCancel = new JButton("取消");
        btnOk.addActionListener(e -> confirm());
        btnCancel.addActionListener(e -> cancel());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        btnRow.add(btnOk);
        btnRow.add(btnCancel);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(row1);
        content.add(row2);
        content.add(row3);
        content.add(btnRow);

        setContentPane(content);
        getRootPane().setDefaultButton(btnOk);
    }

    /** 把原账单的值填进表单（修改时用） */
    private void fillForm(Bill original) {
        tfDormNo.setText(original.getDormNumber());
        tfLastElec.setText(String.valueOf(original.getLastElectricityReading()));
        tfCurElec.setText(String.valueOf(original.getCurrentElectricityReading()));
        tfElecPrice.setText(String.valueOf(original.getElectricityPrice()));
        tfLastWater.setText(String.valueOf(original.getLastWaterReading()));
        tfCurWater.setText(String.valueOf(original.getCurrentWaterReading()));
        tfWaterPrice.setText(String.valueOf(original.getWaterPrice()));
    }

    /** 确认输入：校验通过就生成账单并关窗 */
    private void confirm() {
        String dormNo = tfDormNo.getText().trim();
        if (dormNo.isEmpty()) {
            warn("宿舍号不能为空。");
            return;
        }

        double lastElec, curElec, elecPrice, lastWater, curWater, waterPrice;
        try {
            lastElec = Double.parseDouble(tfLastElec.getText().trim());
            curElec = Double.parseDouble(tfCurElec.getText().trim());
            elecPrice = Double.parseDouble(tfElecPrice.getText().trim());
            lastWater = Double.parseDouble(tfLastWater.getText().trim());
            curWater = Double.parseDouble(tfCurWater.getText().trim());
            waterPrice = Double.parseDouble(tfWaterPrice.getText().trim());
        } catch (NumberFormatException ex) {
            warn("读数和单价必须是数字。");
            return;
        }

        if (curElec < lastElec) {
            warn("本月电表读数不能小于上月读数。");
            return;
        }
        if (curWater < lastWater) {
            warn("本月水表读数不能小于上月读数。");
            return;
        }
        if (elecPrice < 0 || waterPrice < 0) {
            warn("单价不能为负数。");
            return;
        }

        result = new Bill(dormNo, lastElec, curElec, elecPrice, lastWater, curWater, waterPrice);
        dispose();
    }

    /** 取消：清空结果并关窗 */
    private void cancel() {
        result = null;
        dispose();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.WARNING_MESSAGE);
    }

    /** 返回新账单，取消时返回 null */
    public Bill getResult() {
        return result;
    }
}
