package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.service.IQslService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-05
 */
@RestController
@RequestMapping("/qsl")
public class QslController {
    @Autowired
    private IQslService qslService;
    @RequestMapping("/getByQslno")
    public Result getByQslno(@RequestParam("qslno")String qslno){
        return qslService.getByQslno(qslno);
    }
}
