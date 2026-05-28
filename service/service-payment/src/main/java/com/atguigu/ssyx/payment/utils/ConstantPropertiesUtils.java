package com.atguigu.ssyx.payment.utils;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 微信支付配置工具类（整合@ConfigurationProperties，避免@Value报错）
 */
@Component
@ConfigurationProperties(prefix = "weixin") // 绑定yml中weixin节点的配置
public class ConstantPropertiesUtils {
    // 1. 非静态属性，用于接收yml注入的值（名称与yml中weixin下的key完全一致）
    private String appid;
    private String partner;
    private String partnerkey;
    private String notifyurl;
    private String cert;

    // 2. 静态属性，保持你原来的使用方式（全局调用）
    public static String APPID;
    public static String PARTNER;
    public static String PARTNERKEY;
    public static String NOTIFYURL;
    public static String CERT;

    // 3. 初始化方法：将非静态属性赋值给静态属性（@PostConstruct在Bean初始化后执行）
    @PostConstruct
    public void init() {
        APPID = this.appid;
        PARTNER = this.partner;
        PARTNERKEY = this.partnerkey;
        NOTIFYURL = this.notifyurl;
        CERT = this.cert;
    }

    // 4. 必须生成getter/setter方法（Spring通过setter注入yml配置值）
    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public String getPartnerkey() {
        return partnerkey;
    }

    public void setPartnerkey(String partnerkey) {
        this.partnerkey = partnerkey;
    }

    public String getNotifyurl() {
        return notifyurl;
    }

    public void setNotifyurl(String notifyurl) {
        this.notifyurl = notifyurl;
    }

    public String getCert() {
        return cert;
    }

    public void setCert(String cert) {
        this.cert = cert;
    }
}