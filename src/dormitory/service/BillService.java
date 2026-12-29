package dormitory.service;

import dormitory.model.Bill;
import dormitory.storage.BillStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 账单服务：管理、查询、统计和排序账单
 *
 * 按 docs/rule.md 的公共方法签名实现，方便前端先跑起来验证。
 */
public class BillService {

    private final List<Bill> bills = new ArrayList<>();
    private final BillStorage storage = new BillStorage();

    /** 添加账单，宿舍号重复返回 false */
    public boolean addBill(Bill bill) {
        if (bill == null) {
            return false;
        }
        if (findBill(bill.getDormNumber()) != null) {
            return false;
        }
        bills.add(bill);
        saveBills();
        return true;
    }

    /** 按原宿舍号更新账单 */
    public boolean updateBill(String dormNumber, Bill newBill) {
        if (dormNumber == null || newBill == null) {
            return false;
        }
        int index = indexOf(dormNumber);
        if (index < 0) {
            return false;
        }
        if (!dormNumber.equals(newBill.getDormNumber())
                && findBill(newBill.getDormNumber()) != null) {
            return false;
        }
        bills.set(index, newBill);
        saveBills();
        return true;
    }

    /** 按宿舍号查询，未找到返回 null */
    public Bill findBill(String dormNumber) {
        int index = indexOf(dormNumber);
        return index < 0 ? null : bills.get(index);
    }

    /** 获取全部账单 */
    public List<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    /** 统计本月总电费 */
    public double getTotalFee() {
        double total = 0;
        for (Bill bill : bills) {
            total += bill.getElectricityFee();
        }
        return total;
    }

    /** 按电费排序，true 升序，false 降序 */
    public List<Bill> sortByFee(boolean ascending) {
        List<Bill> copy = new ArrayList<>(bills);
        Comparator<Bill> comparator = Comparator.comparingDouble(Bill::getElectricityFee);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        copy.sort(comparator);
        return copy;
    }

    /** 加载账单 */
    public void loadBills() {
        try {
            List<Bill> loaded = storage.load();
            bills.clear();
            bills.addAll(loaded);
        } catch (Exception ignored) {
            // 文件不存在或解析失败：按空数据继续
        }
    }

    /** 保存账单 */
    public void saveBills() {
        try {
            storage.save(bills);
        } catch (Exception ignored) {
            // 保存失败不影响本次操作
        }
    }

    private int indexOf(String dormNumber) {
        if (dormNumber == null) {
            return -1;
        }
        for (int i = 0; i < bills.size(); i++) {
            if (bills.get(i).getDormNumber().equals(dormNumber)) {
                return i;
            }
        }
        return -1;
    }
}
