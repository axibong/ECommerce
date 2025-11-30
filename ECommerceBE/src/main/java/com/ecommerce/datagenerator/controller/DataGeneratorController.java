package com.ecommerce.datagenerator.controller;

import com.ecommerce.datagenerator.dto.ApiResponse;
import com.ecommerce.datagenerator.dto.BatchGenerateRequest;
import com.ecommerce.datagenerator.dto.GenerateRequest;
import com.ecommerce.datagenerator.service.DataGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 数据生成控制器
 */
@RestController
@RequestMapping("/api/generator")
@RequiredArgsConstructor
public class DataGeneratorController {
    
    private final DataGeneratorService dataGeneratorService;
    
    /**
     * 获取支持的表列表
     */
    @GetMapping("/tables")
    public ApiResponse<List<String>> getTables() {
        List<String> tables = Arrays.asList(
            "users", "categories", "products", "addresses", 
            "cart", "orders", "order_items", "payments"
        );
        return ApiResponse.success(tables);
    }
    
    /**
     * 生成数据
     */
    @PostMapping("/generate")
    public ApiResponse<Integer> generate(@RequestBody GenerateRequest request) {
        try {
            if (request.getTableName() == null || request.getTableName().isEmpty()) {
                return ApiResponse.error("表名不能为空");
            }
            if (request.getCount() == null || request.getCount() <= 0) {
                return ApiResponse.error("生成数量必须大于0");
            }
            
            int count = dataGeneratorService.generateData(request);
            return ApiResponse.success("成功生成 " + count + " 条数据", count);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成数据（依赖关系）
     */
    @PostMapping("/batchGenerateData")
    public ApiResponse<String> batchGenerateData(@RequestBody BatchGenerateRequest batchRequest) {
        try {
            StringBuilder stringBuilder = new StringBuilder();
            Map<String, Integer> stringIntegerMap = dataGeneratorService.batchGenerateData(batchRequest);
            for (Map.Entry<String, Integer> entry : stringIntegerMap.entrySet()) {
                stringBuilder.append(entry.getKey()).append(":").append(entry.getValue()).append("条 \n");
            }
            return ApiResponse.success(stringBuilder.toString());
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }


    /**
     * 批量生成数据（快速生成测试数据）
     */
    @PostMapping("/batch-generate")
    public ApiResponse<String> batchGenerate(@RequestParam(defaultValue = "10") Integer userCount,
                                            @RequestParam(defaultValue = "5") Integer categoryCount,
                                            @RequestParam(defaultValue = "50") Integer productCount,
                                            @RequestParam(defaultValue = "20") Integer addressCount,
                                            @RequestParam(defaultValue = "30") Integer cartCount,
                                            @RequestParam(defaultValue = "20") Integer orderCount,
                                            @RequestParam(defaultValue = "50") Integer orderItemCount,
                                            @RequestParam(defaultValue = "20") Integer paymentCount) {
        try {
            StringBuilder result = new StringBuilder();
            
            // 生成用户
            GenerateRequest userRequest = new GenerateRequest();
            userRequest.setTableName("users");
            userRequest.setCount(userCount);
            int userGenerated = dataGeneratorService.generateData(userRequest);
            result.append("用户: ").append(userGenerated).append(" 条; ");
            
            // 生成分类
            GenerateRequest categoryRequest = new GenerateRequest();
            categoryRequest.setTableName("categories");
            categoryRequest.setCount(categoryCount);
            int categoryGenerated = dataGeneratorService.generateData(categoryRequest);
            result.append("分类: ").append(categoryGenerated).append(" 条; ");
            
            // 生成商品
            GenerateRequest productRequest = new GenerateRequest();
            productRequest.setTableName("products");
            productRequest.setCount(productCount);
            int productGenerated = dataGeneratorService.generateData(productRequest);
            result.append("商品: ").append(productGenerated).append(" 条; ");
            
            // 生成地址
            GenerateRequest addressRequest = new GenerateRequest();
            addressRequest.setTableName("addresses");
            addressRequest.setCount(addressCount);
            int addressGenerated = dataGeneratorService.generateData(addressRequest);
            result.append("地址: ").append(addressGenerated).append(" 条; ");
            
            // 生成购物车
            GenerateRequest cartRequest = new GenerateRequest();
            cartRequest.setTableName("cart");
            cartRequest.setCount(cartCount);
            int cartGenerated = dataGeneratorService.generateData(cartRequest);
            result.append("购物车: ").append(cartGenerated).append(" 条; ");
            
            // 生成订单
            GenerateRequest orderRequest = new GenerateRequest();
            orderRequest.setTableName("orders");
            orderRequest.setCount(orderCount);
            int orderGenerated = dataGeneratorService.generateData(orderRequest);
            result.append("订单: ").append(orderGenerated).append(" 条; ");
            
            // 生成订单详情
            GenerateRequest orderItemRequest = new GenerateRequest();
            orderItemRequest.setTableName("order_items");
            orderItemRequest.setCount(orderItemCount);
            int orderItemGenerated = dataGeneratorService.generateData(orderItemRequest);
            result.append("订单详情: ").append(orderItemGenerated).append(" 条; ");
            
            // 生成支付记录
            GenerateRequest paymentRequest = new GenerateRequest();
            paymentRequest.setTableName("payments");
            paymentRequest.setCount(paymentCount);
            int paymentGenerated = dataGeneratorService.generateData(paymentRequest);
            result.append("支付记录: ").append(paymentGenerated).append(" 条; ");
            
            return ApiResponse.success(result.toString());
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}

