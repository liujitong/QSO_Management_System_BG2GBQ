package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.service.ICardService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@RestController
@RequestMapping("/card")
public class CardController {
    @Autowired
    private ICardService cardService;

    @GetMapping("/getList")
    public Result getList(@RequestParam(value = "currentPage", defaultValue = "1", required = false) Integer currentPage,
                          @RequestParam(value = "pageSize", defaultValue = "3", required = false) Integer pageSize,
                          @RequestParam(value = "callsign", required = false) String callsign){
        return cardService.getList(currentPage, pageSize, callsign);
    }
    @PostMapping("/send")
    public Result send(@RequestParam("id") String id, @RequestParam("mail_way") String mail_way, @RequestParam("MailNo") String mail_no, @RequestParam("qslno") String qslno){
        return cardService.send(id,mail_way,mail_no,qslno);
    }
    @PostMapping("/receive")
    public Result receive(@RequestParam("id") String id){
        return cardService.receive(id);
    }
    //签收卡片
    @PostMapping("/sign")
    public Result sign(@RequestParam("id") String id){
        return cardService.sign(id);
    }
    //给指定呼号的卡片的相应的QSL状态进行修改
    @PostMapping("/changeCallsignCardStatus")
    public Result ChangeCallsignCardStatus(@RequestParam("callsign") String callsign,
                                           @RequestParam("type") String type,
                                           @RequestParam("number") String number){
//        System.out.println(callsign+" "+type+" "+number);
        return cardService.ChangeCallsignCardStatus(callsign,type,number);
    }
//    获取全部已发卡但log表中存在未发卡的呼号列表
    @GetMapping("/getAllSendCard")
    public Result getAllSendCard(){
        return cardService.getAllSendCard();
    }
//    获取全部已收卡但log表中存在未收卡的呼号列表
    @GetMapping("/getAllReceiveCard")
    public Result getAllReceiveCard(){
        return cardService.getAllReceiveCard();
    }
}
