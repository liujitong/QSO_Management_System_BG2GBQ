package xyz.mlxkj.hamlogbook_server.service.impl;

import xyz.mlxkj.hamlogbook_server.model.User;
import xyz.mlxkj.hamlogbook_server.dao.UserMapper;
import xyz.mlxkj.hamlogbook_server.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
