package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.NationResolver;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.MailMapper;
import xyz.mlxkj.hamlogbook_server.model.Log;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.model.Mail;
import xyz.mlxkj.hamlogbook_server.service.ILogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {
    @Autowired
    private LogMapper logMapper;
    @Autowired
    private MailMapper mailMapper;

    @Override
    public Result getList_admin(Integer page, Integer size, String callsign, String station, String device, String start, String end, String qslSend, String qslRecv) {
        // 分页查询
        Page<Log> pageList = new Page<>(page, size);
        QueryWrapper<Log> queryWrapper = new QueryWrapper<>();

        // 判断是否有呼号
        if (callsign != null && !callsign.equals("")) {
            queryWrapper.eq("callsign", callsign);
        }

        // 判断是否有时间
        if (start != null && !start.equals("") && end != null && !end.equals("")) {
            queryWrapper.between("time", start, end);
        }
        // 判断是否有station
        if (station != null && !station.equals("")) {
            queryWrapper.eq("station", station);
        }
        // 判断是否有device
        if (device != null && !device.equals("")) {
            queryWrapper.eq("device_id", device);
        }
        // 判断是否有qslSend
        if (qslSend != null && !qslSend.equals("")) {
            queryWrapper.eq("qsl_send", qslSend);
        }
        // 判断是否有qslRecv
        if (qslRecv != null && !qslRecv.equals("")) {
            queryWrapper.eq("qsl_receive", qslRecv);
        }
        //按照时间倒序
        queryWrapper.orderByDesc("time");
        //查询
        IPage<Log> logData = logMapper.selectPage(pageList, queryWrapper);
        //判断是否查询到数据
        if (logData == null || logData.getRecords().isEmpty()) {
            return Result.fail("NoData");
        }
        //        在mail表中查询本条通联的邮寄情况
        for (Log log : logData.getRecords()) {
            Mail mail = mailMapper.selectById(log.getId());
            if (mail != null) {
                log.setMailNo(mail.getMailNo());
                log.setMailWay(mail.getMailWay());
                log.setQslno(mail.getQslno());
                log.setMailTrack(mail.getMailTrack());
            }
        }
        // 判断是否查询到
        if (logData == null || logData.getRecords().isEmpty()) {
            return Result.fail("未查询到数据");
        }
        return Result.success(logData);
    }

    @Override
    public Result getListPublic(Integer page, Integer size, String callsign, String start, String end) throws IOException {

        // 分页查询
        Page<Log> pageList = new Page<>(page, size);
        QueryWrapper<Log> queryWrapper = new QueryWrapper<>();

        // 判断是否有呼号
        if (callsign != null && !callsign.equals("")) {
            queryWrapper.eq("callsign", callsign);
        }

        // 判断是否有时间
        if (start != null && !start.equals("") && end != null && !end.equals("")) {
            queryWrapper.between("time", start, end);
        }

        // 按时间最近至最远排序
        queryWrapper.orderByDesc("time");

        // 查询
        IPage<Log> logsData = logMapper.selectPage(pageList, queryWrapper);

        // 判断是否查询到
        if (logsData == null || logsData.getRecords().isEmpty()) {
            return Result.fail("未查询到数据");
        }
        NationResolver nationResolver = new NationResolver();


        // 只返回呼号/时间/频率/模式/QSL状态/国家/自身天线系统/自身设备id/设备功率
        for (Log log : logsData.getRecords()) {
            log.setId(-1);
            log.setDeviceO(null);
            log.setWattO(null);
            log.setQthOGrid(null);
            log.setQthOLoc(null);
            log.setNote(null);
            log.setAnt(null);
            log.setRegion(nationResolver.resolveCallsignToString(log.getCallsign()));
        }

        return Result.success(pageList);
    }

    @Override
    public Result getLogByCallsignAndBase64Id(String base64Id, String callsign) {
        if (base64Id == null || base64Id.equals("")) {
            return Result.fail("id不能为空");
        }
        //进行Base64解码
        String id = new String(java.util.Base64.getDecoder().decode(base64Id));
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
//        在mail表中查询本条通联的邮寄情况
        Mail mail =mailMapper.selectById(log.getId());
        //将id置空
        log.setId(-1);
        log.setMailNo(mail.getMailNo());
        log.setMailWay(mail.getMailWay());
        log.setQslno(mail.getQslno());
        log.setMailTrack(mail.getMailTrack());
        //返回结果，将mail的除id值以外的所有字段赋值给log
        return Result.success(log);
    }
}
