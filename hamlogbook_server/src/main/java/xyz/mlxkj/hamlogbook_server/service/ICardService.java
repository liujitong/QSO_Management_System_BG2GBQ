package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Card;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-10
 */
public interface ICardService extends IService<Card> {

    Result send_a_card(String id, String mailWay, String mailNo, String qslCardNo);

    Result receive_a_card(String id);

    Result sign_a_card(String id);
}
