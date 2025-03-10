package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Device;
import xyz.mlxkj.hamlogbook_server.service.IDeviceService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/device")
public class DeviceController {
    @Autowired
    private IDeviceService deviceService;

    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "5", required = false) Integer pageSize,
                          @RequestParam(value = "dno", required = false) String dno,
                          @RequestParam(value = "deviceName", required = false) String deviceName) {
        return deviceService.getList(currentPage, pageSize,dno, deviceName);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Device device) {
        return deviceService.save(device) ? Result.success("AddSuccess") : Result.fail("AddFail");
    }
    @PostMapping("/update")
    public Result update(@RequestBody Device device) {
        return deviceService.updateById(device) ? Result.success("UpdateSuccess") : Result.fail("UpdateFail");
    }
    @PostMapping("/delete")
    public Result delete(@RequestParam("dno") String dno) {
        return deviceService.removeById(dno) ? Result.success("DeleteSuccess") : Result.fail("DeleteFail");
    }
    @GetMapping("/getMaxId")
    public Result getMaxId() {
        return Result.success(deviceService.getMaxId());
    }
    @GetMapping("/getDeviceNameAndDno")
    public Result getDeviceNameAndDno() {
        return Result.success(deviceService.getDeviceNameAndDno());
    }
    @GetMapping("/getById")
    public Result getById(@RequestParam("id") String id) {
        return deviceService.getById(id);
    }


}
