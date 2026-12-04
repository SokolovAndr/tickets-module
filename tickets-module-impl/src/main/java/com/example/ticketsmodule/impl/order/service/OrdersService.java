package com.example.ticketsmodule.impl.order.service;

import com.example.ticketsmodule.api.model.CreateOrderRequest;
import com.example.ticketsmodule.api.model.CreateOrderResponse;
import com.example.ticketsmodule.api.model.OrdersSearchRequest;
import com.example.ticketsmodule.domain.common.PageRequest;
import com.example.ticketsmodule.domain.common.PageResult;
import com.example.ticketsmodule.domain.order.exception.OrderAccessDeniedException;
import com.example.ticketsmodule.domain.order.exception.OrderExpiredException;
import com.example.ticketsmodule.domain.order.exception.OrderInvalidStatusException;
import com.example.ticketsmodule.domain.order.exception.OrderNotFoundException;
import com.example.ticketsmodule.domain.order.exception.TicketNotAvailableException;
import com.example.ticketsmodule.domain.order.model.Order;
import com.example.ticketsmodule.domain.order.model.OrderStatusEnum;
import com.example.ticketsmodule.domain.order.model.OrdersFilter;
import com.example.ticketsmodule.domain.order.repository.OrdersRepositoryPort;
import com.example.ticketsmodule.domain.ticket.exception.TicketNotFoundException;
import com.example.ticketsmodule.domain.ticket.model.Ticket;
import com.example.ticketsmodule.domain.ticket.model.TicketStatusEnum;
import com.example.ticketsmodule.domain.ticket.repository.TicketsRepositoryPort;
import com.example.ticketsmodule.domain.user.model.User;
import com.example.ticketsmodule.impl.event.OrderEvent;
import com.example.ticketsmodule.impl.order.conversion.OrderMapper;
import com.example.ticketsmodule.impl.users.service.UsersService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static com.example.ticketsmodule.domain.ticket.model.TicketStatusEnum.AVAILABLE;

