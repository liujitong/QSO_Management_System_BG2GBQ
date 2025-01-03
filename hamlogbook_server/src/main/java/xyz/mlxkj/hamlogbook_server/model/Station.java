package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.IdType;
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
@TableName("station")
public class Station implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 台站地址Id
     */
    @TableId(value = "stationid", type = IdType.AUTO)
    private Integer stationid;

    /**
     * 台站名称
     */
    @TableField("stationname")
    private String stationname;

    /**
     * 台站梅登海登坐标
     */
    @TableField("grid")
    private String grid;

    /**
     * 经纬度或者以地点
     */
    @TableField("location")
    private String location;

    /**
     * 备注
     */
    @TableField("note")
    private String note;
}
