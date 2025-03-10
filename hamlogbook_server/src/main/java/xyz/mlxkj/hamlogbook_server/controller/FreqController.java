package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import xyz.mlxkj.hamlogbook_server.model.Freq;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.service.IFreqService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/freq")
public class FreqController {
    @Autowired
    private IFreqService freqService;

    // 获取所有频率信息（配置分页），传递参数有页码，每页数量，频率名称（可选筛选条件）
    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "name", required = false) String name) {
        return freqService.getList(currentPage, pageSize, name);
    }

    // 修改频率信息，requestBody传递频率ID，频率名称，发送频率，接收频率，模式，备注
    @PostMapping("/update")
    public Result update(@RequestBody Freq freq) {
        return freqService.updateById(freq) ? Result.success("Update success") : Result.fail("Update failed");
    }

    // 删除频率信息，传递频率ID
    @PostMapping("/delete")
    public Result delete(@RequestParam(value = "name") String name) {
        return freqService.removeById(name) ? Result.success("Delete success") : Result.fail("Delete failed");
    }

    // 添加频率信息，requestBody传递频率名称，发送频率，接收频率，模式，备注
    @PostMapping("/add")
    public Result add(@RequestBody Freq freq) {
        return freqService.save(freq) ? Result.success("Add success") : Result.fail("Add failed");
    }

    @GetMapping("/getByName")
    public Result getByName(@RequestParam(value = "name") String name){
        return freqService.getByName(name);
    }


}
