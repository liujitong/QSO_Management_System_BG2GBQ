package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.model.Confirm;
import xyz.mlxkj.hamlogbook_server.dao.ConfirmMapper;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.service.IConfirmService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class ConfirmServiceImpl extends ServiceImpl<ConfirmMapper, Confirm> implements IConfirmService {
    @Autowired
    private ConfirmMapper confirmMapper;
    @Autowired
    private LogMapper logMapper;

    @Override
    public Result IsConfirm(String id) {

        //判断id是否为空
        if (id == null || id.equals("")) {
            return Result.fail("id不能为空");
        }
        //对id进行base64解码
        byte[] bytes = java.util.Base64.getDecoder().decode(id);
        id = new String(bytes);
        //通过ConfirmMapper查询
        Confirm confirm = confirmMapper.selectById(id);
        //如果查询到
        if (confirm != null) {
            //查询confirm表里面的card
            if (confirm.getCardNeed()!=null) {
                return Result.success("CardConfirm");
            }
            return Result.success("isConfirm");
        } else {
            return Result.success("NotConfirm");
        }
    }

    @Override
    public Result log(Log log) {
        //对log的base64id进行解码
        String id = new String(java.util.Base64.getDecoder().decode(log.getBase64Id()));
        log.setId(Integer.parseInt(id));
        //判断是否已经确认
        if(confirmMapper.selectById(log.getId())!=null){
            return Result.fail("Has Confirmed");
        }
        //判断呼号是否和该id对应的Log表中的内容一致

        System.out.println(logMapper.selectById(log.getId()).getCallsign()+" " + log.getCallsign());
        if(!logMapper.selectById(log.getId()).getCallsign().equals(log.getCallsign()) )
        {
            return Result.fail("Callsign Wrong");
        }
        Result result =new Result();
        //判断是否有id
        if (log.getId() == null) {
            result = Result.fail("id不能为空");
        }
        //判断是否有数据
        if (log == null) {
            result = Result.fail("数据不能为空");
        }
        //判断数据库中是否有这条数据
        Log log1 = logMapper.selectById(log.getId());
        if (log1 == null) {
            result = Result.fail("未查询到数据");
        }
        //通过Mapper更新
        int res = logMapper.updateById(log);
        //判断是否更新成功
        if (res == 0) {
            result = Result.fail("更新失败");
        }
        //返回结果
        result = Result.success("更新成功");

        if(result.getCode().equals("200")){
            //调用Confirm的insert方法
            LocalDateTime now = LocalDateTime.now();
            confirmMapper.insert(new Confirm(log.getId(),now));
            return Result.success("successfully");
        }
        else {
        return result;
        }
    }

    @Override
    public Result cardNeed(String id, String cardNeedStatus) {
        //判断id是否为空
        if (id == null || id.equals("")) {
            return Result.fail("id不能为空");
        }
        //对id进行base64解码
        byte[] bytes = java.util.Base64.getDecoder().decode(id);
        id = new String(bytes);
        //判断cardNeedStatus是否为空
        if (cardNeedStatus == null || cardNeedStatus.equals("")) {
            return Result.fail("cardNeedStatus不能为空");
        }
        //如果提交的cardNeedStatus是-1，返回失败
        if (cardNeedStatus.equals("-1")) {
            return Result.fail("cardNeedStatus不能为-1");
        }
        //通过ConfirmMapper查询
        Confirm confirm = confirmMapper.selectById(id);
        //如果查询到
        if (confirm != null) {
            //更新cardNeed
            int updateCardNeed = confirmMapper.updateCardNeed(id, cardNeedStatus);
            //如果更新失败
            if (updateCardNeed == 0) {
                return Result.fail("更新失败");
            }
            //如果cardNeedStatus==1，更新log表中的QSL_status更新为0
            if (cardNeedStatus.equals("0")) {
                logMapper.updateQSL_Send(id, "0");
            }
            //如果cardNeedStatus==2，更新log表中的QSL_status更新为4
            if (cardNeedStatus.equals("2")) {
                logMapper.updateQSL_Send(id, "4");
            }
            //返回成功
            return Result.success("successfully");
        }
        //如果未查询到
        return Result.fail("未查询到数据");

    }
}
