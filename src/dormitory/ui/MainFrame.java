package dormitory.ui;

import dormitory.model.Bill;
import dormitory.service.BillService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * 主窗口：账单表格 + 录入 / 修改 / 查询 / 统计 / 排序
 * 所有数据都来自 Main 传进来的同一个 BillService。
 */
public class MainFrame extends JFrame {

    private static final String[] COLUMNS = {"宿舍号", "用电量", "电费", "用水量", "水费", "合计"};

    private final BillService billService;

    private JTable table;
    private DefaultTableModel model;
    private JTextField tfSearch;
    private JLabel lblTotal;

    public MainFrame(BillService billService) {
        this.billService = billService;
        setTitle("宿舍水电费登记系统");
        initUI();
        showAllBills();
    }

    /** 初始化主界面 */
    private void initUI() {
        setMinimumSize(new Dimension(900, 500));
        setLayout(new BorderLayout());

        // ---------- 顶部：操作区 ----------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(BorderFactory.createTitledBorder("操作"));

        JButton btnAdd = new JButton("录入");
        JButton btnEdit = new JButton("修改");
        JButton btnDelete = new JButton("删除");

        top.add(btnAdd);
        top.add(btnEdit);
        top.add(btnDelete);
        top.add(new JLabel("宿舍号"));
        tfSearch = new JTextField(10);
        top.add(tfSearch);

        JButton btnSearch = new JButton("查询");
        JButton btnShowAll = new JButton("显示全部");
        top.add(btnSearch);
        top.add(btnShowAll);

        add(top, BorderLayout.NORTH);

        // ---------- 中间：账单表格 ----------
        // 表格只读：双击单元格不能改；要改数据只能点「修改」走对话框
        model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 第 1~5 列都是数字，右对齐
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 1; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(right);
        }

        // 表头居中
        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------- 底部：统计 / 排序 ----------
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottom.setBorder(BorderFactory.createTitledBorder("统计 / 排序"));

        JButton btnTotal = new JButton("统计总电费");
        JButton btnAsc = new JButton("按电费升序");
        JButton btnDesc = new JButton("按电费降序");
        lblTotal = new JLabel("本月总电费：0.00 元");

        bottom.add(btnTotal);
        bottom.add(btnAsc);
        bottom.add(btnDesc);
        bottom.add(lblTotal);

        add(bottom, BorderLayout.SOUTH);
        
        btnDelete.addActionListener(e -> deleteBill());
        btnAdd.addActionListener(e -> addBill());
        btnEdit.addActionListener(e -> editBill());
        btnSearch.addActionListener(e -> searchBill());
        btnShowAll.addActionListener(e -> showAllBills());
        btnTotal.addActionListener(e -> showTotalFee());
        btnAsc.addActionListener(e -> sortBills(true));
        btnDesc.addActionListener(e -> sortBills(false));
    }

    /** 用传入的账单列表刷新表格 */
    private void refreshTable(List<Bill> bills) {
        model.setRowCount(0);
        for (Bill b : bills) {
            model.addRow(new Object[]{
                    b.getDormNumber(),
                    fmt(b.getElectricityConsumption()),
                    fmt(b.getElectricityFee()),
                    fmt(b.getWaterConsumption()),
                    fmt(b.getWaterFee()),
                    fmt(b.getTotalFee())
            });
        }
        lblTotal.setText(String.format("本月总电费：%.2f 元", billService.getTotalElectricityFee()));
    }

    /** 打开录入窗口，确认后调用 addBill */
    private void addBill() {
        BillDialog dialog = new BillDialog(this, null);
        Bill bill = dialog.getResult();
        if (bill == null) {
            return;
        }
        if (billService.addBill(bill)) {
            showAllBills();
        } else {
            JOptionPane.showMessageDialog(this,
                    "录入失败，请检查宿舍号是否重复或文件是否可写。",
                    "录入失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 修改选中行，确认后调用 updateBill */
    private void editBill() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格里选中一行。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dormNo = String.valueOf(model.getValueAt(row, 0));
        Bill original = billService.findBill(dormNo);
        if (original == null) {
            JOptionPane.showMessageDialog(this, "没有找到宿舍 " + dormNo + " 的账单。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BillDialog dialog = new BillDialog(this, original);
        Bill newBill = dialog.getResult();
        if (newBill == null) {
            return;
        }

        if (billService.updateBill(dormNo, newBill)) {
            showAllBills();
        } else {
            JOptionPane.showMessageDialog(this,
                    "修改失败，请检查宿舍号是否重复或文件是否可写。",
                    "修改失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** 删除选中的账单 */
    private void deleteBill() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先在表格里选中一行。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dormNo = String.valueOf(model.getValueAt(row, 0));
        int ok = JOptionPane.showConfirmDialog(this,
                "确认删除宿舍 " + dormNo + " 这条记录？",
                "删除确认", JOptionPane.YES_NO_OPTION);

        if (ok == JOptionPane.YES_OPTION) {
            if (billService.deleteBill(dormNo)) {
                showAllBills();
            } else {
                JOptionPane.showMessageDialog(this,
                        "删除账单失败。",
                        "删除失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** 按宿舍号查询并显示结果 */
    private void searchBill() {
        String key = tfSearch.getText().trim();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先在输入框里填写宿舍号。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Bill bill = billService.findBill(key);
        if (bill == null) {
            JOptionPane.showMessageDialog(this, "没有找到宿舍 " + key + " 的账单。",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        refreshTable(List.of(bill));
    }

    /** 显示全部账单 */
    private void showAllBills() {
        tfSearch.setText("");
        refreshTable(billService.getAllBills());
    }

    /** 显示本月总电费 */
    private void showTotalFee() {
        double total = billService.getTotalElectricityFee();
        lblTotal.setText(String.format("本月总电费：%.2f 元", total));
        JOptionPane.showMessageDialog(this, String.format("本月总电费：%.2f 元", total),
                "本月总电费", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 按电费排序：true 升序，false 降序 */
    private void sortBills(boolean ascending) {
        tfSearch.setText("");
        refreshTable(billService.sortByElectricityFee(ascending));
    }

    private String fmt(double value) {
        return String.format("%.2f", value);
    }
}
