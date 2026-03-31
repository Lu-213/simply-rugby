package gu2.common;

import lombok.Data;

/**
 * Result 类型是给前端返回类型的统一对象类型，里面包含code，msg，data
 * <T>这里面的T是Type的意思可以代替任何类型
 * 所以我们可以返回Result<Product>,Result<User>
 * code对应的就是ResultCode中的code
 * msg对应的就是ResultCode中的message
 * data可以是任何类型，可以是User，可以是Product，也可以是List
 * code和msg也可以自己去定义写，但建议在ResultCode中进行维护
 */
@Data
public class Result<T> {
    //状态码，类型是Integer（整型，不含小数点）
    private Integer code;
    //返回给用户显示的消息，类型是String（字符串）
    private String msg;
    //返回给用户要显示的数据，类型可以是任意的
    private T data;

    /**
     * 无参成功返回（仅code+默认msg，无data）
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMessage());
        return result;
    }

    /**
     * 带数据的成功返回（默认msg）
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    /**
     * 带数据+自定义消息的成功返回（适配业务提示）
     */
    public static <T> Result<T> success(T data, String msg) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    /**
     * 无参失败返回（默认code+msg）
     */
    public static <T> Result<T> failed() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.FAILED.getCode());
        result.setMsg(ResultCode.FAILED.getMessage());
        return result;
    }

    /**
     * 自定义消息的失败返回（默认code）
     */
    public static <T> Result<T> failed(String msg) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.FAILED.getCode());
        result.setMsg(msg);
        return result;
    }

    /**
     * 按ResultCode的失败返回（核心：适配你定义的所有枚举状态码）
     */
    public static <T> Result<T> failed(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMsg(resultCode.getMessage());
        return result;
    }

    /**
     * 自定义code+msg的失败返回（兼容临时场景）
     */
    public static <T> Result<T> failed(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}