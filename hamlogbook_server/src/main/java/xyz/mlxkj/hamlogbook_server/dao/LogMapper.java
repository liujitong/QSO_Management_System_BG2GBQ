package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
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

    //根据时间查询
    @Select("select * from log where time between #{start} and #{end}")
    List<Log> selectByTime(@Param("start")String start, @Param("end") String end);

    //根据呼号查询
    @Select("select * from log where Callsign = #{callsign}")
    List<Log> selectByCallsign(String callsign);


}
