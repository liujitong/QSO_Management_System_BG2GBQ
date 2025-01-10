package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author 刘纪彤
 * @since 2025-01-09
 */
@Getter
@Setter
@TableName("callsignapply")
public class Callsignapply implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "applyid", type = IdType.AUTO)
    private Integer applyid;

    /**
     * 呼号
     */
    @TableField("callsign")
    private String callsign;

    /**
     * 用户名
     */
    @TableField("userid")
    private Integer userid;

    /**
     * 升级时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 0未审核，1已通过，2已拒绝
     */
    @TableField("apply_status")
    private String applyStatus;

    //有参构造
//    public Callsignapply(String callsign, Integer userid, LocalDateTime updateTime, String applyStatus) {
//        this.callsign = callsign;
//        this.userid = userid;
//        this.updateTime = updateTime;
//        this.applyStatus = applyStatus;
//    }
}
