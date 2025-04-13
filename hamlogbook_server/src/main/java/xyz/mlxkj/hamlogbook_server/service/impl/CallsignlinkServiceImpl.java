package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.UserMapper;
import xyz.mlxkj.hamlogbook_server.model.Callsignlink;
import xyz.mlxkj.hamlogbook_server.dao.CallsignlinkMapper;
import xyz.mlxkj.hamlogbook_server.model.User;
import xyz.mlxkj.hamlogbook_server.service.ICallsignlinkService;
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
public class CallsignlinkServiceImpl extends ServiceImpl<CallsignlinkMapper, Callsignlink> implements ICallsignlinkService {

    @Autowired
    private CallsignlinkMapper callsignlinkMapper;
    @Autowired
    private UserMapper userMapper;
    @Override
    public Result getList(Integer currentPage, Integer pageSize, String userId, String callsign) {
        //分页查询
        Page<Callsignlink> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Callsignlink> queryWrapper = new QueryWrapper<>();
        if (userId != null && !userId.equals("")){
            queryWrapper.eq("user_id", userId);
        }
        if (callsign != null && !callsign.equals("")){
            queryWrapper.eq("callsign", callsign);
        }
        //查询
        IPage<Callsignlink> callsignlinkIpage = callsignlinkMapper.selectPage(page, queryWrapper);
        //判断是否查询到数据
        if(callsignlinkIpage==null || callsignlinkIpage.getRecords().size()==0){
            return Result.fail("Nodata");
        }
        //根据userid查询出其nickname和username 一并返回
        for (Callsignlink callsignlink : callsignlinkIpage.getRecords()) {
            User user = userMapper.selectById(callsignlink.getUserid());
            if (user != null) {
                callsignlink.setNickname(user.getNickname());
                callsignlink.setUsername(user.getUsername());
            }
        }
        //返回数据
        return Result.success(callsignlinkIpage);

    }

    @Override
    public Result getByUserid(String userId) {
        //判断是否有userid
        if (userId == null || userId.equals("")){
            return Result.fail("UserId is null");
        }
        //查询
        QueryWrapper<Callsignlink> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userid", userId);
//        Callsignlink callsignlink = callsignlinkMapper.selectOne(queryWrapper);
//      返回所有的
        return Result.success(callsignlinkMapper.selectList(queryWrapper));

    }
}
