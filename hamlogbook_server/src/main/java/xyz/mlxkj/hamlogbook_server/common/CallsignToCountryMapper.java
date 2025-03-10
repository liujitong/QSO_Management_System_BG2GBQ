import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CallsignToCountryMapper {
    private final Map<String, String> prefixToCountry = new HashMap<>();

    public CallsignToCountryMapper(String filePath) throws IOException {
        parseCtyFile(filePath);
    }

    private void parseCtyFile(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
        String currentCountry = null;
        List<String> currentPrefixes = new ArrayList<>();

        for (String line : lines) {
            if (line.startsWith("    ")) { // 次级前缀行（以4个空格开头）
                processSecondaryPrefixLine(line.trim(), currentPrefixes);
            } else if (!line.trim().isEmpty()) { // 新国家条目
                if (currentCountry != null) {
                    addPrefixesToMap(currentPrefixes, currentCountry);
                    currentPrefixes.clear();
                }
                currentCountry = extractCountryAndPrimaryPrefix(line, currentPrefixes);
            }
        }

        if (currentCountry != null) { // 处理最后一个国家
            addPrefixesToMap(currentPrefixes, currentCountry);
        }
    }

    private String extractCountryAndPrimaryPrefix(String line, List<String> prefixes) {
        String[] parts = line.split(":", -1); // 分割所有字段
        if (parts.length < 8) return null; // 格式错误则跳过

        String country = parts[0].trim();
        String mainPrefix = parts[7].trim();

        // 处理主前缀：移除末尾冒号/分号，分割斜杠
        mainPrefix = mainPrefix.replaceAll("[:;]$", "");
        String[] prefixParts = mainPrefix.split("/");
        if (prefixParts.length > 0 && !prefixParts[0].isEmpty()) {
            prefixes.add(prefixParts[0].toUpperCase());
        }

        return country;
    }

    private void processSecondaryPrefixLine(String line, List<String> prefixes) {
        String[] items = line.split(",");
        for (String item : items) {
            String prefix = processPrefixItem(item.trim());
            if (!prefix.isEmpty()) {
                prefixes.add(prefix);
            }
        }
    }

    private String processPrefixItem(String item) {
        // 移除特殊符号（如等号），分割斜杠，清理末尾非字母数字字符
        if (item.startsWith("=")) {
            item = item.substring(1);
        }
        String[] parts = item.split("/");
        String prefix = parts.length > 0 ? parts[0] : "";
        prefix = prefix.replaceAll("[^A-Za-z0-9]+$", ""); // 清理末尾符号
        return prefix.toUpperCase();
    }

    private void addPrefixesToMap(List<String> prefixes, String country) {
        for (String prefix : prefixes) {
            prefixToCountry.putIfAbsent(prefix, country); // 避免覆盖已有前缀
        }
    }

    public String getCountry(String callsign) {
        callsign = callsign.toUpperCase().trim();
        // 从最长到最短生成所有可能的前缀
        for (int len = callsign.length(); len > 0; len--) {
            String prefix = callsign.substring(0, len);
            if (prefixToCountry.containsKey(prefix)) {
                return prefixToCountry.get(prefix);
            }
        }
        return "Unknown"; // 未找到匹配
    }
    //通用调用方法
    public static String getCountryByCallsign(String callsign) {
// 获取当前正在运行的Java文件的路径
        String currentPath = System.getProperty("user.dir");

        try {
            CallsignToCountryMapper mapper = new CallsignToCountryMapper(currentPath+"\\common\\cty.txt");
            return mapper.getCountry(callsign);
        } catch (IOException e) {
            e.printStackTrace();
            return "Unknown";
        }
    }
    // 示例用法
    public static void main(String[] args) {
        // 获取当前运行路径
        System.out.println(getCountryByCallsign("XX9XX0"));
    }
}