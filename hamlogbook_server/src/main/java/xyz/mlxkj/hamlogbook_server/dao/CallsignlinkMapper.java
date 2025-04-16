package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.Callsignlink;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
@Mapper
public interface CallsignlinkMapper extends BaseMapper<Callsignlink> {

    @Select("SELECT callsign FROM callsignlink WHERE userid = #{userid} AND callsign = #{callsign}")
    String getCallsignByUserIdAndCallsign(@Param("userid")String userid,@Param("callsign") String callsign);
}
