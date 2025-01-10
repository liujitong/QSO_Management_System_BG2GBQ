package xyz.mlxkj.hamlogbook_server.service.impl;

import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.service.ILogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {

}
