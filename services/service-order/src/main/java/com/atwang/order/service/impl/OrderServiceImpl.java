package com.atwang.order.service.impl;

import com.atwang.order.dto.CreateOrderDTO;
import com.atwang.order.dto.OrderItemVO;
import com.atwang.order.dto.OrderVO;
import com.atwang.order.dto.RefundDTO;
import com.atwang.order.dto.RefundVO;
import com.atwang.order.feign.CartFeignClient;
import com.atwang.order.feign.ProductFeignClient;
import com.atwang.order.feign.UserFeignClient;
import com.atwang.order.repository.OrderItemRepository;
import com.atwang.order.repository.OrderRepository;
import com.atwang.order.repository.RefundRepository;
import com.atwang.order.service.OrderService;
import com.atwang.order.bean.Order;
import com.atwang.order.bean.OrderItem;
import com.atwang.order.bean.Refund;
import com.atwang.product.bean.Address;
import com.atwang.product.bean.Product;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private ProductFeignClient productFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private CartFeignClient cartFeignClient;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public OrderVO createOrder(CreateOrderDTO dto) {
        Long userId = dto.getUserId();
        Long addressId = dto.getAddressId();

        Address address = null;
        if (addressId != null) {
            var addressResponse = userFeignClient.getAddressById(addressId, userId);
            if (addressResponse.getCode() == 200) {
                address = addressResponse.getData();
            }
        }

        List<Long> productIds = dto.getItems().stream()
                .map(CreateOrderDTO.OrderItemRequest::getProductId)
                .distinct()
                .collect(Collectors.toList());

        var productResponse = productFeignClient.getProductsByIds(productIds);
        Map<Long, Product> productMap = productResponse.getData().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (var itemRequest : dto.getItems()) {
            Product product = productMap.get(itemRequest.getProductId());
            if (product != null) {
                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);
            }
        }

        String orderNo = generateOrderNo();
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setStatus("pending_pay");
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPaymentAmount(totalAmount);
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setRemark(dto.getRemark());

        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getPhone());
            String fullAddress = address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail();
            order.setReceiverAddress(fullAddress);
        }

        Order savedOrder = orderRepository.save(order);

        for (var itemRequest : dto.getItems()) {
            Product product = productMap.get(itemRequest.getProductId());
            if (product != null) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(savedOrder.getId());
                orderItem.setProductId(product.getId());
                orderItem.setSkuId(itemRequest.getSkuId());
                orderItem.setProductName(product.getName());
                orderItem.setProductImage(product.getMainImage());
                orderItem.setPrice(product.getPrice());
                orderItem.setQuantity(itemRequest.getQuantity());
                orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
                orderItemRepository.save(orderItem);

                productFeignClient.updateStock(product.getId(), -itemRequest.getQuantity());
                productFeignClient.updateSalesCount(product.getId(), itemRequest.getQuantity());
            }
        }

        return buildOrderVO(savedOrder);
    }

    @Override
    public OrderVO getOrderById(Long orderId, Long userId) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问该订单");
        }
        return buildOrderVO(order);
    }

    @Override
    public Page<OrderVO> getUserOrders(Long userId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage;
        if (status != null && !status.isEmpty()) {
            orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        } else {
            orderPage = orderRepository.findByUserId(userId, pageable);
        }
        return orderPage.map(this::buildOrderVO);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending_pay".equals(order.getStatus()) && !"pending_deliver".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法取消订单");
        }
        order.setStatus("cancelled");
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void confirmOrder(Long orderId, Long userId) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending_receive".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法确认收货");
        }
        order.setStatus("completed");
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Long userId) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending_pay".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法支付");
        }
        order.setStatus("pending_deliver");
        order.setPaymentTime(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void applyRefund(Long orderId, Long userId, RefundDTO dto) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (!"pending_deliver".equals(order.getStatus()) && !"pending_receive".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法申请退款");
        }

        Optional<Refund> existingRefund = refundRepository.findByOrderId(orderId);
        if (existingRefund.isPresent()) {
            throw new RuntimeException("已存在退款申请");
        }

        Refund refund = new Refund();
        refund.setOrderId(orderId);
        refund.setUserId(userId);
        refund.setReason(dto.getReason());
        refund.setAmount(order.getPaymentAmount());
        refund.setStatus("pending");
        refundRepository.save(refund);

        order.setStatus("refunding");
        orderRepository.save(order);
    }

    @Override
    public RefundVO getRefundByOrderId(Long orderId) {
        Optional<Refund> optional = refundRepository.findByOrderId(orderId);
        return optional.map(RefundVO::fromRefund).orElse(null);
    }

    @Override
    @Transactional
    public void deliverOrder(Long orderId, String deliveryCompany, String deliveryNo) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        if (!"pending_deliver".equals(order.getStatus())) {
            throw new RuntimeException("当前状态无法发货");
        }
        order.setStatus("pending_receive");
        order.setDeliveryCompany(deliveryCompany);
        order.setDeliveryNo(deliveryNo);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void processRefund(Long refundId, boolean approve) {
        Optional<Refund> optional = refundRepository.findById(refundId);
        if (optional.isEmpty()) {
            throw new RuntimeException("退款记录不存在");
        }
        Refund refund = optional.get();
        if (!"pending".equals(refund.getStatus())) {
            throw new RuntimeException("退款申请已处理");
        }

        String status = approve ? "approved" : "rejected";
        refundRepository.updateStatus(refundId, status);

        Optional<Order> orderOptional = orderRepository.findById(refund.getOrderId());
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            if (approve) {
                order.setStatus("cancelled");
            } else {
                order.setStatus("pending_deliver");
            }
            orderRepository.save(order);
        }
    }

    @Override
    public Page<OrderVO> getAllOrders(String keyword, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage;

        if (keyword != null && !keyword.isEmpty()) {
            orderPage = orderRepository.searchByKeyword(keyword, pageable);
        } else if (status != null && !status.isEmpty()) {
            orderPage = orderRepository.findByStatus(status, pageable);
        } else {
            orderPage = orderRepository.findAll(pageable);
        }

        return orderPage.map(this::buildOrderVO);
    }

    @Override
    public OrderVO getOrderByIdForAdmin(Long orderId) {
        Optional<Order> optional = orderRepository.findById(orderId);
        return optional.map(this::buildOrderVO).orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Optional<Order> optional = orderRepository.findById(orderId);
        if (optional.isEmpty()) {
            throw new RuntimeException("订单不存在");
        }
        Order order = optional.get();
        order.setStatus(status);
        orderRepository.save(order);
    }

    @Override
    public byte[] exportOrders() {
        List<Order> orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("订单数据");

            Row headerRow = sheet.createRow(0);
            String[] headers = {"订单号", "用户ID", "状态", "总金额", "支付方式", "收货人", "收货电话", "收货地址", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowNum = 1;
            for (Order order : orders) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(order.getOrderNo());
                row.createCell(1).setCellValue(order.getUserId());
                row.createCell(2).setCellValue(getStatusText(order.getStatus()));
                row.createCell(3).setCellValue(order.getTotalAmount().doubleValue());
                row.createCell(4).setCellValue(getPaymentMethodText(order.getPaymentMethod()));
                row.createCell(5).setCellValue(order.getReceiverName() != null ? order.getReceiverName() : "");
                row.createCell(6).setCellValue(order.getReceiverPhone() != null ? order.getReceiverPhone() : "");
                row.createCell(7).setCellValue(order.getReceiverAddress() != null ? order.getReceiverAddress() : "");
                row.createCell(8).setCellValue(order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("导出订单失败", e);
        }
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "ORD" + timestamp + random;
    }

    private OrderVO buildOrderVO(Order order) {
        OrderVO vo = OrderVO.fromOrder(order);
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<OrderItemVO> itemVOs = items.stream()
                .map(OrderItemVO::fromOrderItem)
                .collect(Collectors.toList());
        vo.setItems(itemVOs);
        return vo;
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        return switch (status) {
            case "pending_pay" -> "待支付";
            case "pending_deliver" -> "待发货";
            case "pending_receive" -> "待收货";
            case "completed" -> "已完成";
            case "cancelled" -> "已取消";
            case "refunding" -> "退款中";
            default -> status;
        };
    }

    private String getPaymentMethodText(String method) {
        if (method == null) return "";
        return switch (method) {
            case "alipay" -> "支付宝";
            case "wechat" -> "微信支付";
            case "simulate" -> "模拟支付";
            default -> method;
        };
    }

    @Override
    public long countOrders() {
        return orderRepository.count();
    }

    @Override
    public double getTotalSales() {
        return orderRepository.findAll().stream()
                .filter(o -> o.getPaymentAmount() != null && !"cancelled".equals(o.getStatus()))
                .mapToDouble(o -> o.getPaymentAmount().doubleValue())
                .sum();
    }

    @Override
    public long getTodayOrderCount() {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        return orderRepository.countByCreatedAtAfter(todayStart);
    }

    @Override
    public double getTodaySales() {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        return orderRepository.findByCreatedAtAfter(todayStart).stream()
                .filter(o -> o.getPaymentAmount() != null && !"cancelled".equals(o.getStatus()))
                .mapToDouble(o -> o.getPaymentAmount().doubleValue())
                .sum();
    }

    @Override
    public long countByStatus(String status) {
        return orderRepository.countByStatus(status);
    }

    @Override
    public List<Map<String, Object>> getSalesTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7;
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime dayStart = now.minusDays(i).toLocalDate().atStartOfDay();
            LocalDateTime dayEnd = now.minusDays(i).toLocalDate().atTime(23, 59, 59);

            List<Order> dayOrders = orderRepository.findByCreatedAtBetween(dayStart, dayEnd);
            double daySales = dayOrders.stream()
                    .filter(o -> o.getPaymentAmount() != null && !"cancelled".equals(o.getStatus()))
                    .mapToDouble(o -> o.getPaymentAmount().doubleValue())
                    .sum();

            Map<String, Object> dayData = new java.util.HashMap<>();
            dayData.put("date", dayStart);
            dayData.put("sales", daySales);
            dayData.put("orderCount", dayOrders.size());
            result.add(dayData);
        }

        return result;
    }
}