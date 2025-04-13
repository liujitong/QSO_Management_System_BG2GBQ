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

    @Select("select count(*) from log where callsign = #{callsign} and qsl_send =  '1' ")
    int hassend(String callsign);

    @Select("select count(*) from log where callsign = #{callsign} and qsl_receive = '0'")
    int hasrecv(String callsign);
}
