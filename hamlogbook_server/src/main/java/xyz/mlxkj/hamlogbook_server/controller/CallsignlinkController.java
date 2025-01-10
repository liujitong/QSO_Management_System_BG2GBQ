package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.model.Callsignlink;
import xyz.mlxkj.hamlogbook_server.service.ICallsignlinkService;
import  xyz.mlxkj.hamlogbook_server.common.Result;
/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
@RestController
@RequestMapping("/callsignlink")
public class CallsignlinkController {

    @Autowired
    private ICallsignlinkService callsignlinkService;

    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "userId", required = false) String userId,
                          @RequestParam(value = "callsign", required = false) String callsign){
        return callsignlinkService.getList(currentPage, pageSize, userId,callsign);
    }

    @PostMapping("/update")
    public Result update(@RequestBody Callsignlink callsignlink){
        return callsignlinkService.updateById(callsignlink)?Result.success("修改成功"):Result.fail("修改失败");
    }
    @PostMapping("/delete")
    public Result delete(@RequestParam("callsign") String callsign){
        return callsignlinkService.removeById(callsign)?Result.success("删除成功"):Result.fail("删除失败");
    }
    @PostMapping("/add")
    public Result add(@RequestBody Callsignlink callsignlink){
        return callsignlinkService.save(callsignlink)?Result.success("添加成功"):Result.fail("添加失败");
    }
    @GetMapping("/getByUserid")
    public Result getByUserid(@RequestParam("userId") String userId){
        return callsignlinkService.getByUserid(userId);
    }

}
