package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    //根据邮箱查询用户
    @Select("select * from user where email = #{email}")
    User selectByEmail(String email);

    @Select("select * from user where username = #{username}")
    User selectByUsername(String username);

    @Select("select * from user where nickname = #{nickname}")
    User selectByNickname(String nickname);

    @Select("select * from user where username = #{username} and password = #{password}")
    User selectByUsernameAndPassword(@Param("username") String username, @Param("password") String password);

    @Select("select * from user where userid = #{userid}")
    User selectByUserid(Integer userid);
}
