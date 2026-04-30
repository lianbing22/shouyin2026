package com.fuint.common.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fuint.common.dto.pay.DaxPayNotifyPayload;
import com.fuint.common.dto.pay.PayCreateResult;
import com.fuint.repository.model.MtOrder;
import com.fuint.repository.model.PayOrder;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class DaxPayGateway {

    @Value("${daxpay.base-url:}")
    private String baseUrl;

    @Value("${daxpay.app-id:fuint-food}")
    private String appId;

    @Value("${daxpay.sign-key:}")
    private String signKey;

    @Value("${daxpay.create-path:/gateway/pay}")
    private String createPath;

    @Value("${daxpay.notify-url:}")
    private String notifyUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PayCreateResult createPayOrder(MtOrder order, PayOrder payOrder, String openId) {
        Map<String, Object> body = new HashMap<>();
        body.put("appId", appId);
        body.put("bizOrderNo", payOrder.getPaySn());
        body.put("orderNo", order.getOrderSn());
        body.put("title", "餐饮订单-" + order.getOrderSn());
        body.put("channel", "WECHAT");
        body.put("payScene", payOrder.getPayScene());
        body.put("amount", payOrder.getAmount());
        body.put("openId", openId);
        body.put("notifyUrl", notifyUrl);

        Map<String, Object> response = post(createPath, body);
        PayCreateResult result = new PayCreateResult();
        result.setPaySn(payOrder.getPaySn());
        result.setPayChannel("WECHAT");
        result.setPayParams(extractPayParams(response));
        return result;
    }

    public boolean verifyNotify(String body, Map<String, String> headers) {
        if (StringUtils.isBlank(signKey)) {
            return false;
        }
        String timestamp = firstHeader(headers, "timestamp", "x-daxpay-timestamp", "Daxpay-Timestamp");
        String nonce = firstHeader(headers, "nonce", "x-daxpay-nonce", "Daxpay-Nonce");
        String sign = firstHeader(headers, "sign", "x-daxpay-sign", "Daxpay-Sign");
        if (StringUtils.isBlank(sign)) {
            return false;
        }
        String payload = StringUtils.defaultString(timestamp) + "\n" + StringUtils.defaultString(nonce) + "\n" + body;
        return sign.equalsIgnoreCase(hmacSha256(payload, signKey)) || sign.equalsIgnoreCase(hmacSha256(body, signKey));
    }

    public DaxPayNotifyPayload parseNotify(String body) throws Exception {
        Map map = objectMapper.readValue(body, Map.class);
        Map data = map.get("data") instanceof Map ? (Map) map.get("data") : map;
        DaxPayNotifyPayload payload = new DaxPayNotifyPayload();
        payload.setPaySn(text(data, "paySn", "bizOrderNo", "businessNo"));
        payload.setBizOrderNo(text(data, "orderSn", "orderNo"));
        payload.setDaxTradeNo(text(data, "daxTradeNo", "tradeNo"));
        payload.setChannelTradeNo(text(data, "channelTradeNo", "outTradeNo"));
        payload.setStatus(text(data, "status", "tradeStatus"));
        payload.setAmount(decimal(data, "amount", "payAmount"));
        payload.setPaidTime(new Date());
        return payload;
    }

    private Map<String, Object> post(String path, Map<String, Object> body) {
        if (StringUtils.isBlank(baseUrl)) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("payParams", new HashMap<String, Object>());
            return fallback;
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Daxpay-App-Id", appId);
        headers.add("Daxpay-Sign", hmacSha256(body.toString(), signKey));
        ResponseEntity<Map> response = restTemplate.exchange(baseUrl + path, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
        return response.getBody() == null ? new HashMap<String, Object>() : response.getBody();
    }

    private Map<String, Object> extractPayParams(Map<String, Object> response) {
        Object data = response.get("data");
        if (data instanceof Map) {
            Map dataMap = (Map) data;
            Object payParams = dataMap.get("payParams");
            if (payParams instanceof Map) {
                return new HashMap<>((Map<String, Object>) payParams);
            }
            return new HashMap<>((Map<String, Object>) dataMap);
        }
        Object payParams = response.get("payParams");
        if (payParams instanceof Map) {
            return new HashMap<>((Map<String, Object>) payParams);
        }
        return new HashMap<>();
    }

    private String firstHeader(Map<String, String> headers, String... names) {
        for (String name : names) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(name)) {
                    return entry.getValue();
                }
            }
        }
        return "";
    }

    private String hmacSha256(String payload, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Hex.encodeHexString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return "";
        }
    }

    private String text(Map data, String... names) {
        for (String name : names) {
            Object value = data.get(name);
            if (value != null) {
                return value.toString();
            }
        }
        return "";
    }

    private BigDecimal decimal(Map data, String... names) {
        String value = text(data, names);
        return StringUtils.isBlank(value) ? BigDecimal.ZERO : new BigDecimal(value);
    }
}
