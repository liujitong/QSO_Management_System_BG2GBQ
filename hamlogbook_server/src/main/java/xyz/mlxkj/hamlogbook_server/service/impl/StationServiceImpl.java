package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;

import xyz.mlxkj.hamlogbook_server.model.Station;
import xyz.mlxkj.hamlogbook_server.dao.StationMapper;
import xyz.mlxkj.hamlogbook_server.service.IStationService;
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
public class StationServiceImpl extends ServiceImpl<StationMapper, Station> implements IStationService {

    @Autowired
    private StationMapper stationMapper;

    @Override
    public Result getList(Integer currentPage, Integer pageSize, Integer stationId, String stationName) {
        //分页查询
        Page<Station> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Station> queryWrapper = new QueryWrapper<>();
        // 判断是否有台站ID
        if (stationId != null) {
            queryWrapper.eq("stationid", stationId);
        }
        // 判断是否有台站名称
        if (stationName != null && !stationName.equals("")) {
            queryWrapper.like("stationname", stationName);
        }
        //按台站ID排序
        queryWrapper.orderByAsc("stationid");
        //查询
        IPage<Station> stationData = stationMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if(stationData == null || stationData.getRecords().isEmpty()){
            return Result.fail("NoData");
        }
        return Result.success(stationData);
    }

    @Override
    public String[] getAllStation() {
//        获取所有台站
        //获取所有设备的设备名称和设备编号，设备名称+' '+设备编号
        return stationMapper.getAllStation();

    }

    @Override
    public Result getByStationId(Integer stationId) {
        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            return Result.fail("NoData");
        }
        return Result.success(station);
    }
}
