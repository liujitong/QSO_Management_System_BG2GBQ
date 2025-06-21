package xyz.mlxkj.hamlogbook_server.common;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NationResolver {
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final CallsignToCountryMapper callsignToCountryMapper;

    // 国家英文名 -> ISO Code 映射表
    private static final Map<String, String> countryToIsoMap = new HashMap<>();

    static {
        for (String isoCode : Locale.getISOCountries()) {
            Locale locale = new Locale("", isoCode);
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
    // 初始化国家名称和简称映射表
  public NationResolver() throws IOException {
      this.callsignToCountryMapper = new CallsignToCountryMapper("cty.txt");
  }


  public String resolveCallsignToString(String callsign)
  {
    //首先CallsignToCountryMapper类中的方法需要调用，但是该类并没有实例化，所以需要实例化
      CallsignToCountryMapper callsignToCountryMapper = null;
      try {
          callsignToCountryMapper = new CallsignToCountryMapper("cty.txt");
      } catch (IOException e) {
          throw new RuntimeException(e);
      }
      //调用CallsignToCountryMapper类中的方法
    String country = callsignToCountryMapper.getCountry(callsign);
    //调用国家名称和简称映射表
    return getIsoName(country);
  }

    private String getIsoName(String country) {
        if (country == null || country.trim().isEmpty()) {
            return null;
        }

        String upperCountry = country.trim().toUpperCase();
        return countryToIsoMap.get(upperCountry);
    }

    public String resolveCallsignToStringWithoutTable(String callsign) {
        // 检查缓存
        return cache.computeIfAbsent(callsign, key ->
                callsignToCountryMapper.getCountry(key)
        );
    }

}
