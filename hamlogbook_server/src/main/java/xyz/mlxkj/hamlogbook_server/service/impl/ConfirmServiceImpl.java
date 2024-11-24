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

import java.time.LocalDateTime;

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
    @Autowired
    private LogMapper logMapper;

    @Override
    public Result log(Log editLog) {
        //对editLog的id进行base64解码
        byte[] bytes = java.util.Base64.getDecoder().decode(editLog.getIdBase64());
        editLog.setId(Integer.parseInt(new String(bytes)));
        //判断是否已经确认
        if (confirmMapper.selectById(editLog.getId()) != null) {
            return Result.fail("已经确认");
        }
        //调用LogServiceImpl的updateById方法
        Result result = logService.updateById_log(editLog);
        if (result.getCode().equals("200")) {
            //调用ConfirmMapper的insert方法
            //获取当前时间
            LocalDateTime now = LocalDateTime.now();
            confirmMapper.insert(new Confirm(editLog.getId(), now));
            return Result.success("successfully");
        } else {
            return result;
        }
    }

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
            //查询corfirm表里面的card
            if (confirm.getCardNeed()!=null) {
                    return Result.success("CardConfirm");
            }
            return Result.success("isConfirm");
        } else {
            return Result.success("NotConfirm");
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
                logMapper.updateQSL_status(id, "0");
            }
            //如果cardNeedStatus==2，更新log表中的QSL_status更新为4
            if (cardNeedStatus.equals("2")) {
                logMapper.updateQSL_status(id, "4");
            }
            //返回成功
            return Result.success("successfully");
        }
        //如果未查询到
        return Result.fail("未查询到数据");

    }
}
