package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.Freq;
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
public interface FreqMapper extends BaseMapper<Freq> {

    @Select("SELECT * FROM freq WHERE name = #{name}")
    Freq selectByName(String name);

    @Select("SELECT * FROM freq WHERE name REGEXP '^[0-9]+(\\.[0-9]+)?$'")
    Freq[] getAllFrequency();

    // 获取所有频率信息（统计）
    @Select("SELECT * FROM freq ")
    Freq[] getAllFreqSta();
}
