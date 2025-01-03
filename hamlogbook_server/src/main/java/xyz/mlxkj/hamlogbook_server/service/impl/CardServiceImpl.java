package xyz.mlxkj.hamlogbook_server.service.impl;

import xyz.mlxkj.hamlogbook_server.model.Card;
import xyz.mlxkj.hamlogbook_server.dao.CardMapper;
import xyz.mlxkj.hamlogbook_server.service.ICardService;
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
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements ICardService {

}
