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
    // 上月水表读数
    private final double lastWaterReading;
    // 本月水表读数
    private final double currentWaterReading;
    // 水费单价
    private final double waterPrice;


    public Bill(String dormNumber, double lastElectricityReading, double currentElectricityReading, double electricityPrice,
                double lastWaterReading, double currentWaterReading, double waterPrice) {
        this.dormNumber = dormNumber;
        this.lastElectricityReading = lastElectricityReading;
        this.currentElectricityReading = currentElectricityReading;
        this.electricityPrice = electricityPrice;
        this.lastWaterReading = lastWaterReading;
        this.currentWaterReading = currentWaterReading;
        this.waterPrice = waterPrice;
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

    public double getLastWaterReading() {
        return lastWaterReading;
    }

    public double getCurrentWaterReading() {
        return currentWaterReading;
    }

    public double getWaterPrice() {
        return waterPrice;
    }

    /**
     * 获取用电量
     */
    public double getElectricityConsumption() {
        return BigDecimal.valueOf(currentElectricityReading)
                .subtract(BigDecimal.valueOf(lastElectricityReading))
                .doubleValue();
    }

    /**
     * 获取电费
     */
    public double getElectricityFee() {
        return BigDecimal.valueOf(getElectricityConsumption())
                .multiply(BigDecimal.valueOf(electricityPrice))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * 获取用水量
     */
    public double getWaterConsumption() {
        return BigDecimal.valueOf(currentWaterReading)
                .subtract(BigDecimal.valueOf(lastWaterReading))
                .doubleValue();
    }

    /**
     * 获取水费
     */
    public double getWaterFee() {
        return BigDecimal.valueOf(getWaterConsumption())
                .multiply(BigDecimal.valueOf(waterPrice))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * 获取水电费合计
     */
    public double getTotalFee() {
        return BigDecimal.valueOf(getElectricityFee())
                .add(BigDecimal.valueOf(getWaterFee()))
                .doubleValue();
    }
}
