package xyz.mlxkj.hamlogbook_server.service.impl;

import xyz.mlxkj.hamlogbook_server.model.Mail;
import xyz.mlxkj.hamlogbook_server.dao.MailMapper;
import xyz.mlxkj.hamlogbook_server.service.IMailService;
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
public class MailServiceImpl extends ServiceImpl<MailMapper, Mail> implements IMailService {

}
