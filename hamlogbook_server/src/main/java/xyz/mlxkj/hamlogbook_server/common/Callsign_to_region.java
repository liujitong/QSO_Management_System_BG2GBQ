package xyz.mlxkj.hamlogbook_server.common;

public class Callsign_to_region {
    public static String Callsign_to_region_function(String callsign) {
        //根据呼号查询国家，返回标准的二字母国家代码
        String region= "";
        //判断呼号的前缀,根据cty.dat文件中的数据
        if(callsign.startsWith("B")){
            region = "CN";
            //中华人民共和国
        }else if(callsign.startsWith("VR")){
            region = "HK";
            //中华人民共和国香港特别行政区
        }else if(callsign.startsWith("XX9")) {
            region = "MO";
            //中华人民共和国澳门特别行政区
        }else if(callsign.matches("J[A-S][1-9].*")){
            region = "JP";
            //日本
        }else if(callsign.startsWith("R")){
            region = "RU";
            //俄罗斯
        }else if(callsign.matches("D[U-Z][1-9]")){
            region="PH";
            //菲律宾
        }
        //返回国家代码
        return region;
    }
}
