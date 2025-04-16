package xyz.mlxkj.hamlogbook_server.controller;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.CallsignToCountryMapper;
import xyz.mlxkj.hamlogbook_server.common.NationResolver;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.*;
import xyz.mlxkj.hamlogbook_server.model.Device;
import xyz.mlxkj.hamlogbook_server.model.Freq;
import xyz.mlxkj.hamlogbook_server.model.Station;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/statistic")
public class StatisticController {
    @Autowired
    private LogMapper logMapper;
    @Autowired
    private StationMapper stationMapper;
    @Autowired
    private FreqMapper freqMapper;
    @Autowired
    private DeviceMapper deviceMapper;
    @Autowired
    private CallsignlinkMapper callsignlinkMapper;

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
        Station[] stations = stationMapper.getAllStationObject();
//        设置一个map来存储台站的数量
        Map<String, Long> stationMap = new HashMap<>();
        for(Station station : stations){
//            分开获取台站名称和台站ID，concat(stationid, ' ',stationname)
            String id = station.getStationid().toString();
            String name = station.getStationname();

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
//          获取频率列表
        Freq[] frequencyList = freqMapper.getAllFrequency();
//        获取频率的QSO数量
        Map<String, Long> freqMap = new HashMap<>();
        for (Freq freq : frequencyList) {
            String frequency = freq.getName();
            long num11 = logMapper.getCountByFreq(frequency);
            freqMap.put(frequency, num11);
        }
//        将频率的QSO数量存入map中
        map.put("frequency", freqMap);
//        不同设备的QSO数量
        Device[] devices = deviceMapper.getAllDevice();
//        获取设备的QSO数量
        Map<String, Long> deviceMap = new HashMap<>();
        for (Device device : devices) {
            String deviceName = device.getDeviceName();
            long num12 = logMapper.getCountByDevice(device.getDno());
            deviceMap.put(deviceName, num12);
        }
//        将设备的QSO数量存入map中
        map.put("device", deviceMap);
//        通联总数
        long num13 =logMapper.getCountAll();
//        将通联总数存入map中
        map.put("qsoTotal", num13);
        return Result.success(map);
    }
//    获取地图数据
    @GetMapping("/getStatisticMapData")
    public Result getStatisticMapData() throws IOException {
        // 获取所有呼号
        String[] callsigns = logMapper.getAllCallsign();

        // 使用 ConcurrentHashMap 确保线程安全
        Map<String, Long> callsignMap = new ConcurrentHashMap<>();

        // 创建 NationResolver 实例
        NationResolver nationResolver = new NationResolver();

        // 使用并行流处理
        Arrays.stream(callsigns).parallel().forEach(callsign -> {
            // 解析呼号对应的国家或省份
            String location = nationResolver.resolveCallsignToStringWithoutTable(callsign);

            // 更新计数
            callsignMap.merge(location, 1L, Long::sum);
        });

        // 返回结果
        return Result.success(callsignMap);
    }
//    普通用户获取数据，获取里的token
    @GetMapping("/getStatisticDataUser")
   public Result getStatisticDataUser(@Param("callsign") String callsign, @RequestHeader("token") String token) {
//        解析token
        JwtUtil jwtUtil = new JwtUtil();
        Map<String, Object> map = new HashMap<>();
        String userid=jwtUtil.parseToken(token).get("userid");
//        调用callsignLink查询该userid下是否有该呼号
        String callsignLink = callsignlinkMapper.getCallsignByUserIdAndCallsign(userid, callsign);
        if (callsignLink == null) {
            return Result.fail("该用户没有该呼号");
        } else {
            // 获取该呼号的收发签收数目
            long num = logMapper.getSendNoSignCount(callsign);
            map.put("qslSendNoSign", num);
            long num2 = logMapper.getRecvCount(callsign);
            map.put("qslRecv", num2);
            long num3 = logMapper.getSignCount(callsign);
            map.put("qslSign", num3);
        }
//        获取该呼号的QSO数量
        long num =logMapper.getCountByCallsign(callsign);
        map.put("qsoTotal", num);
        return Result.success(map);

    }
}
