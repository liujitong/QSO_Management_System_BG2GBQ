package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Qsl;
import xyz.mlxkj.hamlogbook_server.service.IQslService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/qsl")
public class QslController {
    @Autowired
    private IQslService qslService;

    //分页获取QSL信息
    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "5", required = false) Integer pageSize,
                          @RequestParam(value = "qslno", required = false) String qslno) {
        return qslService.getList(currentPage, pageSize, qslno);
    }
    @PostMapping("update")
    public Result update(@RequestBody Qsl qsl){
        return qslService.updateById(qsl) ? Result.success("Update success") : Result.fail("Update failed");
    }
    @PostMapping("delete")
    public Result delete(@RequestParam(value = "qslno") String qslno){
        return qslService.removeById(qslno) ? Result.success("Delete success") : Result.fail("Delete failed");
    }
    @PostMapping("add")
    public Result add(@RequestBody Qsl qsl){
        return qslService.save(qsl) ? Result.success("Add success") : Result.fail("Add failed");
    }
//    获取全部的Qsl的编号
    @GetMapping("/GetAllQslNo")
    public Result GetAllQslNo(){
        return qslService.GetAllQslNo();
    }
//    编号获取
    @GetMapping("/getByQslno")
    public Result getByQslno(@RequestParam(value = "qslno") String qslno){
        return qslService.getByQslno(qslno);
    }

}
