package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Callsignapply;
import xyz.mlxkj.hamlogbook_server.service.ICallsignapplyService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
@RestController
@RequestMapping("/callsignapply")
public class CallsignapplyController {
    @Autowired
    private ICallsignapplyService callsignapplyService;

    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "userId", required = false) String userId,
                          @RequestParam(value = "apply_status", required = false) String apply_status,
                          @RequestParam(value = "callsign", required = false) String callsign){
        return callsignapplyService.getList(currentPage, pageSize, userId, apply_status, callsign);
    }

    @PostMapping("/update")
    public Result update(@RequestParam(value = "applyid") Integer id,
                         @RequestParam(value = "apply_status") String apply_status){
        return callsignapplyService.updateByIdAndApplyStatus(id, apply_status);
    }
    //添加申请
    @PostMapping("/add")
    public Result add(@RequestBody Callsignapply callsignapply){
        return callsignapplyService.add(callsignapply);
    }
}
