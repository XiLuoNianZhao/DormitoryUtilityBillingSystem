package dormitory.service;

import dormitory.model.Bill;
import dormitory.storage.BillStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class BillService {

    private final List<Bill> bills = new ArrayList<>();
    private final BillStorage billStorage = new BillStorage();

    /**
     * 添加账单。宿舍号重复时返回 false，保存失败时回滚并返回 false。
     */
    public boolean addBill(Bill bill) {
        if (bill == null || bill.getDormNumber() == null) {
            return false;
        }
        if (findBill(bill.getDormNumber()) != null) {
            return false;
        }
        bills.add(bill);
        if (!persistChanges()) {
            bills.remove(bills.size() - 1);
            return false;
        }
        return true;
    }

    /**
     * 按原宿舍号更新账单，新账单可以更换宿舍号，但不能与已有宿舍号重复。
     */
    public boolean updateBill(String dormNumber, Bill newBill) {
        if (dormNumber == null || newBill == null || newBill.getDormNumber() == null) {
            return false;
        }
        int index = indexOf(dormNumber);
        if (index < 0) {
            return false;
        }
        if (!Objects.equals(dormNumber, newBill.getDormNumber())
                && findBill(newBill.getDormNumber()) != null) {
            return false;
        }
        Bill oldBill = bills.get(index);
        bills.set(index, newBill);
        if (!persistChanges()) {
            bills.set(index, oldBill);
            return false;
        }
        return true;
    }

    /**
     * 按宿舍号查询，未找到返回 null。
     */
    public Bill findBill(String dormNumber) {
        int index = indexOf(dormNumber);
        return index < 0 ? null : bills.get(index);
    }

    /**
     * 获取全部账单的副本。
     */
    public List<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    /**
     * 统计全部账单的电费合计。
     */
    public double getTotalFee() {
        BigDecimal total = BigDecimal.ZERO;
        for (Bill bill : bills) {
            total = total.add(BigDecimal.valueOf(bill.getElectricityFee()));
        }
        return total.doubleValue();
    }

    /**
     * 按电费排序并返回新列表，true 升序，false 降序。
     */
    public List<Bill> sortByFee(boolean ascending) {
        List<Bill> sorted = new ArrayList<>(bills);
        Comparator<Bill> comparator = Comparator.comparingDouble(Bill::getElectricityFee);
        sorted.sort(ascending ? comparator : comparator.reversed());
        return sorted;
    }

    /**
     * 从 JSON 文件加载账单；读取失败时保留当前列表并在控制台提示。
     */
    public void loadBills() {
        try {
            List<Bill> loaded = billStorage.load();
            bills.clear();
            bills.addAll(loaded);
        } catch (IOException e) {
            System.err.println("加载账单失败: " + e.getMessage());
        }
    }

    /**
     * 保存账单；失败时在控制台提示。
     */
    public void saveBills() {
        persistChanges();
    }

    private int indexOf(String dormNumber) {
        for (int i = 0; i < bills.size(); i++) {
            if (Objects.equals(bills.get(i).getDormNumber(), dormNumber)) {
                return i;
            }
        }
        return -1;
    }

    private boolean persistChanges() {
        try {
            billStorage.save(bills);
            return true;
        } catch (IOException e) {
            System.err.println("保存账单失败: " + e.getMessage());
            return false;
        }
    }
}
