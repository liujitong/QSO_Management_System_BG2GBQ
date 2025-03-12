package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.IConfirmService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/confirm")
public class ConfirmController {
    @Autowired
    IConfirmService confirmService;

    @GetMapping("/IsConfirm")
    public Result IsConfirm(@RequestParam("id") String id){
        return confirmService.IsConfirm(id);
    }
    //确认通联的签收系统
    @PostMapping("/log")
    public Result log(@RequestBody @Validated Log log)
    {
        return confirmService.log(log);
    }
    //卡片需求
    @PostMapping("/cardNeed")
    public Result cardNeed(@RequestParam("id") String id , @RequestParam("cardNeed") String cardNeedStatus){
        return confirmService.cardNeed(id,cardNeedStatus);
    }

}
