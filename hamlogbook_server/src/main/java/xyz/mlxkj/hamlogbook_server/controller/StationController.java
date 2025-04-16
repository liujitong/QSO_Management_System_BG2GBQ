package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Station;
import xyz.mlxkj.hamlogbook_server.service.IStationService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/station")
public class StationController {
    @Autowired
    private IStationService stationService;
    //获取所有台站信息（配置分页），传递参数有页码，每页数量，台站ID（可选筛选条件），台站名称（可选筛选条件）
    //台站ID和台站名称可以同时传递，也可以只传递其中一个
    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "stationId", required = false) Integer stationId,
                          @RequestParam(value = "stationName", required = false) String stationName) {
        return stationService.getList(currentPage, pageSize, stationId, stationName);
    }
    //修改台站信息，requestBody传递台站ID，台站名称，台站经度，台站纬度，台站高度，台站地址，台站简介
    @PostMapping("/update")
    public Result update(@RequestBody Station station){
        return stationService.updateById(station) ? Result.success("Update success") : Result.fail("Update failed");
    }
    @PostMapping("delete")
    public Result delete(@RequestParam(value = "stationId") Integer stationId){
        return stationService.removeById(stationId) ? Result.success("Delete success") : Result.fail("Delete failed");
    }
    @PostMapping("add")
    public Result add(@RequestBody Station station){
        return stationService.save(station) ? Result.success("Add success") : Result.fail("Add failed");
    }
    //获取所有台站地址
    @GetMapping("getAllStation")
    public Result getAllStation(){
        return Result.success(stationService.getAllStation());
    }
//    根据台站ID获取台站信息
    @GetMapping("/getByID")
    public Result getById(@RequestParam(value = "stationId") Integer stationId){
        return stationService.getByStationId(stationId);
    }



}
