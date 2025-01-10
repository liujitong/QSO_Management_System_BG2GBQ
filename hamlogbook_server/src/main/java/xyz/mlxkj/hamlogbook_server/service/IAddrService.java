package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Addr;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
public interface IAddrService extends IService<Addr> {

    Result getList(Integer currentPage, Integer pageSize, String userId);

    Result add(Addr addr);

    Result getAddr(String userId);

    Result update(Addr addr);
}
