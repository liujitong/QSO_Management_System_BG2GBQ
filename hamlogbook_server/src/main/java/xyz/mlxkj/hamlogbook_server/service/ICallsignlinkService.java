package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Callsignlink;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
public interface ICallsignlinkService extends IService<Callsignlink> {

    Result getList(Integer currentPage, Integer pageSize, String userId, String callsign);

    Result getByUserid(String userId);
}
