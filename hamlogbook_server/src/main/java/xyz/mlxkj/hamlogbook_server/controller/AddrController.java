package xyz.mlxkj.hamlogbook_server.controller;

import freemarker.core.ReturnInstruction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Addr;
import xyz.mlxkj.hamlogbook_server.service.IAddrService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/addr")
public class AddrController {
    @Autowired
    private IAddrService addrService;

    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "userId", required = false) String userId) {
        return addrService.getList(currentPage, pageSize, userId);
    }
    //修改地址信息
    @PostMapping("/update")
    public Result update(@RequestBody Addr addr){
        return addrService.update(addr);
    }
    //删除地址信息(其实这里的addrId就是userId)
    @PostMapping("/delete")
    public Result delete(@RequestParam(value = "userid") Integer userId){
        return addrService.removeById(userId) ? Result.success("Delete success") : Result.fail("Delete failed");
    }
    //添加地址信息
    @PostMapping("/add")
    public Result add(@RequestBody Addr addr){
        return addrService.add(addr);
    }
    //传递userid获取地址信息
    @GetMapping("/getAddr")
    public Result getAddr(@RequestParam(value = "userId") String userId){
        return addrService.getAddr(userId);
    }


}
