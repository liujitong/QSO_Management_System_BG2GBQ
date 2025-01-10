package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Callsignapply;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
public interface ICallsignapplyService extends IService<Callsignapply> {

    Result getList(Integer currentPage, Integer pageSize, String userId, String apply_status, String callsign);

    Result updateByIdAndApplyStatus(Integer id, String applyStatus);

    Result add(Callsignapply callsignapply);
}
