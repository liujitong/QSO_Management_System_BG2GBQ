package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
public interface ILogService extends IService<Log> {

    Result getList_admin(Integer page, Integer size, String callsign, String station, String device, String start, String end, String qslSend, String qslRecv);

    Result getListPublic(Integer page, Integer size, String callsign, String start, String end);

    Result getLogByCallsignAndBase64Id(String base64Id, String callsign);
}
