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
 * @since 2024-10-04
 */
@Getter
@Setter
@TableName("freq")
public class Freq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    @TableId("name")
    private String name;

    /**
     * 发送频率
     */
    @TableField("freq_s")
    private String freqS;

    /**
     * 接收频率
     */
    @TableField("freq_r")
    private String freqR;

    /**
     * 亚音情况或者数字模式等情况说明
     */
    @TableField("fr_Mode")
    private String frMode;

    /**
     * 补充内容
     */
    @TableField("Note")
    private String note;
}
