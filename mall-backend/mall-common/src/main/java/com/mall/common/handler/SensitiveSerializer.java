package com.mall.common.handler;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.mall.common.annotation.Sensitive;
import com.mall.common.annotation.SensitiveType;

import java.io.IOException;

public class SensitiveSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private SensitiveType type;

    public SensitiveSerializer() {}

    public SensitiveSerializer(SensitiveType type) {
        this.type = type;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || type == null) {
            gen.writeString(value);
            return;
        }
        gen.writeString(desensitize(value, type));
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        if (property == null) {
            return prov.findNullValueSerializer(null);
        }

        Sensitive annotation = property.getAnnotation(Sensitive.class);
        if (annotation != null && String.class.equals(property.getType().getRawClass())) {
            return new SensitiveSerializer(annotation.type());
        }
        // 返回默认的String序列化器，避免无限递归
        return prov.findValueSerializer(String.class);
    }

    public static String desensitize(String value, SensitiveType type) {
        if (StrUtil.isBlank(value)) return value;

        return switch (type) {
            case PHONE -> desensitizePhone(value);
            case ID_CARD -> desensitizeIdCard(value);
            case EMAIL -> desensitizeEmail(value);
            case BANK_CARD -> desensitizeBankCard(value);
            case NAME -> desensitizeName(value);
        };
    }

    private static String desensitizePhone(String phone) {
        if (phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private static String desensitizeIdCard(String idCard) {
        if (idCard.length() < 8) return idCard;
        return idCard.substring(0, 3) + "***********" + idCard.substring(idCard.length() - 4);
    }

    private static String desensitizeEmail(String email) {
        int index = email.indexOf("@");
        if (index <= 1) return email;
        return email.substring(0, 1) + "****" + email.substring(index);
    }

    private static String desensitizeBankCard(String card) {
        if (card.length() < 8) return card;
        return card.substring(0, 4) + " **** **** " + card.substring(card.length() - 4);
    }

    private static String desensitizeName(String name) {
        if (name.length() < 2) return name;
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }
}
