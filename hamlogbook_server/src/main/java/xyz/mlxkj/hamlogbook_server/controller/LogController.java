package xyz.mlxkj.hamlogbook_server.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.ILogService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-03
 */
@RestController
@RequestMapping("/log")
public class LogController {
    @Autowired
    private ILogService logService;

    //根据id查询
    @RequestMapping("/getById")
    public Result getById(@RequestParam("id") String id){
        return logService.getById(id);
    }

    //加入呼号验证
    @RequestMapping("/getById_and_Callsign")
    public Result getById(@RequestParam("id") String id , @RequestParam("callsign") String callsign){
        System.out.println(id+' '+callsign);
        return logService.getById(id,callsign);
    }

    @RequestMapping("/getById_int")
    public Result getById(@RequestParam("id") Integer id){
        return logService.getById(id);
    }

    @RequestMapping("/update")
    public Result update(@RequestBody @Validated Log log){
        return logService.updateById_log(log);
    }
    //根据时间查询（传递开始时间和终止时间）
    @RequestMapping("/getByTime")
    public Result getByTime(@RequestParam("start") String start, @RequestParam("end") String end){
        return logService.getByTime(start, end);
    }

    //根据呼号查询
    @RequestMapping("/getByCallsign")
    public Result getByCallsign(@RequestParam("callsign") String callsign){
        return logService.getByCallsign(callsign);
    }
    //查询所有通联日志，并配置分页，同时做到可以通过呼号查询、时间查询(只查询大概数据)
    @RequestMapping("/getList")
    public Result list(@RequestParam(value = "page", defaultValue = "1", required = false) Integer page,
                       @RequestParam(value = "size", defaultValue = "5", required = false) Integer size,
                       @RequestParam(value = "callsign", required = false) String callsign,
                       @RequestParam(value = "start", required = false) String start,
                       @RequestParam(value = "end", required = false) String end) {
        System.out.println(page+' '+size+' '+callsign+' '+start+' '+end);
        return logService.getList(page, size, callsign, start, end);
    }
}

