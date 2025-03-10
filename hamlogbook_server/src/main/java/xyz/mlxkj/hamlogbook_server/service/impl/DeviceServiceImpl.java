package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
 * @since 2025-01-02
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements IDeviceService {
    @Autowired
    private DeviceMapper deviceMapper;

    @Override
    public Result getList(Integer currentPage, Integer pageSize, String dno, String deviceName) {
        Page<Device> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Device> queryWrapper = new QueryWrapper<>();
        // 判断是否有设备编号
        if (dno != null && !dno.equals("")) {
            queryWrapper.like("dno", dno);
        }
        // 判断是否有设备名称
        if (deviceName != null && !deviceName.equals("")) {
            queryWrapper.like("device_name", deviceName);
        }
        //按设备编号排序
        queryWrapper.orderByAsc("dno");
        //查询
        IPage<Device> deviceData = deviceMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if(deviceData == null || deviceData.getRecords().isEmpty()){
            return Result.fail("NoData");
        }
        return Result.success(deviceData);
    }

    @Override
    public String getMaxId(){
        //获取最大的设备编号
        return deviceMapper.getMaxId();
    }

    @Override
    public String[] getDeviceNameAndDno() {
        //获取所有设备的设备名称和设备编号，设备名称+' '+设备编号
        return deviceMapper.getDeviceNameAndDno();
    }

    @Override
    public Result getById(String id) {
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
