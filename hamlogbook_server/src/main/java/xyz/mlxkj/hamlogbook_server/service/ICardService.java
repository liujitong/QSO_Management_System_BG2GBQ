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
 * @since 2025-01-02
 */
public interface ICardService extends IService<Card> {

    Result getList(Integer currentPage, Integer pageSize, String callsign);

    Result send(String id, String mailWay, String mailNo, String qslno);

    Result receive(String id);

    Result sign(String id);

    Result ChangeCallsignCardStatus(String callsign, String type, String number);

    Result getAllSendCard();

    Result getAllReceiveCard();
}
