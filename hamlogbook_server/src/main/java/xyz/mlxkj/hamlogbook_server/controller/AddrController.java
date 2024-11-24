package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Addr;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.IAddrService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-22
 */
@RestController
@RequestMapping("/addr")
public class AddrController {
    @Autowired
    private IAddrService addrService;
    @RequestMapping("/getAddr")
    Result getAddr(@RequestParam("callsign") String callsign){
        return addrService.getAddr(callsign);
    }
    @RequestMapping("/setAddr")
    Result setAddr(@RequestBody @Validated Addr addr){
        return addrService.setAddr(addr);
    }

}
