package com.example.ticketsmodule.impl.event.order.conversion;

import com.example.ticketsmodule.domain.order.model.Order;
import com.example.ticketsmodule.impl.event.order.OrderEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderEventMapper {

    @Mapping(target = "ticketId", source = "ticket.id")
    @Mapping(target = "userId", source = "user.id")
    OrderEvent toEvent (Order order);
}
