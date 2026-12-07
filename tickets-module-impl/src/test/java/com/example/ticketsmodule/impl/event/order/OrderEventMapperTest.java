package com.example.ticketsmodule.impl.event.order;

import com.example.ticketsmodule.domain.order.model.Order;
import com.example.ticketsmodule.domain.order.model.OrderStatusEnum;
import com.example.ticketsmodule.domain.ticket.model.Ticket;
import com.example.ticketsmodule.domain.user.model.User;
import com.example.ticketsmodule.impl.event.order.conversion.OrderEventMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderEventMapperTest {

    private final OrderEventMapper mapper = Mappers.getMapper(OrderEventMapper.class);

    private Order order;
    private UUID orderId;
    private UUID ticketId;
    private UUID userId;
    private OffsetDateTime now;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        ticketId = UUID.randomUUID();
        userId = UUID.randomUUID();
        now = OffsetDateTime.now();

        User user = new User();
        user.setId(userId);

        Ticket ticket = new Ticket();
        ticket.setId(ticketId);

        order = new Order();
        order.setId(orderId);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        order.setTicket(ticket);
        order.setUser(user);
        order.setStatus(OrderStatusEnum.PAID);
        order.setPrice(new BigDecimal("1250.50"));
        order.setReservedUntil(now.plusMinutes(5));
        order.setPaidAt(now);
        order.setCanceledAt(null);
        order.setRefundedAt(null);
    }

    @Test
    void shouldMapOrderToOrderEvent() {
        OrderEvent event = mapper.toEvent(order);

        assertNotNull(event, "Событие не должно быть null");

        assertEquals(orderId, event.getId(), "ID заказа должен совпадать");
        assertEquals(ticketId, event.getTicketId(), "ID билета должен совпадать");
        assertEquals(userId, event.getUserId(), "ID пользователя должен совпадать");

        assertEquals(now, event.getCreatedAt(), "Дата создания должна совпадать");
        assertEquals(now, event.getUpdatedAt(), "Дата обновления должна совпадать");
        assertEquals(now.plusMinutes(5), event.getReservedUntil(), "Дата резервации должна совпадать");
        assertEquals(now, event.getPaidAt(), "Дата оплаты должна совпадать");
        assertNull(event.getCanceledAt(), "Дата отмены должна быть null");
        assertNull(event.getRefundedAt(), "Дата возврата должна быть null");

        assertEquals(new BigDecimal("1250.50"), event.getPrice(), "Цена должна совпадать");

        assertEquals("PAID", event.getStatus(), "Статус должен быть строкой 'PAID'");
    }

    @Test
    void shouldHandleNullFieldsGracefully() {
        order.setTicket(null);
        order.setUser(null);

        OrderEvent event = mapper.toEvent(order);

        assertNotNull(event);
        assertNull(event.getTicketId());
        assertNull(event.getUserId());
    }
}