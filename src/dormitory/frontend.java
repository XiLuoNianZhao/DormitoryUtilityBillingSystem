package dormitory;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class frontend {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
             try {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
} catch (Exception ignored) {
}
            JFrame frame = new JFrame("宿舍水电费登记系统");
           frame.setSize(800, 600);
           frame.setLocationRelativeTo(null);
           frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10)); 
            top.setBorder(BorderFactory.createTitledBorder("录入 / 修改")); 
            JTextField tfDormNo = new JTextField(8);
            JTextField tfLast = new JTextField(6);
            JTextField tfCurrent = new JTextField(6);
            JTextField tfPrice = new JTextField(6);
            JButton btnAdd = new JButton("添加");
        top.add(new JLabel("宿舍号"));
        top.add(tfDormNo);
        top.add(new JLabel("上月"));
        top.add(tfLast);
        top.add(new JLabel("本月"));
        top.add(tfCurrent);
        top.add(new JLabel("单价"));
        top.add(tfPrice);
        top.add(btnAdd);


         frame.add(top, BorderLayout.NORTH);
         // ---------- 中间：账单表格 ----------
        String[] columns = {"宿舍号", "上月", "本月", "单价", "用电量", "电费"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setPreferredWidth(90);   // 宿舍号
        table.getColumnModel().getColumn(1).setPreferredWidth(80);   // 上月
        table.getColumnModel().getColumn(2).setPreferredWidth(80);   // 本月
        table.getColumnModel().getColumn(3).setPreferredWidth(70);   // 单价
        table.getColumnModel().getColumn(4).setPreferredWidth(90);   // 用电量
        table.getColumnModel().getColumn(5).setPreferredWidth(90);   // 电费

         JScrollPane scroll = new JScrollPane(table);
        frame.add(scroll, BorderLayout.CENTER);
        // 点「添加」：读四个输入框 → 校验 → 算电费 → 塞进表格
btnAdd.addActionListener(e -> {
    String dormNo = tfDormNo.getText().trim();
    String sLast = tfLast.getText().trim();
    String sCurrent = tfCurrent.getText().trim();
    String sPrice = tfPrice.getText().trim();

    if (dormNo.isEmpty() || sLast.isEmpty() || sCurrent.isEmpty() || sPrice.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "四个输入框都要填。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    double last, current, price;
    try {
        last = Double.parseDouble(sLast);
        current = Double.parseDouble(sCurrent);
        price = Double.parseDouble(sPrice);
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(frame, "读数和单价必须是数字。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (current < last) {
        JOptionPane.showMessageDialog(frame, "本月读数不能小于上月读数。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    double usage = current - last;      // 用电量
    double cost = usage * price;        // 电费

    model.addRow(new Object[]{dormNo, last, current, price, usage, cost});

    // 清空输入框，方便接着录下一个
    tfDormNo.setText("");
    tfLast.setText("");
    tfCurrent.setText("");
    tfPrice.setText("");
});
// ---------- 底部：操作按钮 ----------
JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
bottom.setBorder(BorderFactory.createTitledBorder("操作"));
JButton btnDelete = new JButton("删除选中");
bottom.add(btnDelete);
JButton btnUpdate = new JButton("修改选中");
bottom.add(btnUpdate);
JButton btnQuery = new JButton("查询");
JButton btnSort = new JButton("按电费排序");
JLabel lblTotal = new JLabel("本月总电费：0.00 元");

bottom.add(btnQuery);
bottom.add(btnSort);
bottom.add(lblTotal);
btnQuery.addActionListener(e -> {
    String key = tfDormNo.getText().trim();
    if (key.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "先在「宿舍号」框里填要查的宿舍号。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    for (int i = 0; i < model.getRowCount(); i++) {
        if (key.equalsIgnoreCase(String.valueOf(model.getValueAt(i, 0)))) {
            table.setRowSelectionInterval(i, i);                 // 选中这一行
            table.scrollRectToVisible(table.getCellRect(i, 0, true));   // 滚到看得见
            return;
        }
    }

    JOptionPane.showMessageDialog(frame, "没有找到宿舍 " + key, "提示", JOptionPane.INFORMATION_MESSAGE);
});
btnSort.addActionListener(e -> {
    int n = model.getRowCount();
    List<Object[]> rows = new ArrayList<>();

    for (int i = 0; i < n; i++) {
        rows.add(new Object[]{
                model.getValueAt(i, 0), model.getValueAt(i, 1), model.getValueAt(i, 2),
                model.getValueAt(i, 3), model.getValueAt(i, 4), model.getValueAt(i, 5)
        });
    }

    rows.sort((a, b) -> Double.compare((Double) b[5], (Double) a[5]));   // b-a = 降序

    model.setRowCount(0);
    for (Object[] r : rows) {
        model.addRow(r);
    }
});
model.addTableModelListener(e -> {
    double sum = 0;
    for (int i = 0; i < model.getRowCount(); i++) {
        sum += (Double) model.getValueAt(i, 5);
    }
    lblTotal.setText(String.format("本月总电费：%.2f 元", sum));
});


btnUpdate.addActionListener(e -> {
    int row = table.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(frame, "请先在表格里选中要修改的一行。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String dormNo = tfDormNo.getText().trim();
    if (dormNo.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "宿舍号不能为空。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    double last, current, price;
    try {
        last = Double.parseDouble(tfLast.getText().trim());
        current = Double.parseDouble(tfCurrent.getText().trim());
        price = Double.parseDouble(tfPrice.getText().trim());
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(frame, "读数和单价必须是数字。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (current < last) {
        JOptionPane.showMessageDialog(frame, "本月读数不能小于上月读数。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    double usage = current - last;
    double cost = usage * price;

    // 覆盖这一行的 6 个格子
    model.setValueAt(dormNo, row, 0);
    model.setValueAt(last, row, 1);
    model.setValueAt(current, row, 2);
    model.setValueAt(price, row, 3);
    model.setValueAt(usage, row, 4);
    model.setValueAt(cost, row, 5);
});


frame.add(bottom, BorderLayout.SOUTH);
btnDelete.addActionListener(e -> {
    int row = table.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(frame, "请先在表格里选中一行。", "提示", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String dormNo = String.valueOf(model.getValueAt(row, 0));
    int ok = JOptionPane.showConfirmDialog(frame,
            "确认删除 " + dormNo + " 这条记录？", "删除确认",
            JOptionPane.YES_NO_OPTION);

    if (ok == JOptionPane.YES_OPTION) {
        model.removeRow(row);
    }
});
table.getSelectionModel().addListSelectionListener(e -> {
    if (e.getValueIsAdjusting()) {
        return;                       // 拖选过程中会触发很多次，只处理最后一次
    }

    int row = table.getSelectedRow();
    if (row < 0) {
        return;
    }

    tfDormNo.setText(String.valueOf(model.getValueAt(row, 0)));
    tfLast.setText(String.valueOf(model.getValueAt(row, 1)));
    tfCurrent.setText(String.valueOf(model.getValueAt(row, 2)));
    tfPrice.setText(String.valueOf(model.getValueAt(row, 3)));
});




           frame.setVisible(true);

        });
    }
}
