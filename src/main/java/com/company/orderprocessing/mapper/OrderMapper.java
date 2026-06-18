package com.company.orderprocessing.mapper;

import com.company.orderprocessing.openapi.model.OrderRequest;
import com.company.orderprocessing.openapi.model.OrderResponse;
import com.company.orderprocessing.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Order toEntity(OrderRequest request);

    OrderResponse toResponse(Order order);
}
