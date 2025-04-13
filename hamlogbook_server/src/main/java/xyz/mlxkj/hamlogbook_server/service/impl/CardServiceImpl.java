package xyz.mlxkj.hamlogbook_server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.dao.MailMapper;
import xyz.mlxkj.hamlogbook_server.dao.QslMapper;
import xyz.mlxkj.hamlogbook_server.model.Card;
import xyz.mlxkj.hamlogbook_server.dao.CardMapper;
import xyz.mlxkj.hamlogbook_server.model.Mail;
import xyz.mlxkj.hamlogbook_server.service.ICardService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements ICardService {

    @Autowired
    private CardMapper cardMapper;
    @Autowired
    private LogMapper logMapper;
    @Autowired
    private MailMapper mailMapper;
    @Autowired
    private QslMapper QslMapper;

    @Override
    public Result getList(Integer currentPage, Integer pageSize, String callsign) {
       //分页
        Page<Card> page = new Page<>(currentPage, pageSize);
        //查询条件
        QueryWrapper<Card> queryWrapper = new QueryWrapper<>();
        // 判断是否有呼号
        if (callsign != null && !callsign.equals("")) {
            queryWrapper.eq("callsign", callsign);
        }
        //按照update_time倒序
        queryWrapper.orderByDesc("update_time");
        //查询
        IPage<Card> cardData = cardMapper.selectPage(page, queryWrapper);
        //判断是否查询到
        if (cardData == null || cardData.getRecords().isEmpty()) {
            return Result.fail("NoData");
        }
        return Result.success(cardData);

    }

    @Override
    public Result send(String id, String mailWay, String mailNo, String qslno) {
//        根据该id查询呼号是否存在；
        String call=logMapper.selectById(Integer.parseInt(id)).getCallsign();
//        查询qslno是否存在；
        if (QslMapper.selectById(qslno) == null) {
            return Result.fail("NoDataForQslNo");
        }
        //查询card表中是否有该call的记录
        if (cardMapper.selectById(call) == null) {
            //插入一个新的记录
            cardMapper.insert(new Card(call, "0", "1"));
        }
//        如果有，将send字段位置设置为1，其他字段不变化
        int updateSend_status= cardMapper.updateSend(call,"1");
        //如果更新失败
        if (updateSend_status==0){
            return Result.fail("CardFailed");
        }
//        QSL_send_status设置为2
        int updateQslStatus=logMapper.updateQSL_Send(id,"2");
        if (updateQslStatus==0){
            return Result.fail("QSL_StatusFailed");
        }
//        写入mail表跟踪
//        获取当前时间 ,以北京时间为准
        String time= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
//       创建一个新的Mail类
        Mail mail=new Mail(Integer.parseInt(id),mailWay,mailNo,time+"（UTC+8:00） 已发卡/Has sent",qslno);
//       提交数据库
        int insertStatus=mailMapper.insert(mail);
        if (insertStatus==0){
            return Result.fail("MailInsertFailed");
        }
//        返回前端确认
        return Result.success("successfully");

    }

    @Override
    public Result receive(String id) {
        //根据该id查询呼号是否存在
        String call = logMapper.selectById(Integer.parseInt(id)).getCallsign();
        //查询card表中是否有该call的记录
        if (cardMapper.selectById(call) == null) {
            //插入一个新的记录
            cardMapper.insert(new Card(call, "1", "0"));
        }
        //如果有，将receive字段设置位1，其他字段不变
        int updateReceive_status = cardMapper.updateReceive(call, "1");
        //如果更新失败
        if (updateReceive_status == 0) {
            return Result.fail("CardFailed");
        }
        //QSL_recieve_status设置为1
        int updateQslStatus = logMapper.updateQSL_Recv(id, "1");
        if (updateQslStatus == 0) {
            return Result.fail("QSL_StatusFailed");
        }
        //给Card表中的number字段加1
        int updateNumber = cardMapper.updateNumber(call);
        if (updateNumber == 0) {
            return Result.fail("CardFailed");
        }
        //返回成功
        return Result.success("successfully");

    }

    @Override
    public Result sign(String id) {
        //根据id查询log表中是否有该id
        //对id进行base64解码
        byte[] bytes = java.util.Base64.getDecoder().decode(id);
        id = new String(bytes);
        if (logMapper.selectById(Integer.parseInt(id)) == null) {
            return Result.fail("未查询到该id");
        }
        //根据id查询该id的呼号
        String call = logMapper.selectById(Integer.parseInt(id)).getCallsign();
        //查询card表中是否有该call的记录
        if (cardMapper.selectById(call) == null) {
            //插入一个新的记录
            cardMapper.insert(new Card(call, "1", "0"));
        }
        //如果有，将send字段设置位1，其他字段不变
        int updateSign_status = cardMapper.updateSend(call, "1");
        //如果更新失败
        if (updateSign_status == 0) {
            return Result.fail("Card表更新失败");
        }
        //QSL_status设置为3
        int updateQslStatus = logMapper.updateQSL_Send(id, "3");
        if (updateQslStatus == 0) {
            return Result.fail("QSL状态更新失败");
        }
        //给mail表中的qsl_mail_track 加上时间 已签收
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        //先查询QSL_mail_track 的数据
        String s = null;
        Mail mail = mailMapper.selectById(Integer.parseInt(id));
        if(mail==null) {
            s="Valid/发送数据缺失";
            int status =  mailMapper.insert(new Mail(Integer.parseInt(id),s + " \n" + time + " 已签收/Has signed"));
            if(status>0) return Result.success("successfully");
            else return  Result.fail(("失败了"));
        }
        else {
            s= mail.getMailTrack();
            int updateQslMailTrack = mailMapper.updateQSLMailTrack(Integer.parseInt(id), s + " \n" + time + " 已签收/Has signed");
            if (updateQslMailTrack == 0) {
                return Result.fail("QSL_mail_track更新失败");
            }
        }

        return Result.success("successfully");
    }

    @Override
    public Result ChangeCallsignCardStatus(String callsign, String type, String number) {
        if(type.equals("send")){
            //将log表的qsl_send字段设置为number值
            int updateQslSend = logMapper.updateQSL_Send_callsign(callsign, number);
            if (updateQslSend == 0) {
                return Result.fail("QSL_send未更新");
            }
        }
        else if(type.equals("receive")){
            //将log表的qsl_recv字段设置为number值
            int updateQslRecv = logMapper.updateQSL_Recv_callsign(callsign, number);
            if (updateQslRecv == 0) {
                return Result.fail("QSL_recv未更新");
            }
        }
        else{
            return Result.fail("type错误");
        }
        return Result.success("successfully");
    }

    @Override
    public Result getAllSendCard() {
//        首先获取在card表中send为1的呼号，查询之后，再查询log表中该呼号是否有qsl_send为1 的记录
        List<String> callsigns = cardMapper.selectAllSendCard();
        if (callsigns == null || callsigns.isEmpty()) {
            return Result.fail("NoData");
        }
//        遍历呼号，查询log表中是否存在为1的记录
        List<String> callsignList =  new ArrayList<>();
        for (String callsign : callsigns) {
            if (logMapper.hassend(callsign) >= 1) {
                callsignList.add(callsign);
            }
        }
//        返回结果
        if (callsignList == null || callsignList.isEmpty()) {
            return Result.fail("NoData");
        }
        return Result.success(callsignList);

    }

    @Override
    public Result getAllReceiveCard() {
//        首先获取在card表中receive为1的呼号，查询之后，再查询log表中该呼号是否有qsl_recv为1 的记录
        List<String> callsigns = cardMapper.selectAllReceiveCard();
        if (callsigns == null || callsigns.isEmpty()) {
            return Result.fail("NoData");
        }
//        遍历呼号，查询log表中是否存在为1的记录
        List<String> callsignList =  new ArrayList<>();
        for (String callsign : callsigns) {
            if (logMapper.hasrecv(callsign) >= 1) {
                callsignList.add(callsign);
            }
        }
//        返回结果
        if (callsignList == null || callsignList.isEmpty()) {
            return Result.fail("NoData");
        }
        return Result.success(callsignList);
    }
}

