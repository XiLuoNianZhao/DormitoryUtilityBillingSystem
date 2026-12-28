package dormitory.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Bill {
    
    // 宿舍号
    private final String dormNumber;
    // 上月电表读数
    private final double lastElectricityReading;
    // 本月电表读数
    private final double currentElectricityReading;
    // 电费单价
    private final double electricityPrice;
//    // 上月水表读数
//    private final double lastWaterReading;
//    // 本月水表读数
//    private final double currentWaterReading;
//    // 水费单价
//    private final double waterPrice;


    public Bill(String dormNumber, double lastElectricityReading, double currentElectricityReading, double electricityPrice) {
        this.dormNumber = dormNumber;
        this.lastElectricityReading = lastElectricityReading;
        this.currentElectricityReading = currentElectricityReading;
        this.electricityPrice = electricityPrice;
    }

    public String getDormNumber() {
        return dormNumber;
    }

    public double getLastElectricityReading() {
        return lastElectricityReading;
    }

    public double getCurrentElectricityReading() {
        return currentElectricityReading;
    }

    public double getElectricityPrice() {
        return electricityPrice;
    }

    /**
     * 获取用电量
     */
    public double getConsumption() {
        return BigDecimal.valueOf(currentElectricityReading)
                .subtract(BigDecimal.valueOf(lastElectricityReading))
                .doubleValue();
    }

    /**
     * 获取电费
     */
    public double getElectricityFee() {
        return BigDecimal.valueOf(getConsumption())
                .multiply(BigDecimal.valueOf(electricityPrice))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
