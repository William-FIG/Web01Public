package com.web01.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Map;

/**
 * UserData={"MessageCallback":"{"CallbackURL":"http://test.test.com"}",
 * "Extend":"{"localId":"xxx", "test":"www"}"
 * }
 *
 * @author Kevin.Z
 * @version 2018/10/9
 * vod 接口 的自定义数据
 */
@Data
public class UserData {
    /**
     * "CallbackURL":"http://test.test.com"
     */
    @JSONField(name = "MessageCallback")
    private Map<String, Object> messageCallback;

    /**
     * "localId":"xxx", "test":"www"
     */
    @JSONField(name = "Extend")
    private Map<String, Object> extend;


}
