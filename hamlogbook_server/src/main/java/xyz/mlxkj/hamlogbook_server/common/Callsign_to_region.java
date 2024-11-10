package xyz.mlxkj.hamlogbook_server.common;

public class Callsign_to_religon {
    static String Callsign_to_religon_function(String callsign) {
        //根据呼号查询国家，返回标准的二字母国家代码
        String religon = "";
        //判断呼号的前缀,根据cty.dat文件中的数据
        if(callsign.startsWith("B")){
            religon = "CN";
        }else if(callsign.startsWith("VR")){
            religon = "HK";
        }
        //返回国家代码
        return religon;
    }
}
