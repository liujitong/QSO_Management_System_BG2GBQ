package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import xyz.mlxkj.hamlogbook_server.model.Log;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
@Mapper
public interface LogMapper extends BaseMapper<Log> {


    @Update("update log set qsl_send = #{number} where id = #{id}")
    int updateQSL_Send(@Param("id") String id, @Param("number") String number);
    @Update("update log set qsl_receive = #{number} where id = #{id}")
    int updateQSL_Recv(@Param("id") String id, @Param("number") String number);

    @Update("update log set qsl_send = #{number} where callsign = #{callsign} and qsl_send = '1'")
    int updateQSL_Send_callsign(@Param("callsign") String callsign,@Param("number") String number);

    @Update("update log set qsl_receive = #{number} where callsign = #{callsign} and qsl_receive = '0'")
    int updateQSL_Recv_callsign(@Param("callsign") String callsign,@Param("number") String number);

//    命名问题，应该是未发送和未接受的数目
    @Select("select count(*) from log where callsign = #{callsign} and qsl_send =  '1' ")
    int hassend(String callsign);

    @Select("select count(*) from log where callsign = #{callsign} and qsl_receive = '0'")
    int hasrecv(String callsign);

    //    统计
    @Select("select count(*) from log where qsl_send IN (2, 3)")
    long getCountByQslSend();
    @Select("select count(*) from log where qsl_receive ='1'")
    long getCountByQslRecv();
    @Select("select count(*) from log where qsl_send = '3'")
    long getCountByQslSign();
    @Select("select count(*) from log where qsl_send = '2'")
    long getCountByQslNoSign();
    @Select("select count(*) from log where station= #{stationid}")
    long getCountByStation(@Param("stationid") Integer stationid);

//    获取本月所有QSO
@Select("select count(*) from log where time >= DATE_FORMAT(NOW(), '%Y-%m-01 00:00:00') and time <= LAST_DAY(NOW())")
    long getCountQsoThisMonth();
//    获取上月所有QSO
    @Select("select count(*) from log where time >= DATE_FORMAT(NOW() - INTERVAL 1 MONTH, '%Y-%m-01 00:00:00') and time <= LAST_DAY(NOW() - INTERVAL 1 MONTH)")
    long getCountQsoLastMonth();
//    获取今年所有QSO
    @Select("select count(*) from log where time >= DATE_FORMAT(NOW() ,'%Y-01-01 00:00:00') and time <= DATE_FORMAT(NOW() ,'%Y-12-31 23:59:59')")
    long getCountQsoThisYear();
//    获取去年所有QSO
    @Select("select count(*) from log where time >= DATE_FORMAT(NOW() - INTERVAL 1 YEAR ,'%Y-01-01 00:00:00') and time <= DATE_FORMAT(NOW() - INTERVAL 1 YEAR ,'%Y-12-31 23:59:59')")
    long getCountQsoLastYear();

    @Select("select callsign from log")
    String[] getAllCallsign();

    @Select("select count(*) from log where freq = #{i}")
    long getCountByFreq(@Param("i") String i);

    @Select("select count(*) from log where device_id = #{deviceid}")
    long getCountByDevice(@Param("deviceid") String deviceid);

    @Select("select count(*) from log")
    long getCountAll();

    @Select("select count(*) from log where callsign = #{callsign}")
    long getCountByCallsign(@Param("callsign")String callsign);

    @Select("select count(*) from log where callsign = #{callsign} and qsl_send = '3'")
    long getSignCount(@Param("callsign") String callsign);
    @Select("select count(*) from log where callsign = #{callsign} and qsl_send = '2'")
    long getSendNoSignCount(@Param("callsign") String callsign);
    @Select("select count(*) from log where callsign = #{callsign} and qsl_receive = '1'")
    long getRecvCount(@Param("callsign") String callsign);
}
