package 呼号分析器;

import 呼号分析器.CallsignToCountryMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NationResolver {
        private HashMap<String, String> nationMap = new HashMap<String, String>();
    private final Map<String, String> cache = new ConcurrentHashMap<>();
    private final CallsignToCountryMapper callsignToCountryMapper;

        // 初始化国家名称和简称映射表
  public NationResolver() throws IOException {
      this.callsignToCountryMapper = new CallsignToCountryMapper("cty.txt");

      //中华人民共和国辖
      nationMap.put("BeiJing China", "CN");
      nationMap.put("ShangHai China", "CN");
      nationMap.put("TianJin China", "CN");
      nationMap.put("ChongQing China", "CN");
      nationMap.put("HeBei China", "CN");
      nationMap.put("HeNan China", "CN");
      nationMap.put("YunNan China", "CN");
      nationMap.put("LiaoNing China", "CN");
      nationMap.put("HeiLongJiang China", "CN");
      nationMap.put("HuNan China", "CN");
      nationMap.put("AnHui China", "CN");
      nationMap.put("ShanDong China", "CN");
      nationMap.put("XinJiang China", "CN");
      nationMap.put("JiangSu China", "CN");
      nationMap.put("ZheJiang China", "CN");
      nationMap.put("JiangXi China", "CN");
      nationMap.put("HuBei China", "CN");
      nationMap.put("GuangXi China", "CN");
      nationMap.put("GanSu China", "CN");
      nationMap.put("ShanXi China", "CN");
      nationMap.put("Inner Mongolia China", "CN");
      nationMap.put("ShaanXi China", "CN");
      nationMap.put("JiLin China", "CN");
      nationMap.put("FuJian China", "CN");
      nationMap.put("GuiZhou China", "CN");
      nationMap.put("GuangDong China", "CN");
      nationMap.put("QingHai China", "CN");
      nationMap.put("Tibet China", "CN");
      nationMap.put("SiChuan China", "CN");
      nationMap.put("NingXia China", "CN");
      nationMap.put("HaiNan China", "CN");
      nationMap.put("TaiWan China", "CN");
      nationMap.put("NeiMengGu China", "CN");
      //特别行政区
      nationMap.put("Hong Kong China", "HK");
      nationMap.put("Macao", "MO");
      //其他国家
      nationMap.put("Asiatic Russia", "RU");
      nationMap.put("European Russia", "RU");
      nationMap.put("United States","US");
      nationMap.put("Thailand","TH");
      nationMap.put("Japan","JP");
      nationMap.put("Vietnam","VN");
      nationMap.put("Republic of Korea","KR");
      nationMap.put("Greece","GR");
      nationMap.put("Australia","AU");
      nationMap.put("Slovenia","SI");
      nationMap.put("Austria", "AT");
      nationMap.put("Estonia", "EE");

//      联合国
      nationMap.put("Vienna Intl Ctr", "AT");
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
    return nationMap.get(country);
  }
      public String resolveCallsignToStringWithoutTable(String callsign) {
        // 检查缓存
        return cache.computeIfAbsent(callsign, key ->
                callsignToCountryMapper.getCountry(key)
        );
    }

}