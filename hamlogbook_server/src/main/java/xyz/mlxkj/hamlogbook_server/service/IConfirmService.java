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
 * @since 2024-11-10
 */
public interface IConfirmService extends IService<Confirm> {

    Result log(Log editLog);

    Result IsConfirm(String id);

    Result cardNeed(String id, String cardNeedStatus);
}
