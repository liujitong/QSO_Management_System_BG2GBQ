package xyz.mlxkj.hamlogbook_server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.mlxkj.hamlogbook_server.common.Result;
import xyz.mlxkj.hamlogbook_server.service.ICardService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 刘纪彤
 * @since 2024-11-10
 */
@RestController
@RequestMapping("/card")
public class CardController {
    @Autowired
    private ICardService cardService;

    @RequestMapping("/send_a_card")
    public Result send_a_card(@RequestParam("id") String id, @RequestParam("mail_way") String mail_way, @RequestParam("MailNo") String mail_no, @RequestParam("QSL_card_no") String qsl_card_no){
        return cardService.send_a_card(id,mail_way,mail_no,qsl_card_no);
    }
    @RequestMapping("/receive_a_card")
    public Result receive_a_card(@RequestParam("id") String id){
        return cardService.receive_a_card(id);
    }
    //签收卡片
    @RequestMapping("/sign_a_card")
    public Result sign_a_card(@RequestParam("id") String id){
        return cardService.sign_a_card(id);
    }
}
