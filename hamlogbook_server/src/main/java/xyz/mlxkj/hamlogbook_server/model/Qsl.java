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
 * @since 2025-01-02
 */
@Getter
@Setter
@TableName("qsl")
public class Qsl implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("qslno")
    private String qslno;

    /**
     * 图床
     */
    @TableField("Link")
    private String link;
}
