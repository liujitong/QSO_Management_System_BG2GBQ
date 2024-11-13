package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.model.Confirm;
import xyz.mlxkj.hamlogbook_server.dao.ConfirmMapper;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.IConfirmService;
import xyz.mlxkj.hamlogbook_server.model.Confirm;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.mlxkj.hamlogbook_server.service.ILogService;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-10
 */
@Service
public class ConfirmServiceImpl extends ServiceImpl<ConfirmMapper, Confirm> implements IConfirmService {
    @Autowired
    private ILogService logService;
    @Autowired
    private ConfirmMapper confirmMapper;
    @Override
    public Result log(Log editLog) {
        //判断是否已经确认
        if(IsConfirm(editLog.getId().toString()).getCode()=="200"){
            return Result.fail("已经确认");
        }
        //调用LogServiceImpl的updateById方法
        Result result = logService.updateById_log(editLog);
        if(result.getCode().equals("200")){
            //调用ConfirmMapper的insert方法
            confirmMapper.insert(new Confirm(editLog.getId()));
            return Result.success("确认成功");
        }else{
            return result;
        }
    }

    @Override
    public Result IsConfirm(String id) {
        //判断id是否为空
        if(id==null||id.equals("")){
            return Result.fail("id不能为空");
        }
        //对id进行base64解码
        byte[] bytes = java.util.Base64.getDecoder().decode(id);
        id = new String(bytes);
        //通过ConfirmMapper查询
        Confirm confirm = confirmMapper.selectById(id);
        //如果查询到
        if(confirm!=null){
            return Result.success("isConfirm");
        }else{
            return Result.success("NotConfirm");
        }
    }
}
