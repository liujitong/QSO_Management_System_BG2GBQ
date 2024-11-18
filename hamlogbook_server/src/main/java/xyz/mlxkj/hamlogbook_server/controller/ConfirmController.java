package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.IConfirmService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-10
 */
@RestController
@RequestMapping("/confirm")
public class ConfirmController {
    @Autowired
    private IConfirmService confirmService;

    @RequestMapping("/log")
    public Result log(@RequestBody @Validated Log log){
        return confirmService.log(log);
    }
    @RequestMapping("/IsConfirm")
    public Result IsConfirm(@RequestParam("id") String id){
        return confirmService.IsConfirm(id);
    }
    @RequestMapping("/cardNeed")
    public Result cardNeed(@RequestParam("id") String id , @RequestParam("cardNeed") String cardNeedStatus){
        System.out.println(id);
        return confirmService.cardNeed(id,cardNeedStatus);
    }
}
