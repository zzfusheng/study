package com.bjy.study.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonUtil {
    private static final Logger log = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public JsonUtil() {
    }

    public static String toJsonString(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (IOException var2) {
            log.error("生成对象json字符串失败，对象：{}", object);
            throw new RuntimeException(var2);
        }
    }

    public static Map<String, Object> toMap(String jsonString) {
        return (Map)fromJson(jsonString, Map.class);
    }

    public static Map<String, Object> toMap(Object object) {
        try {
            return (Map)OBJECT_MAPPER.readValue(toJsonString(object), new TypeReference<HashMap>() {
            });
        } catch (Exception var2) {
            throw new RuntimeException(var2);
        }
    }

    public static <E> List<E> toList(String json, Class<E> clazz) {
        try {
            List<E> list = (List)OBJECT_MAPPER.readValue(json, OBJECT_MAPPER.getTypeFactory().constructCollectionType(ArrayList.class, clazz));
            if (list == null) {
                list = new ArrayList();
            }

            return (List)list;
        } catch (Exception var4) {
            log.error("转换json字符串为list集合失败，json为：{}，类名为：{}", json, clazz.getName());
            throw new RuntimeException(var4);
        }
    }

    public static <T> T fromJson(String jsonString, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(jsonString, clazz);
        } catch (IOException var3) {
            log.error("转换json字符串为对象失败，json为：{}，类名为：{}", jsonString, clazz.getName());
            throw new RuntimeException(var3);
        }
    }

    public static JsonNode toNode(String json) {
        try {
            return (JsonNode)OBJECT_MAPPER.readValue(json, JsonNode.class);
        } catch (Exception var2) {
            log.error("转换json字符串为json结点失败，json为：{}", json);
            throw new RuntimeException(var2);
        }
    }

    static {
        OBJECT_MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }
}
