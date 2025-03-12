package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import xyz.mlxkj.hamlogbook_server.model.Card;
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
public interface CardMapper extends BaseMapper<Card> {

    @Update("update card set send = #{number} where callsign = #{call}")
    int updateSend(@Param("call") String call, @Param("number")  String number);
}
