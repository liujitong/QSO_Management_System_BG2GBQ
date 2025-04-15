package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.Station;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Mapper
public interface StationMapper extends BaseMapper<Station> {

    @Select("select concat(stationid, ' ',stationname) as stationinfo from station")
    String[] getAllStation();
//    获取station类对象
    @Select("select * from station ")
    Station[] getAllStationObject();
}
