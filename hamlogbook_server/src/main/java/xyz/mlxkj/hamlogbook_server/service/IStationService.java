package xyz.mlxkj.hamlogbook_server.service;

import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Station;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
public interface IStationService extends IService<Station> {

    Result getList(Integer currentPage, Integer pageSize, Integer stationId, String stationName);

    String[] getAllStation();

    Result getByStationId(Integer stationId);
}
