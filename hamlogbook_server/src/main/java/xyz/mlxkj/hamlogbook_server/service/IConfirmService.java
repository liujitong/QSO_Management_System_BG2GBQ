package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Confirm;
import com.baomidou.mybatisplus.extension.service.IService;
import xyz.mlxkj.hamlogbook_server.model.Log;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
public interface IConfirmService extends IService<Confirm> {

    Result IsConfirm(String id);

    Result log(Log log);

    Result cardNeed(String id, String cardNeedStatus);
}
