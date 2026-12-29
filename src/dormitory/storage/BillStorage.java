package dormitory.storage;

import dormitory.Main;
import dormitory.model.Bill;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 读写本地 JSON 文件
 *
 * 手写序列化，不依赖第三方库（省的配 classpath）。
 * 格式与 docs/rule.md 里约定的一致。
 */
public class BillStorage {

    /**
     * 从 JSON 文件读取全部账单；文件不存在时返回空列表
     */
    public List<Bill> load() throws IOException {
        File file = Main.getDataPath();
        if (!file.exists()) {
            return new ArrayList<>();
        }

        String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        List<Bill> list = new ArrayList<>();

        int pos = 0;
        while (true) {
            int start = text.indexOf('{', pos);
            if (start < 0) {
                break;
            }
            int end = text.indexOf('}', start);
            if (end < 0) {
                break;
            }

            Map<String, String> fields = parseFields(text.substring(start + 1, end));
            pos = end + 1;

            String dormNumber = fields.get("dormNumber");
            if (dormNumber == null) {
                continue;
            }

            list.add(new Bill(
                    dormNumber,
                    toDouble(fields.get("lastElectricityReading")),
                    toDouble(fields.get("currentElectricityReading")),
                    toDouble(fields.get("electricityPrice")),
                    toDouble(fields.get("lastWaterReading")),
                    toDouble(fields.get("currentWaterReading")),
                    toDouble(fields.get("waterPrice"))
            ));
        }
        return list;
    }

    /**
     * 将全部账单写入 JSON 文件
     */
    public void save(List<Bill> bills) throws IOException {
        File file = Main.getDataPath();
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < bills.size(); i++) {
            Bill b = bills.get(i);
            sb.append("  {\n");
            sb.append("    \"dormNumber\": \"").append(escape(b.getDormNumber())).append("\",\n");
            sb.append("    \"lastElectricityReading\": ").append(b.getLastElectricityReading()).append(",\n");
            sb.append("    \"currentElectricityReading\": ").append(b.getCurrentElectricityReading()).append(",\n");
            sb.append("    \"electricityPrice\": ").append(b.getElectricityPrice()).append(",\n");
            sb.append("    \"lastWaterReading\": ").append(b.getLastWaterReading()).append(",\n");
            sb.append("    \"currentWaterReading\": ").append(b.getCurrentWaterReading()).append(",\n");
            sb.append("    \"waterPrice\": ").append(b.getWaterPrice()).append("\n");
            sb.append("  }");
            if (i < bills.size() - 1) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("]\n");

        Files.write(file.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** 把一段 "key: value, key: value" 解析成 Map（本项目的 JSON 只有单层字段） */
    private Map<String, String> parseFields(String block) {
        Map<String, String> map = new HashMap<>();
        for (String part : block.split(",")) {
            int colon = part.indexOf(':');
            if (colon < 0) {
                continue;
            }
            String key = part.substring(0, colon).trim().replace("\"", "");
            String value = part.substring(colon + 1).trim().replace("\"", "");
            map.put(key, value);
        }
        return map;
    }

    private double toDouble(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
