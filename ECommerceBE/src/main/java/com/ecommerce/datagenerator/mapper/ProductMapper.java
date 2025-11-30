package com.ecommerce.datagenerator.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.datagenerator.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}

