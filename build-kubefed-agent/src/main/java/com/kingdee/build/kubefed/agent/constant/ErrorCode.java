package com.kingdee.build.kubefed.agent.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
* @author 高伟
* @date  2020/4/7 14:12
* @descrption 错误码常量类
*/
@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS_CODE(0, "Success"),
    FAIL_CODE(1, "Fail"),
    BAD_REQUEST(400, "Bad Request"),
    NOT_AUTHORIZATION(401, "NotAuthorization"),
    NOT_FOUND_REQUEST(404, "Not Found Request Path"),
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),
    NOT_ACCEPTABLE(406, "Not Acceptable"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),

    LOGIN_FIRST(999, "Please Log In First"),

    RUNTIME_EXCEPTION(1000, "服务运行异常"),
    NULL_POINTER_EXCEPTION(1001, "Server NullPointerException"),
    CLASS_CAST_EXCEPTION(1002, "Server ClassCastException"),
    IO_EXCEPTION(1003, "Server IOException"),
    NO_SUCH_METHOD_EXCEPTION(1004, "Server NoSuchMethodException"),
    INDEX_OUT_OF_BOUNDS_EXCEPTION(1005, "Server IndexOutOfBoundsException"),
    CONNECT_EXCEPTION(1006, "Server ConnectException"),
    ERROR_MEDIA_TYPE(1007, "Content-type Error"),
    EMPTY_REQUEST_BOYD(1008, "Params Body Can Not Emply"),
    ERROR_REQUEST_BOYD(1009, "Params Body Error"),
    ERROR_VERSION(2000, "Version Error"),
    ERROR_FORMAT_PARAMETER(2001, "Parameter Format Error"),
    GITLAB_EXCEPTION(2002, "gitlab API异常"),
    PULL_SUCCESS(2003,"拉取代码成功"),
    PULL_EXCEPTION(2004,"拉取代码异常"),
    BRANCH_NAME_ERROR(2005,"分支名称不符合规范！请仔细检查gitlab仓库！")
    ;


    private Integer code;
    private String msg;

}
