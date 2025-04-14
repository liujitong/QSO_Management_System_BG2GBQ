package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.dao.StationMapper;
import xyz.mlxkj.hamlogbook_server.model.Station;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/statistic")
public class StatisticController {
    @Autowired
    private LogMapper logMapper;
    @Autowired
    private StationMapper stationMapper;
    @GetMapping("/getStatisticAdmin")
    public Result getStatisticAdmin() {
//        获取管理员统计信息，用一个map来充当返回字段
     Map<String, Object> map = new HashMap<>();
//        获取已发卡的数量，统计log表中的数据
       long  num = logMapper.getCountByQslSend();
//       导入map中
        map.put("qslSend", num);
//        获取已收卡的数量，统计log表中的数据
        long num2 = logMapper.getCountByQslRecv();
//        导入map中
        map.put("qslRecv", num2);
//        qslsign
        long num3 = logMapper.getCountByQslSign();
//        qslnosignbutsend
        long num4 = logMapper.getCountByQslNoSign();
//        写入map
        map.put("qslSign", num3);
        map.put("qslNoSignButSend", num4);
//        按照台站统计
        String[] stations = stationMapper.getAllStation();
//        设置一个map来存储台站的数量
        Map<String, Long> stationMap = new HashMap<>();
        for(String station : stations){
//            分开获取台站名称和台站ID，concat(stationid, ' ',stationname)
            String id = station.split(" ")[0];
            String name = station.split(" ")[1];

            long num5 = logMapper.getCountByStation(Integer.parseInt(id));
//            将台站名称和通联数量存入map中
            stationMap.put(name, num5);
        }
//        将台站的通联数量存入map中
        map.put("station", stationMap);
//        统计本月和上月的通联数量
        //获取本月的通联数量
        long num7 = logMapper.getCountQsoThisMonth();
//        获取上月的通联数量
        long num8 = logMapper.getCountQsoLastMonth();
//        获取今年的通联数量
        long num9 = logMapper.getCountQsoThisYear();
//        获取去年的通联数量
        long num10 = logMapper.getCountQsoLastYear();
//        将本月和上月的通联数量存入map中
        map.put("thisMonth", num7);
        map.put("lastMonth", num8);
        map.put("thisYear", num9);
        map.put("lastYear", num10);
        return Result.success(map);
    }
}
