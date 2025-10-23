package com.web01.response;

import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.annotations.ApiModel;

/**
 * @Author:hzg
 * @Date:Created in 9:30 2022/4/15
 * @Description: 返回结果状态码
 */
@ApiModel(value = "返回状态码", description = "返回状态码")
public enum ResponseCode {
    SUCCESS(1, "成功"),
    FAIL(-1, "失败"),

    LOGIN_FAIL_NO_BIND(101, "登录失败,请先绑定相关第三方帐号!"),
    LOGIN_FAIL_NO_USER(102, "登录失败,请先注册帐号!"),

    LOGIN_FAIL(201, "登录失败"),
    LOGIN_ERR(202, "登录异常"),
    TOKEN_FAIL(203, "Token失效,请登录"),

    ROLE_NULL(204, "未设置角色,不能正常使用"),
    PHONE_NULL(210, "未绑定手机,不能正常使用"),
    ACCESS_DENIED(250, "无权访问"),


    LOGIN_SMS_THIRD(205, "第三方帐号过期,请重新登录!"),

    SERVER_ERR(500, "服务异常"),
    LOGIC_ERR(501, "业务异常"),
    REPEAT_NAME_ERR(502, "名称重复"),
    NOT_DELETE_CATEGORY(503, "不可删除有子节点的分类"),
    PARAMS_NOT_EXIST(1000, "参数缺失"),
    NOT_USER(504, "用户不存在"),
    NOT_SKU(505, "SKU不存在或者已下架"),
    NOT_PROD(506, "商品不存在或者已下架"),
    NOT_STOCKS(507, "库存不足"),
    STOCKS_ERROR(508, "商品太火爆了,下单失败"),
    NOT_USER_ADDRESS(509, "用户收货地址不存在"),
    NOT_ORDER_ITEM(510, "先行订单项不存在或已被使用"),
    STATUS_OUT(511, "付款状态已过期"),
    CREATE_ORDER_ERROR(512, "生成订单失败"),
    NO_RESERVE_ORDER(513, "不是预定订单"),
    Over_RESTRICT_NUMBER(514, "超过限购数量"),
    ALREADY_EXIT_PRODNAME(515, "存在相同的商品"),
    REFUND_FAIL(516, "退款失败"),
    NOT_REPLENISH_ORDER_ITEM(517, "补款订单项不存在或已被使用"),
    NOT_ORDER(518, "订单不存在"),
    CREATE_ORDER_ITEM_ERROR(519, "生成订单项失败"),
    CREATE_ORDER_DETAILS_ERROR(520, "生成订单详情失败"),
    NOT_ORDER_COURIER(521, "订单快递信息不存在"),
    GET_LOGISTICS_ERROR(522, "获取物流信息失败"),
    NUT_SYNC_LOGISTICS(523, "请勿重复同步物流,时间间隔30s一次"),
    NUT_REFRESH_LOGISTICS(524, "请勿重复刷新物流,时间间隔1分钟一次"),
    SUBTRACT_AMOUNT_ERROR(525, "扣减账户余额失败"),
    NOT_ALI_INFO(526, "没有绑定支付宝或者真实姓名"),
    NOT_REPEAT_WITHDRAW(527, "正在提现中,请不要重复操作"),
    NOT_NOTIFY_ID(528, "通知ID不存在"),
    ADD_AMOUNT_ERROR(529, "添加账户余额失败"),

    SQL_CONSTRAINTVIOLATION_ERROR(1001, "违反约束，操作失败"),
    SQL_SYNTAXERROR_ERROR(1002, "SQL语句错误"),

    PARAMS_ERR(1001, "参数异常");


    private int code;
    private String msg;

    ResponseCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }

    @JsonValue
    public String showInfo() {
        return this.name() + "(" + this.code + "," + this.msg + ")";
    }

}
