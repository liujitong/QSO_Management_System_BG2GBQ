package xyz.mlxkj.hamlogbook_server.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.mlxkj.hamlogbook_server.model.Device;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

    //获取最大的dno
    @Select("select max(dno) from device")
    String getMaxId();

    //获取所有设备的设备名称的设备编号
    @Select("select concat(dno, ' ',device_name) as device_info from device")
    String[] getDeviceNameAndDno();

    @Select("select * from device")
    Device[] getAllDevice();
}
