package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-08
 */
@Getter
@Setter
@TableName("mail")
public class Mail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("logid")
    private Integer logid;

    /**
     * 邮寄方式（中国邮政挂号信函、中国邮政平信、卡片局、其他）
     */
    @TableField("mail_way")
    private String mailWay;

    /**
     * 单号（仅中国邮政挂号信函使用）
     */
    @TableField("mail_no")
    private String mailNo;

    /**
     * 发送的跟踪
     */
    @TableField("mail_track")
    private String mailTrack;

    /**
     * 发送出去的卡片编号
     */
    @TableField("qslno")
    private String qslno;



    public Mail(int i, String s) {
        this.logid=i;
        this.mailTrack=s;
    }

    public Mail(int i, String mailWay, String mailNo, String s, String qslno) {
        this.logid=i;
        this.mailWay=mailWay;
        this.mailNo=mailNo;
        this.mailTrack=s;
        this.qslno=qslno;
    }
}
