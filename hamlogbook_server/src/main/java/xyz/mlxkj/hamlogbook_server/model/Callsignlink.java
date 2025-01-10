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
 * @since 2025-01-09
 */
@Getter
@Setter
@TableName("callsignlink")
public class Callsignlink implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("callsign")
    private String callsign;

    @TableField("userid")
    private Integer userid;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String nickname;
}
