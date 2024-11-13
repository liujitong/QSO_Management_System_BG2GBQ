package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Callsign_to_region;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.service.ILogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-10-03
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {
    //静态函数调用，判定是否查询到，并返回结果，以代码复用
    public static Result isNull(java.util.List<Log> logs) {
        //判断是否查询到
        if (logs == null || logs.isEmpty()) {
            return Result.fail("未查询到数据");
        }
        //对每个结果的id进行Base64编码
        for (Log log : logs) {
            log.setIdBase64(java.util.Base64.getEncoder().encodeToString(log.getId().toString().getBytes()));
            log.setId(-1);
        }
        //返回结果
        return Result.success(logs);
    }

    @Autowired
    private LogMapper logMapper;

    @Override
    public Result getById(Integer id) {
        //通过Mapper查询
        Log log = logMapper.selectById(id);

        //判断是否查询到
        if (log == null) {
            return Result.fail("未查询到数据");
        }
        //将id进行Base64编码
        log.setIdBase64(java.util.Base64.getEncoder().encodeToString(log.getId().toString().getBytes()));
        //将id置空
        log.setId(-1);
        //返回结果
        return Result.success(log);
    }

    @Override
    public Result getById(String id) {
        if (id == null || id.equals("")) {
            return Result.fail("id不能为空");
        }
        //利用Base64进行解码
        id = new String(java.util.Base64.getDecoder().decode(id));
        int id_int = Integer.parseInt(id);
        //调用getById(Integer id)
        return getById(id_int);
    }

    @Override
    public Result getById(String id, String callsign)
    {
        if (id == null || id.equals("")) {
            return Result.fail("id不能为空");
        }
        //利用Base64进行解码
        id = new String(java.util.Base64.getDecoder().decode(id));
        //如果解码不是数字或者解码失败
        if (!id.matches("[0-9]+")) {
            return Result.fail("id不合法");
        }
        int id_int = Integer.parseInt(id);
        //通过Mapper查询
        Log log = logMapper.selectById(id_int);
        //判断是否查询到
        if (log == null) {
            return Result.fail("未查询到数据");
        }
        //判断是否呼号相同
        if (!log.getCallsign().equals(callsign)) {
            return Result.fail("呼号不匹配");
        }
        //将id进行Base64编码
        log.setIdBase64(java.util.Base64.getEncoder().encodeToString(log.getId().toString().getBytes()));
        //将id置空
        log.setId(-1);
        //返回结果
        return Result.success(log);
    }

    @Override
    public Result updateById_log(Log log) {
        //先把Base64解码
        log.setId(Integer.parseInt(new String(java.util.Base64.getDecoder().decode(log.getIdBase64()))));
        //判断是否有id
        if (log.getId() == null) {
            return Result.fail("id不能为空");
        }
        //判断是否有数据
        if (log == null) {
            return Result.fail("数据不能为空");
        }
        //判断数据库中是否有这条数据
        Log log1 = logMapper.selectById(log.getId());
        if (log1 == null) {
            return Result.fail("未查询到数据");
        }
        //通过Mapper更新
        int res = logMapper.updateById(log);
        //判断是否更新成功
        if (res == 0) {
            return Result.fail("更新失败");
        }
        //返回结果
        return Result.success("更新成功");
    }

    @Override
    public Result getByTime(String start, String end) {
        //判断是否有数据
        if (start == null || end == null || start.equals("") || end.equals("")) {
            return Result.fail("时间不能为空");
        }
        //判断时间格式是否正确

        //判断时间是否start小于end
        if (start.compareTo(end) > 0) {
            return Result.fail("开始时间不能大于结束时间");
        }
        //通过Mapper查询
        java.util.List<Log> logs = logMapper.selectByTime(start, end);
        //判断是否查询到
        return isNull(logs);
    }

    @Override
    public Result getByCallsign(String callsign) {
        //判断是否有数据
        if (callsign == null || callsign.equals("")) {
            return Result.fail("呼号不能为空");
        }
        //通过Mapper查询
        java.util.List<Log> logs = logMapper.selectByCallsign(callsign);
        //判断是否查询到
        return isNull(logs);

    }

    @Override
    public Result getList(Integer page, Integer size, String callsign, String start, String end) {
        //分页查询
        Page pageList = new Page(page, size);
        //判断是否有呼号
        if (callsign == null || callsign.equals("")) {
            //判断是否有时间
            if (start == null || end == null || start.equals("") || end.equals("")) {
                //查询所有,并按照时间最近至最远排序
                IPage<Log> logsData = logMapper.selectPage(pageList, new QueryWrapper<Log>().orderByDesc("time"));
                //判断是否查询到
                if (logsData == null || logsData.getRecords().isEmpty()) {
                    return Result.fail("未查询到数据");
                }
                //只返回呼号/时间/频率/模式/QSL状态/国家/自身天线系统/自身设备id/设备功率
                for (Log log : logsData.getRecords()) {
                    log.setId(-1);
                    log.setRstOthe(null);
                    log.setRstSelf(null);
                    log.setDeviceAntOther(null);
                    log.setQthOtherMeideng(null);
                    log.setNote(null);
                    log.setQslMailStatus(null);
                    log.setQslMailTrack(null);
                    log.setRegion(Callsign_to_region.Callsign_to_region_function(log.getCallsign()));
                }


                return Result.success(pageList);
            } else {
                //根据时间查询
                pageList = logMapper.selectPage(pageList, null);
                return Result.success(pageList);
            }
        }
        return Result.fail("未查询到数据");
    }
}
