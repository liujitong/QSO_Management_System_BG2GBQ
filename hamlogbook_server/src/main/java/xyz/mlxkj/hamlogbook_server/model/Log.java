package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.IdType;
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
 * @since 2025-01-08
 */
@Getter
@Setter
@TableName("log")
public class Log implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 呼号
     */
    @TableField("callsign")
    private String callsign;

    /**
     * 通联频率（如果通联异频，可以考虑填写频率id）
     */
    @TableField("freq")
    private String freq;

    /**
     * 通联模式
     */
    @TableField("mode")
    private String mode;

    /**
     * 自身设备的5位id
     */
    @TableField("device_id")
    private String deviceId;

    /**
     * 天馈
     */
    @TableField("ant")
    private String ant;

    /**
     * 数据库一律采用北京时间
     */
    @TableField("time")
    private LocalDateTime time;

    /**
     * 自身信号报告
     */
    @TableField("rst_s")
    private String rstS;

    /**
     * 对方信号报告
     */
    @TableField("rst_o")
    private String rstO;

    /**
     * 自身功率
     */
    @TableField("watt_s")
    private String wattS;

    /**
     * 对方功率
     */
    @TableField("watt_o")
    private String wattO;

    /**
     * 对方设备/天馈
     */
    @TableField("device_o")
    private String deviceO;

    /**
     * 对方网格
     */
    @TableField("qth_o_grid")
    private String qthOGrid;

    /**
     * 经纬度坐标
     */
    @TableField("qth_o_loc")
    private String qthOLoc;

    /**
     * QSL发送状态（0无需卡片，1未发，2已发，3签收，4先前已发）
     */
    @TableField("qsl_send")
    private String qslSend;

    /**
     * QSL接收状态（0未收到，1已收到，2先前已收）
     */
    @TableField("qsl_receive")
    private String qslReceive;

    /**
     * 备注
     */
    @TableField("note")
    private String note;

    /**
     * 自身台站ID（也就是自己的QTH）
     */
    @TableField("station")
    private Integer station;

    //    呼号对应region，不在数据库中
    @TableField(exist = false)
    private String region;

//    Base64Id
    @TableField(exist = false)
    private String Base64Id;

//    呼号对应mail_way,mailNo,qslNo
    @TableField(exist = false)
    private String mailWay;

    @TableField(exist = false)
    private String mailNo;

    @TableField(exist = false)
    private String qslno;

    @TableField(exist = false)
    private String MailTrack;
}
