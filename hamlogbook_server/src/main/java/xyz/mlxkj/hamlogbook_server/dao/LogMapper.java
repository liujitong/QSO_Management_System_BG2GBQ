package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import xyz.mlxkj.hamlogbook_server.model.Log;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-03
 */
@Mapper
public interface LogMapper extends BaseMapper<Log> {

    // 根据时间查询
    @Select("select * from log where time between #{start} and #{end}")
    List<Log> selectByTime(@Param("start") String start, @Param("end") String end);

    // 根据呼号查询
    @Select("select * from log where Callsign = #{callsign}")
    List<Log> selectByCallsign(String callsign);

    // 将id的QSLno字段更新为qslCardNo
    @Update("update log set QSLno = #{qslCardNo} where id = #{id}")
    int updateQslNo(@Param("id") String id, @Param("qslCardNo") String qslCardNo);

    @Update("update log set QSL_mail_status = #{mailWay} where id = #{id}")
    int updateQslMailStatus(@Param("id") String id, @Param("mailWay") String mailWay);

    @Update("update log set QSL_status = #{number} where id = #{id}")
    int updateQslStatus(@Param("id") String id, @Param("number") String number);

    @Update("update log set QSL_status = #{number} where id = #{id}")
    void updateQSL_status(@Param("id")String id,@Param("number") String number);

    @Update("update log set QSL_recieve_status = #{number} where id = #{id}")
    int updateRecieveQslStatus(@Param("id")String id,@Param("number") String number);

    @Update("update log set QSL_mail_track = #{s} where id = #{id}")
    int updateQSLMailTrack(@Param("id") String id,@Param("s")  String s);
}
