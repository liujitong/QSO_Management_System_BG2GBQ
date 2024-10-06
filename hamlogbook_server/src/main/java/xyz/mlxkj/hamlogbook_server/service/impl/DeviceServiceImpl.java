package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Device;
import xyz.mlxkj.hamlogbook_server.dao.DeviceMapper;
import xyz.mlxkj.hamlogbook_server.service.IDeviceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-04
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService {
    @Autowired
    DeviceMapper deviceMapper;
    @Override
    public Result getById(String id){
        if(id == null || id.equals("")){
            return Result.fail("id不能为空");
        }
        Device device = deviceMapper.selectById(id);
        if(device == null){
            return Result.fail("未查询到数据");
        }
        //查询到了
        //devicesno置空
        device.setDeviceSno("");
        return Result.success(device);
    }
}
