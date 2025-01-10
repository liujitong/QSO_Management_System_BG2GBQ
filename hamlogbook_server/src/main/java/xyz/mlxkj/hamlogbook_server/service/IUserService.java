package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
public interface IUserService extends IService<User> {

    Result getEmailCode(String email);

    Result register(String username,String email, String password, String code, String nickname);

    Result getPublicKey();

    Result login(String username, String password);

    Result getList(Integer currentPage, Integer pageSize, String userId);

    Result update(User user);

    Result add(User user);

    Result getAllUser();

    Result getNormalUser();
}
