package dormitory.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import dormitory.Main;
import dormitory.model.Bill;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class BillStorage {

    private static final Type BILL_LIST_TYPE = new TypeToken<List<Bill>>() {
    }.getType();

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final File dataFile = Main.getDataPath();

    /**
     * 从 JSON 文件读取全部账单。文件不存在时返回空列表。
     */
    public List<Bill> load() throws IOException {
        if (!dataFile.exists()) {
            return new ArrayList<>();
        }
        try (Reader reader = Files.newBufferedReader(dataFile.toPath(), StandardCharsets.UTF_8)) {
            List<Bill> bills = gson.fromJson(reader, BILL_LIST_TYPE);
            return bills == null ? new ArrayList<>() : bills;
        } catch (JsonParseException e) {
            throw new IOException("账单数据文件格式错误: " + dataFile, e);
        }
    }

    /**
     * 将全部账单写入 JSON 文件。
     */
    public void save(List<Bill> bills) throws IOException {
        File parent = dataFile.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }
        try (Writer writer = Files.newBufferedWriter(dataFile.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson(bills == null ? new ArrayList<>() : bills, BILL_LIST_TYPE, writer);
        }
    }
}
