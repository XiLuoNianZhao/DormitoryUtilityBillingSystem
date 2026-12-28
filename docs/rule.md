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
├── Main.java             负责人
├── model/
│   └── Bill.java         负责人
├── ui/
│   ├── MainFrame.java        前端
│   └── BillDialog.java       前端
├── service/
│   └── BillService.java      后端
└── storage/
    └── BillStorage.java      后端
```

XiLuoNianZhao在 `Main` 中创建一个 `BillService`，调用 `loadBills()` 后传给 `MainFrame`。窗口由 `Main` 显示。
`Bill` 由XiLuoNianZhao维护，修改时传入新对象。电费四舍五入保留两位小数。

Gson 依赖位于 `lib/gson-2.15.0.jar`，由负责人统一配置。

data/sample-bills.json  →  提交 Git

data/bills.json         →  不提交 Git

## 三、统一数据类 Bill

| 字段名 | 类型 | 含义 |
|---|---|---|
| dormNumber | String | 宿舍号 |
| lastReading | double | 上月读数 |
| currentReading | double | 本月读数 |
| unitPrice | double | 单价 |

### 构造方法

```java
Bill(String dormNumber, double lastReading, double currentReading, double unitPrice) {}
```

### 公共方法

```java
String getDormNumber() {}       // 获取宿舍号
double getLastReading() {}      // 获取上月读数
double getCurrentReading() {}   // 获取本月读数
double getUnitPrice() {}        // 获取单价
double getConsumption() {}      // 获取用电量
double getElectricityFee() {}   // 获取电费
```

## 四、后端公共方法 BillService

```java
boolean addBill(Bill bill) {}
// 添加账单

boolean updateBill(String dormNumber, Bill newBill) {}
// 修改账单，传入原宿舍号和新账单

Bill findBill(String dormNumber) {}
// 查询账单，未找到返回 null

List<Bill> getAllBills() {}
// 获取全部账单

double getTotalFee() {}
// 获取本月总电费

List<Bill> sortByFee(boolean ascending) {}
// 按电费排序，true 升序，false 降序

void loadBills() {}
// 加载数据

void saveBills() {}
// 保存数据
```

添加和修改成功返回 true，失败返回 false，由后端自动保存数据。

## 五、前端 MainFrame

统一构造方法：

```java
public MainFrame(BillService billService) {}
```

通过传入的 BillService 对象调用后端方法。

表格列顺序：

| 宿舍号 | 上月读数 | 本月读数 | 单价 | 用电量 | 电费 |
|---|---|---|---|---|---|

其他界面布局及内部方法由前端自行设计。

## 六、数据格式

文件名：sample-bills.json

```json
[
  {
    "dormNumber": "A101",
    "lastReading": 100.0,
    "currentReading": 180.0,
    "unitPrice": 0.6
  }
]
```

用电量和电费由程序自动计算。

## 七、协作要求

- 只修改自己负责的模块。
- 不得擅自修改公共字段、方法名称、参数及返回类型。
- 内部方法及具体实现自行决定。
- 新增依赖或修改公共接口前联系负责人。
- 在自己的分支上开发，统一由负责人合并至 master。
- 使用 AI 辅助开发时，请将本文件一并提供。