/**
 * Сервис для работы с заказами
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdersService {

    private final OrdersRepositoryPort ordersRepositoryPort;
    private final TicketsRepositoryPort ticketsRepositoryPort;
    private final UsersService usersService;
    private final OrderMapper orderMapper;

    private final KafkaTemplate<String, OrderEvent> orderKafkaTemplate;
    private static final String ORDER_TOPIC = "order-events-topic";

    private static final String USER_TICKETS_CACHE = "userTickets";

    @Transactional
    public CreateOrderResponse create(CreateOrderRequest req, @NotNull UUID userId) {

        final User user = usersService.findOneById(userId);

        final Ticket ticket = ticketsRepositoryPort.findById(req.getTicketId())
                .orElseThrow(() -> new TicketNotFoundException(req.getTicketId()));

        if (ticket.getTicketStatus() != AVAILABLE) {
            throw new TicketNotAvailableException(ticket.getId(), ticket.getTicketStatus());
        }

        final OffsetDateTime now = OffsetDateTime.now();

        ticket.setTicketStatus(TicketStatusEnum.RESERVED);
        ticket.setUpdatedAt(now);
        ticketsRepositoryPort.save(ticket);

        final Order order = new Order();

        order.setUser(user);
        order.setTicket(ticket);
        order.setPrice(ticket.getPrice());
        order.setStatus(OrderStatusEnum.WAITING);
        order.setCreatedAt(now);
        order.setReservedUntil(now.plusMinutes(1));
        order.setUpdatedAt(now);

        final Order savedOrder = ordersRepositoryPort.save(order);
        sendOrderEvent(savedOrder);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional
    @CacheEvict(value = USER_TICKETS_CACHE, key = "#userId")
    public CreateOrderResponse payOrder(@NotNull UUID id,  @NotNull UUID userId) {

        final Order order = loadAndCheckOwner(id, userId);

        if (order.getStatus() != OrderStatusEnum.WAITING) {
            throw new OrderInvalidStatusException(id, order.getStatus(), "PAID");
        }

        final OffsetDateTime now = OffsetDateTime.now();
        if (!now.isBefore(order.getReservedUntil())) {
            throw new OrderExpiredException(id);
        }

        final Ticket ticket = order.getTicket();
        ticket.setTicketStatus(TicketStatusEnum.PURCHASED);
        ticket.setUser(order.getUser());
        ticket.setPurchasedAt(now);
        ticket.setUpdatedAt(now);
        ticketsRepositoryPort.save(ticket);

        order.setTicket(ticket);
        order.setStatus(OrderStatusEnum.PAID);
        order.setUpdatedAt(now);
        order.setPaidAt(now);

        final Order savedOrder = ordersRepositoryPort.save(order);
        sendOrderEvent(savedOrder);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional
    public CreateOrderResponse cancelOrder(@NotNull UUID id, @NotNull UUID userId) {

        final Order order = loadAndCheckOwner(id, userId);

        if (order.getStatus() != OrderStatusEnum.WAITING) {
            throw new OrderInvalidStatusException(id, order.getStatus(), OrderStatusEnum.CANCELED.getDescription());
        }
        final OffsetDateTime now = OffsetDateTime.now();

        final Ticket ticket = order.getTicket();
        ticket.setTicketStatus(AVAILABLE);
        ticket.setUser(null);
        ticket.setPurchasedAt(null);
        ticket.setUpdatedAt(now);
        ticketsRepositoryPort.save(ticket);

        order.setTicket(ticket);
        order.setStatus(OrderStatusEnum.CANCELED);
        order.setUpdatedAt(now);
        order.setCanceledAt(now);

        final Order savedOrder = ordersRepositoryPort.save(order);
        sendOrderEvent(savedOrder);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional
    @CacheEvict(value = USER_TICKETS_CACHE, key = "#userId")
    public CreateOrderResponse refundOrder(@NotNull UUID id, @NotNull UUID userId) {

        final Order order = loadAndCheckOwner(id, userId);

        if (order.getStatus() != OrderStatusEnum.PAID) {
            throw new OrderInvalidStatusException(id, order.getStatus(), OrderStatusEnum.REFUNDED.getDescription());
        }

        if (order.getTicket().getRoute().getDepartureAt().isBefore(OffsetDateTime.now())) {
            throw new OrderInvalidStatusException(id, order.getStatus(), "REFUNDED_AFTER_DEPARTURE");
        }

        final Ticket ticket = order.getTicket();
        ticket.setTicketStatus(AVAILABLE);
        ticket.setUser(null);
        ticket.setPurchasedAt(null);
        ticket.setUpdatedAt(OffsetDateTime.now());
        ticketsRepositoryPort.save(ticket);

        final OffsetDateTime now = OffsetDateTime.now();

        order.setTicket(ticket);
        order.setStatus(OrderStatusEnum.REFUNDED);
        order.setUpdatedAt(now);
        order.setRefundedAt(now);

        final Order savedOrder = ordersRepositoryPort.save(order);
        sendOrderEvent(savedOrder);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public Order findById(UUID id) {
       return ordersRepositoryPort.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<CreateOrderResponse> findAllMyOrders(UUID userId) {
        return ordersRepositoryPort.findByUserId(userId).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CreateOrderResponse findResponseById(UUID id, UUID userId) {
        return orderMapper.toResponse(loadAndCheckOwner(id, userId));
    }

    @Transactional(readOnly = true)
    public PageResult<CreateOrderResponse> findAll(OrdersSearchRequest req, PageRequest page) {
        OrdersFilter filter = toFilter(req);
        PageResult<Order> result = ordersRepositoryPort.findAll(filter, page);
        return PageResult.<CreateOrderResponse>builder()
                .content(result.getContent().stream().map(orderMapper::toResponse).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .pageNumber(result.getPageNumber())
                .pageSize(result.getPageSize())
                .build();
    }

    @Transactional
    public void timeOutExpired() {
        final OffsetDateTime now = OffsetDateTime.now();
        final List<Order> expired = ordersRepositoryPort.findExpiredWaiting(now);
        for (Order order : expired) {
            order.setStatus(OrderStatusEnum.TIME_OUT);
            order.setUpdatedAt(now);
            final Ticket ticket = order.getTicket();
            ticket.setTicketStatus(AVAILABLE);
            ticket.setUser(null);
            ticket.setPurchasedAt(null);
            ticket.setUpdatedAt(OffsetDateTime.now());
            ticketsRepositoryPort.save(ticket);
            final Order savedOrder = ordersRepositoryPort.save(order);
            sendOrderEvent(savedOrder);
        }
        if (!expired.isEmpty()) {
            log.info("Timed out {} expired orders", expired.size());
        }
    }

    private Order loadAndCheckOwner(UUID id, UUID userId) {
        final Order order = findById(id);
        if (!userId.equals(order.getUser().getId())) {
            throw new OrderAccessDeniedException(id, userId);
        }
        return order;
    }

    private OrdersFilter toFilter(OrdersSearchRequest req) {
        if (req == null) return OrdersFilter.builder().build();
        return OrdersFilter.builder()
                .ticketId(req.getTicketId())
                .userId(req.getUserId())
                .status(req.getStatus() == null ? null : OrderStatusEnum.valueOf(req.getStatus().getValue()))
                .createdDateFrom(req.getCreatedDateFrom() != null ? req.getCreatedDateFrom().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)
                .createdDateTo(req.getCreatedDateTo() != null ? req.getCreatedDateTo().atTime(java.time.LocalTime.MAX).atOffset(java.time.ZoneOffset.UTC) : null)
                .reservedUntilFrom(req.getReservedUntilFrom() != null ? req.getReservedUntilFrom().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)
                .reservedUntilTo(req.getReservedUntilTo() != null ? req.getReservedUntilTo().atTime(java.time.LocalTime.MAX).atOffset(java.time.ZoneOffset.UTC) : null)
                .paidDateFrom(req.getPaidDateFrom() != null ? req.getPaidDateFrom().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)
                .paidDateTo(req.getPaidDateTo() != null ? req.getPaidDateTo().atTime(java.time.LocalTime.MAX).atOffset(java.time.ZoneOffset.UTC) : null)
                .canceledDateFrom(req.getCanceledDateFrom() != null ? req.getCanceledDateFrom().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)
                .canceledDateTo(req.getCanceledDateTo() != null ? req.getCanceledDateTo().atTime(java.time.LocalTime.MAX).atOffset(java.time.ZoneOffset.UTC) : null)
                .refundedDateFrom(req.getRefundedDateFrom() != null ? req.getRefundedDateFrom().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)
                .refundedDateTo(req.getRefundedDateTo() != null ? req.getRefundedDateTo().atTime(java.time.LocalTime.MAX).atOffset(java.time.ZoneOffset.UTC) : null)
                .build();
    }

    private void sendOrderEvent(Order order) {
        OrderEvent event = new OrderEvent();
        event.setId(order.getId());
        event.setCreatedAt(order.getCreatedAt());
        event.setUpdatedAt(order.getUpdatedAt());
        event.setTicketId(order.getTicket().getId());
        event.setUserId(order.getUser().getId());
        event.setStatus(order.getStatus().name());
        event.setPrice(order.getPrice());
        event.setReservedUntil(order.getReservedUntil());
        event.setPaidAt(order.getPaidAt());
        event.setCanceledAt(order.getCanceledAt());
        event.setRefundedAt(order.getRefundedAt());

        orderKafkaTemplate.send(ORDER_TOPIC, order.getId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Событие заказа {} (статус: {}) отправлено в Kafka", order.getId(), order.getStatus());
                    } else {
                        log.error("Ошибка отправки события заказа {}", order.getId(), ex);
                    }
                });
    }
}
