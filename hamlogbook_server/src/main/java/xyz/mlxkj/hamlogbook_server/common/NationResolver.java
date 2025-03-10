package xyz.mlxkj.hamlogbook_server.common;

import java.io.IOException;
import java.util.HashMap;

public class NationResolver {
    private HashMap<String, String> nationMap = new HashMap<String, String>();

    // 初始化国家名称和简称映射表
  public NationResolver() {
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
      //特别行政区
      nationMap.put("Hong Kong China", "HK");
      nationMap.put("Macao", "MO");
      //其他国家
      nationMap.put("European Russia", "RU");
      nationMap.put("United States","US");
      nationMap.put("Thailand","TH");
      nationMap.put("Japan","JP");
  }
  public String resolveCallsignToString(String callsign)
  {
    //首先CallsignToCountryMapper类中的方法需要调用，但是该类并没有实例化，所以需要实例化
      CallsignToCountryMapper callsignToCountryMapper = null;
      try {
          callsignToCountryMapper = new CallsignToCountryMapper("src/main/java/xyz/mlxkj/hamlogbook_server/common/cty.txt");
      } catch (IOException e) {
          throw new RuntimeException(e);
      }
      //调用CallsignToCountryMapper类中的方法
    String country = callsignToCountryMapper.getCountry(callsign);
    //调用国家名称和简称映射表
    return nationMap.get(country);
  }
}
