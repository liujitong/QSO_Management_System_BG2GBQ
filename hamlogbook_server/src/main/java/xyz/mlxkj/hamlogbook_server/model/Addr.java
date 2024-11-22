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
 * @since 2024-11-22
 */
@Getter
@Setter
@TableName("addr")
public class Addr implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 呼号
     */
    @TableId("callsign")
    private String callsign;

    /**
     * 地址
     */
    @TableField("address")
    private String address;

    /**
     * 联系电话
     */
    @TableField("telephone")
    private String telephone;

    /**
     * 姓名
     */
    @TableField("name")
    private String name;

    /**
     * 邮政编码
     */
    @TableField("zip_code")
    private String zipCode;
}
