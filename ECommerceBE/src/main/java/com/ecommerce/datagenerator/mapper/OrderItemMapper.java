package com.ecommerce.datagenerator.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.datagenerator.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}

