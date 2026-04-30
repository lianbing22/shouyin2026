# 餐饮扫码点单系统

本工作区基于 `fuintCatering` 二开餐饮扫码点单业务，并将 `DaxPay` 作为独立支付网关接入。第一版固定为微信内 H5 桌牌扫码点单、微信 JSAPI 支付、DaxPay 回调、支付后云打印。

## 固定源码版本

- fuintCatering: `fb21cdb31bc8f9d983f0ccdba8876891dea911d2`
- DaxPay: `226fdcac2be551349034426c87a2290985155f03`

## 本地服务

复制 `.env.example` 为 `.env` 后补齐真实微信、DaxPay、云打印配置。

```bash
./scripts/start.sh
```

前端入口默认端口 `3000`，fuint 后端默认端口 `8080`，DaxPay 默认端口 `9000`。真实微信支付联调需要 HTTPS 公网回调地址。

## 首版接口

- `GET /api/table/resolve?qrToken=xxx`
- `POST /api/order/create`
- `POST /api/pay/create`
- `POST /api/pay/notify/daxpay`
- `GET /api/order/pay-status?orderId=xxx`

## 注意

上线前必须确认 fuintCatering 商用授权；DaxPay 按 Apache-2.0 与项目用户协议使用。
