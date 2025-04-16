package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.CallsignlinkMapper;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.ILogService;
import xyz.mlxkj.hamlogbook_server.util.JwtUtil;

import java.io.IOException;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
@RestController
@RequestMapping("/log")
public class LogController {
    @Autowired
    private ILogService logService;
    @Autowired
    private CallsignlinkMapper callsignlinkMapper;

    //查询所有通联日志，并配置分页，同时做到可以通过呼号查询、时间查询(只查询大概数据)
    @GetMapping("/getList_admin")
    public Result list(@RequestParam(value = "page", defaultValue = "1", required = false) Integer page,
                       @RequestParam(value = "size", defaultValue = "5", required = false) Integer size,
                       @RequestParam(value = "callsign", required = false) String callsign,
                       @RequestParam(value = "station", required = false) String station,
                       @RequestParam(value = "device", required = false) String device,
                       @RequestParam(value = "start", required = false) String start,
                       @RequestParam(value = "end", required = false) String end,
                       @RequestParam(value = "qsl_send", required = false) String qsl_send,
                       @RequestParam(value = "qsl_recv", required = false) String qsl_recv) {
        return logService.getList_admin(page, size, callsign, station, device, start, end, qsl_send, qsl_recv);
    }
    //查询所有通联日志，并配置分页，同时做到可以通过呼号查询、时间查询(只查询大概数据)
    @GetMapping("/getList_user")
    public Result list(@RequestParam(value = "page", defaultValue = "1", required = false) Integer page,
                       @RequestParam(value = "size", defaultValue = "5", required = false) Integer size,
                       @RequestParam(value = "callsign", required = false) String callsign,
                       @RequestParam(value = "station", required = false) String station,
                       @RequestParam(value = "device", required = false) String device,
                       @RequestParam(value = "start", required = false) String start,
                       @RequestParam(value = "end", required = false) String end,
                       @RequestParam(value = "qsl_send", required = false) String qsl_send,
                       @RequestParam(value = "qsl_recv", required = false) String qsl_recv,
                       @RequestHeader("token") String token) {
        JwtUtil jwtUtil = new JwtUtil();
        String userid = jwtUtil.parseToken(token).get("userid");
//        调用callsignLink验证呼号是否存在
        String callsignLink =callsignlinkMapper.getCallsignByUserIdAndCallsign(userid,callsign);
        if (callsignLink == null) {
            return Result.fail("呼号验证错误");
        }
        return logService.getList_admin(page, size, callsign, station, device, start, end, qsl_send, qsl_recv);
    }
    //所有人均可访问的查询接口
    //查询所有通联日志，并配置分页，同时做到可以通过呼号查询、时间查询(只查询大概数据)
    @GetMapping("/getListPublic")
    public Result list(@RequestParam(value = "page", defaultValue = "1", required = false) Integer page,
                       @RequestParam(value = "size", defaultValue = "5", required = false) Integer size,
                       @RequestParam(value = "callsign", required = false) String callsign,
                       @RequestParam(value = "start", required = false) String start,
                       @RequestParam(value = "end", required = false) String end) throws IOException
    {
        return logService.getListPublic(page, size, callsign, start, end);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Log log){
        return logService.save(log) ? Result.success("Add success") : Result.fail("Add failed");
    }
    @PostMapping("/update")
    public Result update(@RequestBody Log log){
        return logService.updateById(log) ? Result.success("Update success") : Result.fail("Update failed");
    }
    @PostMapping("/delete")
    public Result delete(@RequestParam(value = "id") Integer id){
        return logService.removeById(id) ? Result.success("Delete success") : Result.fail("Delete failed");
    }

    @GetMapping("/getLogByCallsignAndBase64Id")
    public Result getLogByCallsignAndBase64Id (@RequestParam(value = "Base64Id")String Base64Id,@RequestParam(value = "callsign") String Callsign) {
        return logService.getLogByCallsignAndBase64Id(Base64Id,Callsign);
    }


}
