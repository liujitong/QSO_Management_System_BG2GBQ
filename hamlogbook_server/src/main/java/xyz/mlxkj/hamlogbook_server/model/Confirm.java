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
@TableName("confirm")
public class Confirm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 对应日志表的id
     */
    @TableId("logid")
    private Integer logid;

    /**
     * 确认时间(存储UTC时间)
     */
    @TableField("confirm_time")
    private LocalDateTime confirmTime;

    /**
     * 0 无需卡片1 需要卡片2 先前已交换过		
     */
    @TableField("card_need")
    private String cardNeed;

    public Confirm(Integer id) {
        this.logid = id;
    }
    public Confirm(Integer id,LocalDateTime time) {
        this.logid = id;
        this.confirmTime = time;
    }
    public Confirm(Integer id, LocalDateTime time, String cardNeed) {
        this.logid = id;
        this.confirmTime = time;
        this.cardNeed = cardNeed;
    }
}
