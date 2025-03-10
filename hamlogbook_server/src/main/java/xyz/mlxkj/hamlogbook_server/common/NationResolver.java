import xyz.mlxkj.hamlogbook_server.common.CallsignToCountryMapper;

import java.io.IOException;
import java.util.HashMap;
// 建立国家名称和简称映射表

public class NationReslover {
    private HashMap<String, String> nationMap = new HashMap<String, String>();

    // 初始化国家名称和简称映射表
  public NationReslover() {
    nationMap.put("China","CN");
    nationMap.put("United States","US");
    nationMap.put("Thailand","TH");
    nationMap.put("Japan","JP");
  }
  public String resolveCallsignToString(String callsign)
  {
    //首先CallsignToCountryMapper类中的方法需要调用，但是该类并没有实例化，所以需要实例化
      CallsignToCountryMapper callsignToCountryMapper = null;
      try {
          callsignToCountryMapper = new CallsignToCountryMapper("cty.dat");
      } catch (IOException e) {
          throw new RuntimeException(e);
      }
      //调用CallsignToCountryMapper类中的方法
    String country = callsignToCountryMapper.getCountry(callsign);
    //调用国家名称和简称映射表
    return nationMap.get(country);
  }
  
}
