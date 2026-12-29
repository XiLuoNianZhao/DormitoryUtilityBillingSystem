# 宿舍水电费登记系统

## 一、开发环境

- JDK 21
- IntelliJ IDEA
- Swing 图形界面
- Gson + JSON 数据存储
- UTF-8 编码

## 二、项目结构及分工

```text
src/dormitory/                负责人统筹
├── Main.java                负责人  启动程序、提供数据路径
├── model/
│   └── Bill.java            负责人  定义账单、计算用电量和电费
├── ui/
│   ├── MainFrame.java       前端    主窗口及账单表格
│   └── BillDialog.java      前端    录入和修改窗口
├── service/
│   └── BillService.java     后端    管理、查询、统计和排序账单
└── storage/
    └── BillStorage.java     后端    读写本地 JSON 文件
```

负责人在 `Main` 中创建一个 `BillService`，调用 `loadBills()` 后传给 `MainFrame`。窗口由 `Main` 显示。
`Bill` 由负责人维护，修改时传入新对象。电费四舍五入保留两位小数。

Gson 依赖位于 `lib/gson-2.15.0.jar`，由负责人统一配置。

### Main

下文的 `{}` 省略了方法实现，供组员核对名称、参数和返回类型。

```text
// 加载账单并显示主窗口
public static void main(String[] args) {}

// 返回 data/bills.json 对应的文件
public static File getDataPath() {}        
```

## 三、统一数据类 Bill

| 字段名                       | 类型 | 含义     |
|---------------------------|---|--------|
| dormNumber                | String | 宿舍号    |
| lastElectricityReading    | double | 上月电表读数 |
| currentElectricityReading | double | 本月电表读数 |
| electricityPrice          | double | 电费单价   |
| lastWaterReading    | double | 上月水表读数 |
| currentWaterReading | double | 本月水表读数 |
| waterPrice          | double | 水费单价   |

### 构造方法

```text
// 创建一条账单
Bill(String dormNumber, double lastElectricityReading, double currentElectricityReading, double electricityPrice,
                double lastWaterReading, double currentWaterReading, double waterPrice)
```

### 公共方法

```text
// 获取宿舍号
public String getDormNumber() {}

// 获取上月电表读数
public double getLastElectricityReading() {}

// 获取本月电表读数
public double getCurrentElectricityReading() {}

// 获取电费单价（元/度）
public double getElectricityPrice() {}      

// 计算用电量（度）
public double getConsumption() {}       

// 计算电费（元）
public double getElectricityFee() {}

// 获取上月水表读数
public double getLastWaterReading() {}

// 获取本月水表读数
public double getCurrentWaterReading() {}

// 获取水费单价（元/吨）
public double getWaterPrice() {}

// 计算水费（元）
public double getWaterFee() {}
```

## 四、后端公共方法 BillService

```text
// 添加账单
public boolean addBill(Bill bill) {}
                     
// 按原宿舍号更新账单
public boolean updateBill(String dormNumber, Bill newBill) {}

// 按宿舍号查询，未找到返回 null
public Bill findBill(String dormNumber) {}
      
// 获取全部账单
public List<Bill> getAllBills() {}
        
// 统计本月总电费
public double getTotalFee() {}
            
// 按电费排序，true 升序，false 降序
public List<Bill> sortByFee(boolean ascending) {}
        
// 加载账单
public void loadBills() {}   
                
// 保存账单
public void saveBills() {}
```

添加和修改成功返回 `true`，失败返回 `false`。成功后由后端自动保存，前端刷新表格。

### BillStorage（后端内部建议）

```text
// 从 JSON 文件读取全部账单
public List<Bill> load() throws IOException {}

// 将全部账单写入 JSON 文件
public void save(List<Bill> bills) throws IOException {}
```

## 五、前端 MainFrame

```text
// 接收 Main 传入的账单服务
public MainFrame(BillService billService) {}
```

主窗口通过同一个 `BillService` 对象调用后端方法。表格列顺序如下。

| 宿舍号 | 用电量 | 电费    | 用水量 | 水费    | 合计    |
|---|-----|-------|-----|-------|-------|
| A101 | 80  | 48.00 | 15  | 37.50 | 85.50 |

录入和修改窗口再展示详细信息。

| 项目 | 上月读数 | 本月读数 | 单价   |
|----|------|------|------|
| 电表 | 100  | 180  | 0.60 |
| 水表 | 20   | 35   | 2.50 |

### MainFrame 内部方法建议

```text
// 初始化主界面
private void initUI() {}

// 用传入的账单列表刷新表格
private void refreshTable(List<Bill> bills) {}

// 打开录入窗口，确认后调用 addBill
private void addBill() {}                       

// 修改选中行，确认后调用 updateBill
private void editBill() {}

// 按宿舍号查询并显示结果
private void searchBill() {}

// 显示全部账单
private void showAllBills() {}
       
// 显示本月总电费
private void showTotalFee() {}

// 显示按电费排序的账单
private void sortBills(boolean ascending) {}
```

### BillDialog（前端内部建议）

```text
// original 为 null 时录入，否则修改
public BillDialog(JFrame owner, Bill original) {}

// 初始化表单
private void initUI() {}

// 填入原账单信息
private void fillForm(Bill original) {}

// 确认输入
private void confirm() {}

// 取消操作
private void cancel() {}

// 返回新账单，取消时返回 null
public Bill getResult() {}
```

## 六、数据格式

统一通过 `Main.getDataPath()` 获取文件。运行 JAR 时，`data/bills.json` 位于 JAR 同级的 `data` 文件夹中。运行 IDEA 项目时，路径相对于工作目录。

```json
[
  {
    "dormNumber": "A101",
    "lastElectricityReading": 100.0,
    "currentElectricityReading": 180.0,
    "electricityPrice": 0.6

  }
]
```

用电量和电费，用水量和水费由程序自动计算。

## 七、协作要求

- 只修改自己负责的模块。
- 不得擅自修改公共字段、方法名称、参数及返回类型。
- 内部方法及具体实现自行决定。
- 新增依赖或修改公共接口前联系负责人。
- 在自己的分支上开发，统一由负责人合并至 master。
- 使用 AI 辅助开发时，请将本文件一并提供。
