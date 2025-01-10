package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.CallsignlinkMapper;
import xyz.mlxkj.hamlogbook_server.model.Callsignapply;
import xyz.mlxkj.hamlogbook_server.dao.CallsignapplyMapper;
import xyz.mlxkj.hamlogbook_server.model.Callsignlink;
import xyz.mlxkj.hamlogbook_server.service.ICallsignapplyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
@Service
public class CallsignapplyServiceImpl extends ServiceImpl<CallsignapplyMapper, Callsignapply> implements ICallsignapplyService {
    @Autowired
    private CallsignapplyMapper callsignapplyMapper;
    @Autowired
    private CallsignlinkMapper callsignlinkMapper;
    @Override
    public Result getList(Integer currentPage, Integer pageSize, String userId, String apply_status, String callsign) {
        //分页
        Page<Callsignapply> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Callsignapply> queryWrapper = new QueryWrapper<>();
        // 判断是否有用户ID
        if (userId != null && !userId.equals("")) {
            queryWrapper.eq("userid", userId);
        }
        // 判断是否有状态
        if (apply_status != null && !apply_status.equals("")) {
            queryWrapper.eq("apply_status", apply_status);
        }
        // 判断是否有呼号
        if (callsign != null && !callsign.equals("")) {
            queryWrapper.eq("callsign", callsign);
        }
        //按照apply_status升序
        queryWrapper.orderByAsc("apply_status");
        //在此基础上按照update_time倒序
        queryWrapper.orderByDesc("update_time");
        //查询
        IPage<Callsignapply> callsignapplyData = callsignapplyMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if (callsignapplyData == null || callsignapplyData.getRecords().isEmpty()) {
            return Result.fail("NoData");
        }
        return Result.success(callsignapplyData);
    }

    @Override
    public Result updateByIdAndApplyStatus(Integer id, String applyStatus) {
        //判断传过来的ID信息是否为空
        if (id == null) {
            return Result.fail("Id is null");
        }
        //判断传过来的状态信息是否为空
        if (applyStatus == null || applyStatus.equals("")) {
            return Result.fail("ApplyStatus is null");
        }
        //判断applyStatus是否为0，1或者2
        if (!applyStatus.equals("0") && !applyStatus.equals("1") && !applyStatus.equals("2")) {
            return Result.fail("ApplyStatus is wrong");
        }
        boolean flag = false;
        //如果applyStatus为1代表已同意，查询该申请id对应的呼号和userid在callsignlink表中更新
        if (applyStatus.equals("1")) {
            Callsignapply callsignapply = callsignapplyMapper.selectById(id);
            //先判断callsign是否存在
            if(callsignlinkMapper.selectById(callsignapply.getCallsign())==null){
                //则在link表中新建一个
                Callsignlink callsignlink = new Callsignlink();
                callsignlink.setCallsign(callsignapply.getCallsign());
                callsignlink.setUserid(callsignapply.getUserid());
                flag = callsignlinkMapper.insert(callsignlink) > 0;
            }
            else{
                //否则更新
                Callsignlink callsignlink = new Callsignlink();
                callsignlink.setCallsign(callsignapply.getCallsign());
                callsignlink.setUserid(callsignapply.getUserid());
                flag = callsignlinkMapper.updateById(callsignlink) > 0;
            }
            if(!flag){
                return Result.fail("Update failed");
            }
        }

        //开始更新apply表
        Callsignapply callsignapply = new Callsignapply();
        callsignapply.setApplyid(id);
        callsignapply.setApplyStatus(applyStatus);
        return callsignapplyMapper.updateById(callsignapply) > 0 ? Result.success("Update success") : Result.fail("Update failed");
    }

    @Override
    public Result add(Callsignapply callsignapply) {
        return callsignapplyMapper.insert(callsignapply) > 0 ? Result.success("Add success") : Result.fail("Add failed");
    }
}
