package com.web01.utils;

import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.origin.OriginTrackedValue;
import org.springframework.core.io.ClassPathResource;

import java.util.Map;

/**
 * 加载YML文件，通过属性名称获取值
 *
 * @author Kevin.Z
 * @version 2018/11/9
 */
@SuppressWarnings("unchecked")
public class Global {
    private static Map<Object, OriginTrackedValue> map = null;

    static {
        try {
            map = (Map<Object, OriginTrackedValue>) new YamlPropertySourceLoader().
                    load("application.yml", new ClassPathResource("application.yml")).
                    get(0).getSource();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Global() {
    }

    /**
     * 根据属性获取配置文件(application.yml) 中对应的值
     *
     * @param pro   属性，如：aliyun.mpsRegionId
     * @return  对应的值，如：cn-hangzhou
     */
    public static String getProperty(String pro) {
        OriginTrackedValue o = map.get(pro);
        return o == null ? null : (String) o.getValue();
    }
}
