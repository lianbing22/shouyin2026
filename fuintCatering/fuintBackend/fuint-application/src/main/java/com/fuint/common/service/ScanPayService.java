package com.fuint.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fuint.common.dto.order.UserOrderDto;
import com.fuint.common.dto.pay.DaxPayNotifyPayload;
import com.fuint.common.dto.pay.PayCreateRequest;
import com.fuint.common.dto.pay.PayCreateResult;
import com.fuint.common.enums.*;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.repository.mapper.PayOrderMapper;
import com.fuint.repository.mapper.PrintTaskMapper;
import com.fuint.repository.model.MtOrder;
import com.fuint.repository.model.PayOrder;
import com.fuint.repository.model.PrintTask;
import com.fuint.utils.StringUtil;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@AllArgsConstructor(onConstructor_ = {@Lazy})
public class ScanPayService {

    private PayOrderMapper payOrderMapper;

    private PrintTaskMapper printTaskMapper;

    private OrderService orderService;

    private PaymentService paymentService;

    private DaxPayGateway daxPayGateway;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional(rollbackFor = Exception.class)
    public PayCreateResult createWechatPay(PayCreateRequest request) throws BusinessCheckException {
        if (request == null || request.getOrderId() == null) {
            throw new BusinessCheckException("订单不能为空");
        }
        MtOrder order = orderService.getOrderInfo(request.getOrderId());
        if (order == null) {
            throw new BusinessCheckException("订单不存在");
        }
        if (PayStatusEnum.SUCCESS.getKey().equals(order.getPayStatus())) {
            throw new BusinessCheckException("订单已支付");
        }

        PayOrder payOrder = findActivePayOrder(order.getId());
        if (payOrder == null) {
            payOrder = buildPayOrder(order, request);
            payOrderMapper.insert(payOrder);
        }
        PayCreateResult result = daxPayGateway.createPayOrder(order, payOrder, request.getOpenId());
        payOrder.setStatus(DaxPayOrderStatusEnum.PAYING.getKey());
        payOrder.setUpdateTime(new Date());
        payOrderMapper.updateById(payOrder);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public String handleDaxPayNotify(String body, Map<String, String> headers) throws Exception {
        if (!daxPayGateway.verifyNotify(body, headers)) {
            return "fail";
        }
        DaxPayNotifyPayload payload = daxPayGateway.parseNotify(body);
        if (StringUtil.isEmpty(payload.getPaySn())) {
            return "fail";
        }
        PayOrder payOrder = findByPaySn(payload.getPaySn());
        if (payOrder == null) {
            return "fail";
        }
        if (DaxPayOrderStatusEnum.SUCCESS.getKey().equals(payOrder.getStatus())) {
            return "success";
        }

        MtOrder order = orderService.getOrderInfo(payOrder.getOrderId());
        if (order == null || payOrder.getAmount().compareTo(getOrderPayAmount(order)) != 0) {
            return "fail";
        }
        if (payload.getAmount() != null && payload.getAmount().compareTo(BigDecimal.ZERO) > 0 && payload.getAmount().compareTo(payOrder.getAmount()) != 0) {
            return "fail";
        }

        payOrder.setStatus(DaxPayOrderStatusEnum.SUCCESS.getKey());
        payOrder.setDaxTradeNo(payload.getDaxTradeNo());
        payOrder.setChannelTradeNo(payload.getChannelTradeNo());
        payOrder.setNotifyStatus(1);
        payOrder.setRawNotify(body);
        payOrder.setPaidTime(payload.getPaidTime() == null ? new Date() : payload.getPaidTime());
        payOrder.setUpdateTime(new Date());
        payOrderMapper.updateById(payOrder);

        createPrintTaskIfAbsent(order.getId(), PrintTaskTypeEnum.KITCHEN_TICKET.getKey());
        createPrintTaskIfAbsent(order.getId(), PrintTaskTypeEnum.CUSTOMER_RECEIPT.getKey());

        UserOrderDto userOrderDto = orderService.getOrderByOrderSn(order.getOrderSn());
        Boolean paid = paymentService.paymentCallback(userOrderDto);
        updatePrintTasks(order.getId(), paid ? PrintTaskStatusEnum.SUCCESS.getKey() : PrintTaskStatusEnum.FAILED.getKey(), paid ? "" : "支付回调处理失败");
        return paid ? "success" : "fail";
    }

    public Map<String, Object> getPayStatus(Integer orderId) {
        MtOrder order = orderService.getOrderInfo(orderId);
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        if (order == null) {
            result.put("payStatus", "NOT_FOUND");
            result.put("orderStatus", "NOT_FOUND");
            return result;
        }
        result.put("payStatus", order.getPayStatus());
        result.put("orderStatus", order.getStatus());
        result.put("paidTime", order.getPayTime());
        return result;
    }

    private PayOrder findActivePayOrder(Integer orderId) {
        LambdaQueryWrapper<PayOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PayOrder::getOrderId, orderId)
                .in(PayOrder::getStatus, DaxPayOrderStatusEnum.CREATED.getKey(), DaxPayOrderStatusEnum.PAYING.getKey())
                .orderByDesc(PayOrder::getId)
                .last("limit 1");
        return payOrderMapper.selectOne(wrapper);
    }

