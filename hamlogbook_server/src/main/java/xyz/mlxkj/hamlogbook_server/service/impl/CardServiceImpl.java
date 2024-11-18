package xyz.mlxkj.hamlogbook_server.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.dao.LogMapper;
import xyz.mlxkj.hamlogbook_server.dao.QslMapper;
import xyz.mlxkj.hamlogbook_server.model.Card;
import xyz.mlxkj.hamlogbook_server.dao.CardMapper;
import xyz.mlxkj.hamlogbook_server.service.ICardService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-10
 */
@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements ICardService {

    @Autowired
    private CardMapper cardMapper;
    @Autowired
    private LogMapper logMapper;
    @Autowired
    private QslMapper qslMapper;
    @Override
    public Result send_a_card(String id, String mailWay, String mailNo, String qslCardNo) {
        //根据id查询log表中是否有该id
        //首先将id转换成为int类型
        if(logMapper.selectById(Integer.parseInt(id))==null){
            return Result.fail("未查询到该id");
        }
        //查询该id下的QSL_status是否为1或0
        if(!logMapper.selectById(Integer.parseInt(id)).getQslStatus().equals("2")&&!logMapper.selectById(Integer.parseInt(id)).getQslStatus().equals("0")){
            return Result.fail("先前此ID已办理QSL发送请求，此请求被禁止了哦");
        }
        //根据id查询该id的呼号
        String call = logMapper.selectById(Integer.parseInt(id)).getCallsign();
        //查询Qsl表中是否有qslCardNo的记录
        if(qslMapper.selectById(qslCardNo)==null){
            return Result.fail("未查询到id为"+qslCardNo+"的卡片");
        }
        //判断mail_way是否为中国邮政平信、中国邮政国内挂号信、中国邮政国际挂号信、卡片局中的一个，如果不是返回错误
        if(!mailWay.equals("中国邮政平信")&&!mailWay.equals("中国邮政国内挂号信")&&!mailWay.equals("中国邮政国际挂号信")&&!mailWay.equals("卡片局")){
            return Result.fail("邮寄方式错误");
        }
        //更新log表中该id下的QSL_mail_status
        if(mailWay.equals("中国邮政平信")||mailWay.equals("卡片局")) {
            int updateMailStatus = logMapper.updateQslMailStatus(id, mailWay);
            if (updateMailStatus == 0) {
                return Result.fail("MailStatus更新失败");
            }
        }else if(mailWay.equals("中国邮政国内挂号信")||mailWay.equals("中国邮政国际挂号信")){
            int updateMailStatus = logMapper.updateQslMailStatus(id, mailWay+" "+mailNo);
            if (updateMailStatus == 0) {
                return Result.fail("MailStatus更新失败");
            }
        }
        //将log表中该id下的QSL_status设置为2
        int updateQslStatus=logMapper.updateQslStatus(id,"2");
        if(updateQslStatus==0){
            return Result.fail("QSL状态更新失败");
        }
        //更新改id下的qsl_card_no字段位qslCardNo
        int updateStatus=logMapper.updateQslNo(id,qslCardNo);
        if(updateStatus==0) {
            return Result.fail("QSL更新失败");
        }
        //查询card表中是否有该call的记录
        if(cardMapper.selectById(call)==null){
            //插入一个新的记录
            cardMapper.insert(new Card(call,"0","1"));
        }else{
            //如果有，将send字段设置位1，其他字段不变
            int updateSend_status=cardMapper.updateSend(call,"1");
            if(updateSend_status==0){
                return Result.fail("Card表更新失败");
            }
        }
        //如果以上流程均成功，返回成功
        return Result.success("successfully");
    }

}
