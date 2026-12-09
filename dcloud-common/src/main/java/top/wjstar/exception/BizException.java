package top.wjstar.exception;

import lombok.Data;
import top.wjstar.enums.BizCodeEnum;

/**
 * @author wxvirus
 */
@Data
public class BizException extends RuntimeException {

    private Integer code;
    private String msg;

    public BizException(BizCodeEnum bizCodeEnum) {
        super(bizCodeEnum.getMessage());
        this.code = bizCodeEnum.getCode();
        this.msg = bizCodeEnum.getMessage();
    }
}
