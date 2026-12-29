package dormitory.service;

import dormitory.model.Bill;
import dormitory.storage.BillStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.ToDoubleFunction;

public class BillService {

    private final List<Bill> bills = new ArrayList<>();
    private final BillStorage billStorage = new BillStorage();

    public static String validateBill(Bill bill) {
        if (bill == null || bill.getDormNumber() == null || bill.getDormNumber().isBlank()) {
            return "宿舍号不能为空。";
        }
        double[] values = {
                bill.getLastElectricityReading(),
                bill.getCurrentElectricityReading(),
                bill.getElectricityPrice(),
                bill.getLastWaterReading(),
                bill.getCurrentWaterReading(),
                bill.getWaterPrice()
        };
        for (double value : values) {
            if (!Double.isFinite(value) || value < 0) {
                return "读数和单价必须是非负有限数值。";
            }
            if (value > 99999999) {
                return "读数和单价不能超过99999999。";
            }
        }
        if (bill.getCurrentElectricityReading() < bill.getLastElectricityReading()) {
            return "本月电表读数不能小于上月读数。";
        }
        if (bill.getCurrentWaterReading() < bill.getLastWaterReading()) {
            return "本月水表读数不能小于上月读数。";
        }
        return null;
    }

    /**
     * 添加账单。宿舍号重复时返回 false，保存失败时回滚并返回 false。
     */
    public boolean addBill(Bill bill) {
        if (validateBill(bill) != null) {
            return false;
        }
        if (findBill(bill.getDormNumber()) != null) {
            return false;
        }
        bills.add(bill);
        if (!saveBills()) {
            bills.remove(bills.size() - 1);
            return false;
        }
        return true;
    }

    /**
     * 按原宿舍号更新账单，新账单可以更换宿舍号，但不能与已有宿舍号重复。
     */
    public boolean updateBill(String dormNumber, Bill newBill) {
        if (dormNumber == null || validateBill(newBill) != null) {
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
        if (!saveBills()) {
            bills.set(index, oldBill);
            return false;
        }
        return true;
    }

    public boolean deleteBill(String dormNumber) {
        int index = indexOf(dormNumber);
        if (index < 0) {
            return false;
        }
        Bill oldBill = bills.remove(index);
        if (!saveBills()) {
            bills.add(index, oldBill);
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
    public double getTotalElectricityFee() {
        return sumFees(Bill::getElectricityFee);
    }

    /** 统计全部账单的水费合计。 */
    public double getTotalWaterFee() {
        return sumFees(Bill::getWaterFee);
    }

    /** 统计全部宿舍的水电费合计。 */
    public double getTotalUtilityFee() {
        return sumFees(Bill::getTotalFee);
    }

    private double sumFees(ToDoubleFunction<Bill> fee) {
        BigDecimal total = BigDecimal.ZERO;
        for (Bill bill : bills) {
            total = total.add(BigDecimal.valueOf(fee.applyAsDouble(bill)));
        }
        return total.doubleValue();
    }

    /**
     * 按电费排序并返回新列表，true 升序，false 降序。
     */
    public List<Bill> sortByElectricityFee(boolean ascending) {
        return sortedBills(Comparator.comparingDouble(Bill::getElectricityFee), ascending);
    }

    /** 按水费排序并返回新列表，true 升序，false 降序。 */
    public List<Bill> sortByWaterFee(boolean ascending) {
        return sortedBills(Comparator.comparingDouble(Bill::getWaterFee), ascending);
    }

    private List<Bill> sortedBills(Comparator<Bill> comparator, boolean ascending) {
        List<Bill> sorted = new ArrayList<>(bills);
        sorted.sort(ascending ? comparator : comparator.reversed());
        return sorted;
    }

    /**
     * 从 JSON 文件加载账单；读取失败时保留当前列表并在控制台提示。
     */
    public boolean loadBills() {
        try {
            List<Bill> loaded = billStorage.load();
            Set<String> dormNumbers = new HashSet<>();
            for (Bill bill : loaded) {
                if (validateBill(bill) != null) {
                    return false;
                }
                if (!dormNumbers.add(bill.getDormNumber())) {
                    return false;
                }
            }
            bills.clear();
            bills.addAll(loaded);
            return true;
        } catch (IOException e) {
            System.err.println("加载账单失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 保存账单；失败时在控制台提示。
     */
    private boolean saveBills() {
        try {
            billStorage.save(bills);
            return true;
        } catch (IOException e) {
            System.err.println("保存账单失败: " + e.getMessage());
            return false;
        }
    }

    private int indexOf(String dormNumber) {
        for (int i = 0; i < bills.size(); i++) {
            if (Objects.equals(bills.get(i).getDormNumber(), dormNumber)) {
                return i;
            }
        }
        return -1;
    }
    
}
