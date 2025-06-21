import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Locale;

public class NationResolver {
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final CallsignToCountryMapper callsignToCountryMapper;

    // 国家英文名 -> ISO 二字码 映射表（静态初始化）
    private static final Map<String, String> countryToIsoMap = new HashMap<>();

    static {
        for (String isoCode : Locale.getISOCountries()) {
            Locale locale = Locale.of("", isoCode);
            String countryName = locale.getDisplayCountry(Locale.ROOT); // 英文国家名
            if (!countryName.isEmpty()) {
                countryToIsoMap.put(countryName.toUpperCase(), isoCode);
            }
        }

        // 补充特殊地区或非标准名称映射
        countryToIsoMap.put("HONG KONG CHINA", "HK");
        countryToIsoMap.put("MACAO", "MO");
        countryToIsoMap.put("TAIWAN", "TW");
        countryToIsoMap.put("MACAU", "MO");
        countryToIsoMap.put("SOUTH KOREA", "KR");
        countryToIsoMap.put("NORTH KOREA", "KP");
        countryToIsoMap.put("RUSSIA", "RU");
        countryToIsoMap.put("UK", "GB");
        countryToIsoMap.put("USA", "US");
        countryToIsoMap.put("SRI LANKA", "LK");
        countryToIsoMap.put("IVORY COAST", "CI");
        countryToIsoMap.put("LAOS", "LA");
        countryToIsoMap.put("VATICAN", "VA");
        countryToIsoMap.put("BOLIVIA", "BO");
        countryToIsoMap.put("VENEZUELA", "VE");
        countryToIsoMap.put("IRAN", "IR");
        countryToIsoMap.put("SYRIA", "SY");
        countryToIsoMap.put("YEMEN", "YE");
        countryToIsoMap.put("PALESTINE", "PS");
        countryToIsoMap.put("VIETNAM", "VN");
        countryToIsoMap.put("TIBET", "CN");
        countryToIsoMap.put("TAIWAN PROVINCE OF CHINA", "TW");
        countryToIsoMap.put("CHINA", "CN");
        countryToIsoMap.put("EUROPEAN RUSSIA", "RU");
    }

    public NationResolver() throws IOException {
        this.callsignToCountryMapper = new CallsignToCountryMapper("cty.txt");
    }

    /**
     * 解析呼号为 ISO 二字码（使用 nationMap 手动映射）
     */
    public String resolveCallsignToString(String callsign) {
        try {
            String country = callsignToCountryMapper.getCountry(callsign);
            return getISOCode(country);
        } catch (IOException e) {
            throw new RuntimeException("Failed to resolve callsign: " + callsign, e);
        }
    }

    /**
     * 解析呼号为英文国家名（缓存优化版）
     */
    public String resolveCallsignToStringWithoutTable(String callsign) {
        return cache.computeIfAbsent(callsign, key -> {
            try {
                return callsignToCountryMapper.getCountry(key);
            } catch (IOException e) {
                throw new RuntimeException("Failed to resolve callsign: " + key, e);
            }
        });
    }

    /**
     * 将英文国家名转换为 ISO 二字码
     */
    public String getISOCode(String countryName) {
        if (countryName == null || countryName.trim().isEmpty()) {
            return null;
        }
        return countryToIsoMap.get(countryName.trim().toUpperCase());
    }

}
