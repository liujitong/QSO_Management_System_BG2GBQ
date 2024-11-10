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
 * @since 2024-10-03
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
    @TableField("Callsign")
    private String callsign;

    /**
     * 通联频率（可写为频率管理页面的中继or卫星）
     */
    @TableField("freq")
    private String freq;

    /**
     * 通联模式
     */
    @TableField("mode")
    private String mode;

    /**
     * 设备数据库识别id
     */
    @TableField("device_self_id")
    private String deviceSelfId;

    /**
     * 自身天线系统
     */
    @TableField("ant_self")
    private String antSelf;

    /**
     * 通联时间(UTC)
     */
    @TableField("time_utc")
    private LocalDateTime timeUtc;

    /**
     * 通联时间(BJT）
     */
    @TableField("time")
    private LocalDateTime time;

    /**
     * 自身信号报告
     */
    @TableField("RST_self")
    private String rstSelf;

    /**
     * 对方信号报告
     */
    @TableField("RST_othe")
    private String rstOthe;

    /**
     * 自身功率
     */
    @TableField("wat_self")
    private String watSelf;

    /**
     * 对方功率
     */
    @TableField("wat_othe")
    private String watOthe;

    /**
     * 对方设备、天馈
     */
    @TableField("device_ant_other")
    private String deviceAntOther;

    /**
     * 对方QTH，可以使用经纬度
     */
    @TableField("QTH_other_jingwei")
    private String qthOtherJingwei;

    /**
     * 对方QTH，梅登海德
     */
    @TableField("QTH_other_meideng")
    private String qthOtherMeideng;

    /**
     * QSL状态（0无需卡片，1未发，2已发，3签收）
     */
    @TableField("QSL_status")
    private String qslStatus;

    /**
     * QSL状态（0未收到，1已收到）
     */
    @TableField("QSL_recieve_status")
    private String qslRecieveStatus;

    /**
     * 邮寄状态（平信/挂号)，这里需要填写中国邮政的挂号信函追踪号码，平信不用
     */
    @TableField("QSL_mail_status")
    private String qslMailStatus;

    /**
     * QSL卡片编号
     */
    @TableField("QSLno")
    private String qSLno;

    /**
     * QSL卡片挂号追踪状态
     */
    @TableField("QSL_mail_track")
    private String qslMailTrack;

    /**
     * 备注
     */
    @TableField("Note")
    private String note;

    /**
     * id的Base64编码
     */
    @TableField(exist = false)
    private String idBase64;

    /**
     * 通过呼号获取的国别简拼
     */
    @TableField(exist = false)
    private String region;
}
