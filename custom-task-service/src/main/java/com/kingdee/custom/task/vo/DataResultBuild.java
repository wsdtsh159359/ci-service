package com.kingdee.custom.task.vo;


public class DataResultBuild {

    public static <T> DataResult<T> success() {

        return new DataResult<T>().success();

    }

    public static <T> DataResult<T> success(T data) {
        return new DataResult<T>().success(data);

    }

    public static <T> DataResult<T> fail(String message) {
        return new DataResult<T>().fail(message);

    }

    public static <T> DataResult<T> fail(int status, String message) {
        return new DataResult<T>().fail(status,  message);

    }

}
