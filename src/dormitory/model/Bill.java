package dormitory.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Bill {
    
    // 宿舍号
    private final String dormNumber;
    // 上月度数
    private final double lastReading;
    // 本月度数
    private final double currentReading;
    // 单价
    private final double unitPrice;

    public Bill(String dormNumber, double lastReading, double currentReading, double unitPrice) {
        this.dormNumber = dormNumber;
        this.lastReading = lastReading;
        this.currentReading = currentReading;
        this.unitPrice = unitPrice;
    }

    public String getDormNumber() {
        return dormNumber;
    }

    public double getLastReading() {
        return lastReading;
    }

    public double getCurrentReading() {
        return currentReading;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    // 计算用电量
    public double getConsumption() {
        return BigDecimal.valueOf(currentReading)
                .subtract(BigDecimal.valueOf(lastReading))
                .doubleValue();
    }

    // 计算电费
    public double getElectricityFee() {
        return BigDecimal.valueOf(getConsumption())
                .multiply(BigDecimal.valueOf(unitPrice))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
