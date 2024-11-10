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
 * @since 2024-10-03
 */
public interface ILogService extends IService<Log> {
    public Result getById(Integer id);

    Result getById(String id);

    Result getById(String id, String callsign);

    Result updateById_log(Log log);

    Result getByTime(String start, String end);

    Result getByCallsign(String callsign);

    Result getList(Integer page, Integer size, String callsign, String start, String end);
}
