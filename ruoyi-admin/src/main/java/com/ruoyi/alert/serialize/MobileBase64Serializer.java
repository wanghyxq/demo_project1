package com.ruoyi.alert.serialize;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.util.Base64;
import java.io.IOException;

public class MobileBase64Serializer extends JsonSerializer<String> {

    private static final Base64.Encoder encoder = Base64.getEncoder();

    @Override
    public void serialize(String msisdn, JsonGenerator gen, SerializerProvider provider)
            throws IOException {
        if (msisdn != null && !msisdn.trim().isEmpty()) {
            // 将手机号进行Base64编码
            String encodedMobile = encoder.encodeToString(msisdn.getBytes());
            gen.writeString(encodedMobile);
        } else {
            gen.writeString(msisdn);
        }
    }
}