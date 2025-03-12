package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import xyz.mlxkj.hamlogbook_server.model.Mail;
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
public interface MailMapper extends BaseMapper<Mail> {
    @Update("update mail set mail_track = #{s} where logid = #{id}")
    int updateQSLMailTrack(@Param("id") int id, @Param("s")  String s);
}
