package com.kingdee.build.kubefed.agent.vo;


import com.kingdee.build.kubefed.agent.constant.ErrorCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* @author 高伟
* @date  2020/4/7 14:09
* @descrption 接口返回统一封装对象
*/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "DataResult")
public class DataResult<T> {

    @ApiModelProperty(value = "状态码",position = 1)
    private Integer errorCode;
    @ApiModelProperty(value = "状态标识",position = 2)
    private Boolean success;
    @ApiModelProperty(value = "错误信息",position = 3)
    private String error;
    @ApiModelProperty(value = "返回数据",position = 4)
    private T data;

    public DataResult<T> success() {
        this.errorCode = ErrorCode.SUCCESS_CODE.getCode();
        this.success = true;
        this.error = null;
        return this;
    }


    public DataResult<T> success(T data) {
        this.errorCode = ErrorCode.SUCCESS_CODE.getCode();
        this.error = null;
        this.success = true;
        this.data = data;
        return this;
    }


    public DataResult<T> fail(String message) {
        this.errorCode = ErrorCode.FAIL_CODE.getCode();
        this.error = message;
        this.success = false;
        return this;
    }

    public DataResult<T> fail(int errorCode, String message) {
        this.errorCode = errorCode;
        this.success = false;
        this.error = message;
        return this;
    }

}
