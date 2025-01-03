package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.service.ILogService;

import javax.swing.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/log")
public class LogController {
    @Autowired
    private ILogService logService;
    //查询所有通联日志，并配置分页，同时做到可以通过呼号查询、时间查询(只查询大概数据)
    @GetMapping("/getlist")
    public Result list(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                       @RequestParam(value = "pageSize", defaultValue = "5", required = false) Integer pageSize,
                       @RequestParam(value = "callsign", required = false) String callsign,
                       @RequestParam(value = "start", required = false) String start,
                       @RequestParam(value = "end", required = false) String end) {
        return logService.getList(currentPage, pageSize, callsign, start, end);
    }
}
