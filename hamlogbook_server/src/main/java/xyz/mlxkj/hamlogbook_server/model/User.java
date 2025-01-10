package xyz.mlxkj.hamlogbook_server.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.HashMap;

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
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增用户id
     */
    @TableId(value = "userid", type = IdType.AUTO)
    private Integer userid;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 邮箱账户
     */
    @TableField("email")
    private String email;

    /**
     * 用户组,在这里我们拿0代表admin
     */
    @TableField("groupid")
    private String groupid;

    //根据User生成TO HASHMAP
    public HashMap<String, String> toHashMap() {
        HashMap<String, String> map = new HashMap<>();
        map.put("userid", userid.toString());
        map.put("username", username);
        map.put("nickname", nickname);
        map.put("email", email);
        map.put("groupid", groupid);
        return map;
    }
}