    private PayOrder findByPaySn(String paySn) {
        LambdaQueryWrapper<PayOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PayOrder::getPaySn, paySn).last("limit 1");
        return payOrderMapper.selectOne(wrapper);
    }

    private PayOrder buildPayOrder(MtOrder order, PayCreateRequest request) {
        Date now = new Date();
        PayOrder payOrder = new PayOrder();
        payOrder.setOrderId(order.getId());
        payOrder.setOrderSn(order.getOrderSn());
        payOrder.setPaySn("PAY" + now.getTime() + order.getId());
        payOrder.setPayChannel("WECHAT");
        payOrder.setPayScene(StringUtil.isEmpty(request.getPayScene()) ? "JSAPI" : request.getPayScene());
        payOrder.setAmount(getOrderPayAmount(order));
        payOrder.setStatus(DaxPayOrderStatusEnum.CREATED.getKey());
        payOrder.setNotifyStatus(0);
        payOrder.setCreateTime(now);
        payOrder.setUpdateTime(now);
        return payOrder;
    }

    private BigDecimal getOrderPayAmount(MtOrder order) {
        if (order.getPayAmount() != null && order.getPayAmount().compareTo(BigDecimal.ZERO) > 0) {
            return order.getPayAmount();
        }
        BigDecimal amount = order.getAmount() == null ? BigDecimal.ZERO : order.getAmount();
        BigDecimal discount = order.getDiscount() == null ? BigDecimal.ZERO : order.getDiscount();
        BigDecimal point = order.getPointAmount() == null ? BigDecimal.ZERO : order.getPointAmount();
        BigDecimal delivery = order.getDeliveryFee() == null ? BigDecimal.ZERO : order.getDeliveryFee();
        return amount.subtract(discount).subtract(point).add(delivery);
    }

    private void createPrintTaskIfAbsent(Integer orderId, String printType) {
        LambdaQueryWrapper<PrintTask> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PrintTask::getOrderId, orderId).eq(PrintTask::getPrintType, printType).last("limit 1");
        PrintTask existed = printTaskMapper.selectOne(wrapper);
        if (existed != null) {
            return;
        }
        Date now = new Date();
        PrintTask task = new PrintTask();
        task.setOrderId(orderId);
        task.setPrintType(printType);
        task.setStatus(PrintTaskStatusEnum.WAITING.getKey());
        task.setRetryCount(0);
        task.setCreateTime(now);
        task.setUpdateTime(now);
        printTaskMapper.insert(task);
    }

    private void updatePrintTasks(Integer orderId, String status, String error) {
        LambdaQueryWrapper<PrintTask> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PrintTask::getOrderId, orderId);
        for (PrintTask task : printTaskMapper.selectList(wrapper)) {
            task.setStatus(status);
            task.setLastError(error);
            task.setUpdateTime(new Date());
            printTaskMapper.updateById(task);
        }
    }
}
