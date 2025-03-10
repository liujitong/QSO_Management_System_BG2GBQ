package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Device;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
public interface IDeviceService extends IService<Device> {

    Result getList(Integer currentPage, Integer pageSize, String dno, String deviceName);

    String getMaxId();

    String[] getDeviceNameAndDno();

    Result getById(String id);
}
