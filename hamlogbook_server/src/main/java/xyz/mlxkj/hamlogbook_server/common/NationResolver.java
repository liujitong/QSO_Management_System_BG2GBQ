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
            Locale locale = new Locale.Builder().setRegion(isoCode).build();
            String countryName = locale.getDisplayCountry(Locale.ROOT); // 英文国家名
            if (!countryName.isEmpty()) {
                countryToIsoMap.put(countryName.toUpperCase(), isoCode);
            }
        }
// 补充中国所有省级行政区至 CN 的映射
        countryToIsoMap.put("BEIJING CHINA", "CN");
        countryToIsoMap.put("SHANGHAI CHINA", "CN");
        countryToIsoMap.put("TIANJIN CHINA", "CN");
        countryToIsoMap.put("CHONGQING CHINA", "CN");
        countryToIsoMap.put("HEBEI CHINA", "CN");
        countryToIsoMap.put("SHANXI CHINA", "CN");
        countryToIsoMap.put("LIAONING CHINA", "CN");
        countryToIsoMap.put("JILIN CHINA", "CN");
        countryToIsoMap.put("HEILONGJIANG CHINA", "CN");
        countryToIsoMap.put("JIANGSU CHINA", "CN");
        countryToIsoMap.put("ZHEJIANG CHINA", "CN");
        countryToIsoMap.put("ANHUI CHINA", "CN");
        countryToIsoMap.put("FUJIAN CHINA", "CN");
        countryToIsoMap.put("JIANGXI CHINA", "CN");
        countryToIsoMap.put("SHANDONG CHINA", "CN");
        countryToIsoMap.put("HENAN CHINA", "CN");
        countryToIsoMap.put("HUBEI CHINA", "CN");
        countryToIsoMap.put("HUNAN CHINA", "CN");
        countryToIsoMap.put("GUANGDONG CHINA", "CN");
        countryToIsoMap.put("HAINAN CHINA", "CN");
        countryToIsoMap.put("SICHUAN CHINA", "CN");
        countryToIsoMap.put("GUIZHOU CHINA", "CN");
        countryToIsoMap.put("YUNNAN CHINA", "CN");
        countryToIsoMap.put("SHAANXI CHINA", "CN");
        countryToIsoMap.put("GANSU CHINA", "CN");
        countryToIsoMap.put("QINGHAI CHINA", "CN");
        countryToIsoMap.put("TAIWAN CHINA", "CN");
        countryToIsoMap.put("NEIMENGGU CHINA", "CN");
        countryToIsoMap.put("GUANGXI CHINA", "CN");
        countryToIsoMap.put("XIZANG CHINA", "CN");
        countryToIsoMap.put("NINGXIA CHINA", "CN");
        countryToIsoMap.put("XINJIANG CHINA", "CN");
        countryToIsoMap.put("TAIWAN CHINA", "CN");
        countryToIsoMap.put("HONG KONG CHINA", "HK");
        countryToIsoMap.put("MACAU", "MO");

        // 补充特殊地区或非标准名称映射
        countryToIsoMap.put("MACAO", "MO");
        countryToIsoMap.put("VIENNA INTL CTR","AT");
        countryToIsoMap.put("NORTH KOREA", "KP");
        countryToIsoMap.put("REPUBLIC OF KOREA", "KR");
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
        countryToIsoMap.put("CHINA", "CN");
        countryToIsoMap.put("EUROPEAN RUSSIA", "RU");
        countryToIsoMap.put("ASIATIC RUSSIA", "RU");
        countryToIsoMap.put("ENGLAND", "GB");//英格兰
        // Fed. Rep. of Germany
        countryToIsoMap.put("FED. REP. OF GERMANY", "DE");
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
