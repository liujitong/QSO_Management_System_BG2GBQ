package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;



import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.service.ILogService;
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
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {
    @Autowired
    private LogMapper logMapper;
    @Override
    public Result getList(Integer currentPage, Integer pageSize, String callsign, String start, String end) {
        //分页查询
        Page<Log> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Log> queryWrapper = new QueryWrapper<>();
        // 判断是否有呼号
        if (callsign != null && !callsign.equals("")) {
            queryWrapper.eq("callsign", callsign);
        }

        // 判断是否有时间
        if (start != null && !start.equals("") && end != null && !end.equals("")) {
            LocalDateTime startTime= LocalDateTime.parse(start);
            LocalDateTime endTime= LocalDateTime.parse(end);
            System.out.println("Start time: " + startTime + ", End time: " + endTime);
            queryWrapper.between("time", startTime, endTime);
        }


        // 按时间最近至最远排序
        queryWrapper.orderByDesc("time");

        //打印查询语句
        System.out.println("Query SQL: " + queryWrapper.getSqlSegment());
        // 查询
        IPage<Log> logsData = logMapper.selectPage(page, queryWrapper);

        // 判断是否查询到
        if (logsData == null || logsData.getRecords().isEmpty()) {
            return Result.fail("未查询到数据");
        }
        // 返回查询到的数据
        return Result.success(logsData);
    }
}

