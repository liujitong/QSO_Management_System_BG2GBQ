package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-02
 */
@Getter
@Setter
@TableName("card")
public class Card implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("callsign")
    private String callsign;

    /**
     * 0 来卡未收，1来卡已收
     */
    @TableField("receive")
    private String receive;

    /**
     * 0 未发卡，1已发卡，2无需我发卡
     */
    @TableField("send")
    private String send;

    /**
     * 最新更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 收到卡片数量
     */
    @TableField("number")
    private Integer number;

    public Card(String call, String number, String number1) {
        callsign=call;
        receive=number;
        send=number1;
    }
}
