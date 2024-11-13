package xyz.mlxkj.hamlogbook_server.common;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

//定义通用返回结果
@Data
@Getter
@Setter
public class Result implements Serializable{
    String code;
    String message;
    Object data;
    //成功返回
    public static Result success(Object data) {
        Result result = new Result();
        result.setCode("200");
        result.setMessage("success");
        result.setData(data);
        return result;
    }
    //带message的成功返回
    public static Result success(String message) {
        Result result = new Result();
        result.setCode("200");
        result.setMessage(message);
        return result;
    }
    //失败返回
    public static Result fail(String code, String message) {
        Result result = new Result();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
    //失败默认返回
    public static Result fail() {
        Result result = new Result();
        result.setCode("500");
        result.setMessage("fail");
        return result;
    }
    //只有消息的失败返回
    public static Result fail(String message) {
        Result result = new Result();
        result.setCode("500");
        result.setMessage(message);
        return result;
    }
}
