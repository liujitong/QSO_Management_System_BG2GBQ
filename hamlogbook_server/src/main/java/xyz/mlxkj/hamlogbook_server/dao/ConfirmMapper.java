package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import xyz.mlxkj.hamlogbook_server.model.Confirm;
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
public interface ConfirmMapper extends BaseMapper<Confirm> {

    @Update("update confirm set card_need = #{cardNeedStatus} where logid = #{id}")
    int updateCardNeed(@Param("id")String id, @Param("cardNeedStatus")String cardNeedStatus);
}
