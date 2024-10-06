package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.Qsl;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-05
 */
@Mapper
public interface QslMapper extends BaseMapper<Qsl> {
    @Select("select * from qsl where qslno = #{qslno}")
    Qsl selectByQslno(String qslno);
}
