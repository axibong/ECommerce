package com.ecommerce.datagenerator.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.datagenerator.config.TableDependencyConfig;
import com.ecommerce.datagenerator.dto.BatchGenerateRequest;
import com.ecommerce.datagenerator.dto.GenerateRequest;
import com.ecommerce.datagenerator.entity.*;
import com.ecommerce.datagenerator.enums.*;
import com.ecommerce.datagenerator.mapper.*;
import com.ecommerce.datagenerator.util.ChineseFakerUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据生成服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataGeneratorService {
    
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final CartMapper cartMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    
    /**
     * 生成数据
     */
    @Transactional(rollbackFor = Exception.class)
    public int generateData(GenerateRequest request) {
        String tableName = request.getTableName();
        int count = request.getCount();
        Map<String, GenerateRequest.FieldConfig> fields = request.getFields();
        
        int generatedCount = 0;
        
        switch (tableName.toLowerCase()) {
            case "users":
                generatedCount = generateUsers(count, fields);
                break;
            case "categories":
                generatedCount = generateCategories(count, fields);
                break;
            case "products":
                generatedCount = generateProducts(count, fields);
                break;
            case "addresses":
                generatedCount = generateAddresses(count, fields);
                break;
            case "cart":
                generatedCount = generateCart(count, fields);
                break;
            case "orders":
                generatedCount = generateOrders(count, fields);
                break;
            case "order_items":
                generatedCount = generateOrderItems(count, fields);
                break;
            case "payments":
                generatedCount = generatePayments(count, fields);
                break;
            default:
                throw new IllegalArgumentException("不支持的表名: " + tableName);
        }
        
        return generatedCount;
    }
    
    /**
     * 生成用户数据
     */
    private int generateUsers(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            User user = new User();
            
            // 根据字段配置生成数据
            user.setUsername(getFieldValue(fields, "username", ChineseFakerUtil::generateUsername));
            user.setPassword(getFieldValue(fields, "password", () -> "123456")); // 默认密码
            user.setNickname(getFieldValue(fields, "nickname", ChineseFakerUtil::generateNickname));
            user.setEmail(getFieldValue(fields, "email", ChineseFakerUtil::generateEmail));
            user.setPhone(getFieldValue(fields, "phone", ChineseFakerUtil::generatePhone));
            user.setAvatar(getFieldValue(fields, "avatar", () -> "https://example.com/avatar.jpg"));
            GenderEnum[] genders = GenderEnum.values();
            user.setGender(getFieldValue(fields, "gender", () -> RandomUtil.randomEle(genders)));
            user.setBirthday(getFieldValue(fields, "birthday", ChineseFakerUtil::generateDate));
            user.setStatus(getFieldValue(fields, "status", () -> StatusEnum.ENABLED));
            user.setRegisterTime(LocalDateTime.now());
            user.setLastLoginTime(getFieldValue(fields, "lastLoginTime", ChineseFakerUtil::generateDateTime));
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            
            users.add(user);
        }
        
        // 批量插入
        for (User user : users) {
            userMapper.insert(user);
        }
        
        return users.size();
    }
    
    /**
     * 生成分类数据
     */
    private int generateCategories(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<Category> categories = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Category category = new Category();
            
            String[] categoryNames = {"电子产品", "服装鞋帽", "家居用品", "食品饮料", "美妆护肤",
                                     "运动户外", "图书文娱", "汽车用品", "母婴用品", "宠物用品"};
            category.setName(getFieldValue(fields, "name", () -> RandomUtil.randomEle(categoryNames)));
            category.setParentId(getFieldValue(fields, "parentId", () -> 0L));
            category.setLevel(getFieldValue(fields, "level", () -> 1));
            category.setSortOrder(getFieldValue(fields, "sortOrder", () -> RandomUtil.randomInt(0, 100)));
            category.setIcon(getFieldValue(fields, "icon", () -> "https://example.com/icon.png"));
            category.setDescription(getFieldValue(fields, "description", () -> "分类描述"));
            category.setStatus(getFieldValue(fields, "status", () -> StatusEnum.ENABLED));
            category.setCreateTime(LocalDateTime.now());
            category.setUpdateTime(LocalDateTime.now());
            
            categories.add(category);
        }
        
        for (Category category : categories) {
            categoryMapper.insert(category);
        }
        
        return categories.size();
    }
    
    /**
     * 生成商品数据
     */
    private int generateProducts(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        // 先获取分类ID列表
        List<Category> categories = categoryMapper.selectList(null);
        if (categories.isEmpty()) {
            throw new RuntimeException("请先创建商品分类数据");
        }
        
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Product product = new Product();
            
            product.setName(getFieldValue(fields, "name", ChineseFakerUtil::generateProductName));
            product.setCategoryId(getFieldValue(fields, "categoryId", 
                () -> RandomUtil.randomEle(categories).getId()));
            product.setBrand(getFieldValue(fields, "brand", ChineseFakerUtil::generateBrand));
            
            double price = RandomUtil.randomDouble(10, 10000);
            product.setPrice(BigDecimal.valueOf(price));
            product.setOriginalPrice(getFieldValue(fields, "originalPrice", 
                () -> BigDecimal.valueOf(price * RandomUtil.randomDouble(1.1, 1.5))));
            product.setStock(getFieldValue(fields, "stock", () -> RandomUtil.randomInt(0, 1000)));
            product.setSales(getFieldValue(fields, "sales", () -> RandomUtil.randomInt(0, 10000)));
            product.setImage(getFieldValue(fields, "image", () -> "https://example.com/product.jpg"));
            product.setImages(getFieldValue(fields, "images", () -> "[]"));
            product.setDescription(getFieldValue(fields, "description", ChineseFakerUtil::generateDescription));
            product.setDetail(getFieldValue(fields, "detail", () -> "商品详情"));
            product.setStatus(getFieldValue(fields, "status", () -> ProductStatusEnum.ONLINE));
            product.setCreateTime(LocalDateTime.now());
            product.setUpdateTime(LocalDateTime.now());
            
            products.add(product);
        }
        
        for (Product product : products) {
            productMapper.insert(product);
        }
        
        return products.size();
    }
    
    /**
     * 生成地址数据
     */
    private int generateAddresses(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        // 先获取用户ID列表
        List<User> users = userMapper.selectList(null);
        if (users.isEmpty()) {
            throw new RuntimeException("请先创建用户数据");
        }
        
        List<Address> addresses = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Address address = new Address();
            
            address.setUserId(getFieldValue(fields, "userId", 
                () -> RandomUtil.randomEle(users).getId()));
            address.setReceiverName(getFieldValue(fields, "receiverName", ChineseFakerUtil::generateChineseName));
            address.setReceiverPhone(getFieldValue(fields, "receiverPhone", ChineseFakerUtil::generatePhone));
            address.setProvince(getFieldValue(fields, "province", ChineseFakerUtil::generateProvince));
            address.setCity(getFieldValue(fields, "city", ChineseFakerUtil::generateCity));
            address.setDistrict(getFieldValue(fields, "district", ChineseFakerUtil::generateDistrict));
            address.setDetailAddress(getFieldValue(fields, "detailAddress", ChineseFakerUtil::generateDetailAddress));
            address.setPostalCode(getFieldValue(fields, "postalCode", ChineseFakerUtil::generatePostalCode));
            BooleanEnum[] booleanEnums = BooleanEnum.values();
            address.setIsDefault(getFieldValue(fields, "isDefault", () -> RandomUtil.randomEle(booleanEnums)));
            address.setCreateTime(LocalDateTime.now());
            address.setUpdateTime(LocalDateTime.now());
            
            addresses.add(address);
        }
        
        for (Address address : addresses) {
            addressMapper.insert(address);
        }
        
        return addresses.size();
    }
    
    /**
     * 生成购物车数据
     */
    private int generateCart(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<User> users = userMapper.selectList(null);
        List<Product> products = productMapper.selectList(null);
        if (users.isEmpty() || products.isEmpty()) {
            throw new RuntimeException("请先创建用户和商品数据");
        }
        
        List<Cart> cartList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Cart cart = new Cart();
            
            cart.setUserId(getFieldValue(fields, "userId", () -> RandomUtil.randomEle(users).getId()));
            cart.setProductId(getFieldValue(fields, "productId", () -> RandomUtil.randomEle(products).getId()));
            cart.setQuantity(getFieldValue(fields, "quantity", () -> RandomUtil.randomInt(1, 10)));
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            
            cartList.add(cart);
        }
        
        for (Cart cart : cartList) {
            cartMapper.insert(cart);
        }
        
        return cartList.size();
    }
    
    /**
     * 生成订单数据
     */
    private int generateOrders(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<User> users = userMapper.selectList(null);
        List<Address> addresses = addressMapper.selectList(null);
        if (users.isEmpty() || addresses.isEmpty()) {
            throw new RuntimeException("请先创建用户和地址数据");
        }
        
        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Order order = new Order();
            
            order.setOrderNo(getFieldValue(fields, "orderNo", ChineseFakerUtil::generateOrderNo));
            order.setUserId(getFieldValue(fields, "userId", () -> RandomUtil.randomEle(users).getId()));
            order.setAddressId(getFieldValue(fields, "addressId", () -> RandomUtil.randomEle(addresses).getId()));
            
            double totalAmount = RandomUtil.randomDouble(100, 10000);
            double discountAmount = RandomUtil.randomDouble(0, totalAmount * 0.2);
            double payAmount = totalAmount - discountAmount;
            
            order.setTotalAmount(BigDecimal.valueOf(totalAmount));
            order.setDiscountAmount(BigDecimal.valueOf(discountAmount));
            order.setPayAmount(BigDecimal.valueOf(payAmount));
            
            PaymentMethodEnum[] paymentMethods = PaymentMethodEnum.values();
            order.setPaymentMethod(getFieldValue(fields, "paymentMethod", () -> RandomUtil.randomEle(paymentMethods)));
            PaymentStatusEnum[] paymentStatuses = PaymentStatusEnum.values();
            order.setPaymentStatus(getFieldValue(fields, "paymentStatus", () -> RandomUtil.randomEle(paymentStatuses)));
            OrderStatusEnum[] orderStatuses = OrderStatusEnum.values();
            order.setOrderStatus(getFieldValue(fields, "orderStatus", () -> RandomUtil.randomEle(orderStatuses)));
            order.setRemark(getFieldValue(fields, "remark", () -> "订单备注"));
            order.setCreateTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            
            orders.add(order);
        }
        
        for (Order order : orders) {
            orderMapper.insert(order);
        }
        
        return orders.size();
    }
    
    /**
     * 生成订单详情数据
     */
    private int generateOrderItems(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<Order> orders = orderMapper.selectList(null);
        List<Product> products = productMapper.selectList(null);
        if (orders.isEmpty() || products.isEmpty()) {
            throw new RuntimeException("请先创建订单和商品数据");
        }
        
        List<OrderItem> orderItems = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            OrderItem item = new OrderItem();
            
            Order order = RandomUtil.randomEle(orders);
            Product product = RandomUtil.randomEle(products);
            
            item.setOrderId(getFieldValue(fields, "orderId", () -> order.getId()));
            item.setProductId(getFieldValue(fields, "productId", () -> product.getId()));
            item.setProductName(getFieldValue(fields, "productName", () -> product.getName()));
            item.setProductImage(getFieldValue(fields, "productImage", () -> product.getImage()));
            
            BigDecimal price = product.getPrice();
            int quantity = RandomUtil.randomInt(1, 5);
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));
            
            item.setPrice(getFieldValue(fields, "price", () -> price));
            item.setQuantity(getFieldValue(fields, "quantity", () -> quantity));
            item.setSubtotal(getFieldValue(fields, "subtotal", () -> subtotal));
            item.setCreateTime(LocalDateTime.now());
            
            orderItems.add(item);
        }
        
        for (OrderItem item : orderItems) {
            orderItemMapper.insert(item);
        }
        
        return orderItems.size();
    }
    
    /**
     * 生成支付记录数据
     */
    private int generatePayments(int count, Map<String, GenerateRequest.FieldConfig> fields) {
        List<Order> orders = orderMapper.selectList(null);
        if (orders.isEmpty()) {
            throw new RuntimeException("请先创建订单数据");
        }
        
        List<Payment> payments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Payment payment = new Payment();
            
            Order order = RandomUtil.randomEle(orders);
            
            payment.setOrderId(getFieldValue(fields, "orderId", () -> order.getId()));
            payment.setPaymentNo(getFieldValue(fields, "paymentNo", ChineseFakerUtil::generatePaymentNo));
            
            PaymentMethodEnum[] paymentMethods = PaymentMethodEnum.values();
            payment.setPaymentMethod(getFieldValue(fields, "paymentMethod", () -> RandomUtil.randomEle(paymentMethods)));
            payment.setAmount(getFieldValue(fields, "amount", () -> order.getPayAmount()));
            PaymentStatusEnum[] paymentStatuses = PaymentStatusEnum.values();
            payment.setStatus(getFieldValue(fields, "status", () -> RandomUtil.randomEle(paymentStatuses)));
            payment.setPayTime(getFieldValue(fields, "payTime", ChineseFakerUtil::generateDateTime));
            payment.setCreateTime(LocalDateTime.now());
            payment.setUpdateTime(LocalDateTime.now());
            
            payments.add(payment);
        }
        
        for (Payment payment : payments) {
            paymentMapper.insert(payment);
        }
        
        return payments.size();
    }
    
    /**
     * 根据字段配置获取值
     */
    @SuppressWarnings("unchecked")
    private <T> T getFieldValue(Map<String, GenerateRequest.FieldConfig> fields, 
                               String fieldName, 
                               java.util.function.Supplier<T> defaultSupplier) {
        if (fields == null || !fields.containsKey(fieldName)) {
            return defaultSupplier.get();
        }
        
        GenerateRequest.FieldConfig config = fields.get(fieldName);
        if (config == null || config.getType() == null) {
            return defaultSupplier.get();
        }
        
        GenerationType type = config.getType();
        String value = config.getValue();
        
        if (GenerationType.FIXED.equals(type) && StrUtil.isNotBlank(value)) {
            // 固定值，需要根据字段类型转换
            T defaultValue = defaultSupplier.get();
            if (defaultValue != null) {
                return convertValue(value, (Class<T>) defaultValue.getClass());
            }
        } else if (GenerationType.RANDOM.equals(type)) {
            // 随机生成
            return generateRandomValue(fieldName, value, defaultSupplier);
        }
        
        return defaultSupplier.get();
    }
    
    /**
     * 转换值类型
     */
    @SuppressWarnings("unchecked")
    private <T> T convertValue(String value, Class<T> targetType) {
        try {
            if (targetType == String.class) {
                return (T) value;
            } else if (targetType == Integer.class || targetType == int.class) {
                return (T) Integer.valueOf(value);
            } else if (targetType == Long.class || targetType == long.class) {
                return (T) Long.valueOf(value);
            } else if (targetType == Double.class || targetType == double.class) {
                return (T) Double.valueOf(value);
            } else if (targetType == BigDecimal.class) {
                return (T) new BigDecimal(value);
            } else if (targetType == LocalDate.class) {
                return (T) LocalDate.parse(value);
            } else if (targetType == LocalDateTime.class) {
                return (T) LocalDateTime.parse(value);
            } else if (Enum.class.isAssignableFrom(targetType)) {
                // 处理枚举类型
                Class<? extends Enum> enumClass = (Class<? extends Enum>) targetType;
                // 先尝试按名称匹配
                try {
                    return (T) Enum.valueOf(enumClass, value.toUpperCase());
                } catch (IllegalArgumentException e) {
                    // 如果按名称匹配失败，尝试按code匹配
                    Enum[] enumConstants = enumClass.getEnumConstants();
                    for (Enum enumConstant : enumConstants) {
                        try {
                            // 尝试调用fromCode方法
                            java.lang.reflect.Method fromCodeMethod = enumClass.getMethod("fromCode", Object.class);
                            Object result = fromCodeMethod.invoke(null, value);
                            if (result != null) {
                                return (T) result;
                            }
                        } catch (Exception ex) {
                            // 忽略
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("类型转换失败: {} -> {}, 使用默认值", value, targetType.getName());
        }
        return (T) value;
    }
    
    /**
     * 生成随机值
     */
    @SuppressWarnings("unchecked")
    private <T> T generateRandomValue(String fieldName, String randomType, 
                                      java.util.function.Supplier<T> defaultSupplier) {
        if (StrUtil.isBlank(randomType)) {
            return defaultSupplier.get();
        }
        
        switch (randomType.toLowerCase()) {
            case "chinese_name":
                return (T) ChineseFakerUtil.generateChineseName();
            case "phone":
                return (T) ChineseFakerUtil.generatePhone();
            case "email":
                return (T) ChineseFakerUtil.generateEmail();
            case "address":
                return (T) ChineseFakerUtil.generateAddress();
            case "date":
                return (T) ChineseFakerUtil.generateDate();
            case "datetime":
                return (T) ChineseFakerUtil.generateDateTime();
            case "number":
                return (T) ChineseFakerUtil.generateInteger(1, 1000);
            case "price":
                return (T) BigDecimal.valueOf(ChineseFakerUtil.generatePrice(10, 10000));
            default:
                return defaultSupplier.get();
        }
    }
    
    /**
     * 批量生成数据（自动处理依赖关系）
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> batchGenerateData(BatchGenerateRequest batchRequest) {
        List<GenerateRequest> requests = batchRequest.getRequests();
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("生成请求列表不能为空");
        }
        
        boolean autoGenerateDependencies = batchRequest.getAutoGenerateDependencies() != null 
                ? batchRequest.getAutoGenerateDependencies() : true;
        boolean autoSort = batchRequest.getAutoSortByDependency() != null 
                ? batchRequest.getAutoSortByDependency() : true;
        
        // 复制请求列表，避免修改原始请求
        List<GenerateRequest> processedRequests = new ArrayList<>();
        for (GenerateRequest request : requests) {
            GenerateRequest copy = new GenerateRequest();
            copy.setTableName(request.getTableName());
            copy.setCount(request.getCount());
            copy.setFields(request.getFields());
            copy.setAutoGenerateDependencies(request.getAutoGenerateDependencies());
            copy.setSkipIfDependencyMissing(request.getSkipIfDependencyMissing());
            processedRequests.add(copy);
        }
        
        // 如果需要自动生成依赖数据，添加依赖表
        if (autoGenerateDependencies) {
            processedRequests = addDependencyRequests(processedRequests);
        }
        
        // 按依赖顺序排序
        if (autoSort) {
            processedRequests = sortRequestsByDependency(processedRequests);
        }
        
        // 检查依赖关系是否满足
        validateDependencies(processedRequests);
        
        // 按顺序生成数据
        Map<String, Integer> result = new LinkedHashMap<>();
        for (GenerateRequest request : processedRequests) {
            try {
                String tableName = request.getTableName();
                int count = generateData(request);
                result.put(tableName, count);
                log.info("成功生成 {} 表 {} 条数据", tableName, count);
            } catch (Exception e) {
                log.error("生成 {} 表数据失败: {}", request.getTableName(), e.getMessage());
                if (request.getSkipIfDependencyMissing() != null && request.getSkipIfDependencyMissing()) {
                    log.warn("跳过 {} 表的数据生成", request.getTableName());
                    result.put(request.getTableName(), 0);
                } else {
                    throw new RuntimeException("生成 " + request.getTableName() + " 表数据失败: " + e.getMessage(), e);
                }
            }
        }
        
        return result;
    }
    
    /**
     * 添加依赖表的生成请求
     */
    private List<GenerateRequest> addDependencyRequests(List<GenerateRequest> requests) {
        Set<String> existingTables = requests.stream()
                .map(req -> req.getTableName().toLowerCase())
                .collect(Collectors.toSet());
        
        List<GenerateRequest> result = new ArrayList<>(requests);
        
        // 检查每个请求是否需要生成依赖表
        for (GenerateRequest request : requests) {
            String tableName = request.getTableName().toLowerCase();
            boolean autoGen = request.getAutoGenerateDependencies() != null 
                    ? request.getAutoGenerateDependencies() : true;
            
            if (!autoGen) {
                continue;
            }
            
            // 检查是否需要生成依赖表
            List<String> dependencies = TableDependencyConfig.getDependencies(tableName);
            for (String depTable : dependencies) {
                if (!existingTables.contains(depTable)) {
                    GenerateRequest depRequest = new GenerateRequest();
                    depRequest.setTableName(depTable);
                    depRequest.setCount(request.getCount()); // 默认使用相同数量
                    depRequest.setAutoGenerateDependencies(false); // 避免递归生成
                    result.add(depRequest);
                    existingTables.add(depTable);
                    log.info("自动添加依赖表 {} 的生成请求", depTable);
                }
            }
            
            // 检查是否需要自动生成关联表（如生成users时自动生成addresses）
            List<String> autoGenTables = TableDependencyConfig.getAutoGenerateTables(tableName);
            for (String autoTable : autoGenTables) {
                if (!existingTables.contains(autoTable)) {
                    GenerateRequest autoRequest = new GenerateRequest();
                    autoRequest.setTableName(autoTable);
                    autoRequest.setCount(request.getCount());
                    autoRequest.setAutoGenerateDependencies(false);
                    result.add(autoRequest);
                    existingTables.add(autoTable);
                    log.info("自动添加关联表 {} 的生成请求", autoTable);
                }
            }
        }
        
        return result;
    }
    
    /**
     * 按依赖关系排序请求列表
     */
    private List<GenerateRequest> sortRequestsByDependency(List<GenerateRequest> requests) {
        List<String> tableNames = requests.stream()
                .map(req -> req.getTableName().toLowerCase())
                .collect(Collectors.toList());
        
        List<String> sortedTableNames = TableDependencyConfig.sortByDependency(tableNames);
        
        Map<String, GenerateRequest> requestMap = requests.stream()
                .collect(Collectors.toMap(
                        req -> req.getTableName().toLowerCase(),
                        req -> req,
                        (existing, replacement) -> existing
                ));
        
        List<GenerateRequest> sorted = new ArrayList<>();
        for (String tableName : sortedTableNames) {
            GenerateRequest request = requestMap.get(tableName);
            if (request != null) {
                sorted.add(request);
            }
        }
        
        return sorted;
    }
    
    /**
     * 验证依赖关系是否满足
     */
    private void validateDependencies(List<GenerateRequest> requests) {
        Set<String> processedTables = new HashSet<>();
        
        for (GenerateRequest request : requests) {
            String tableName = request.getTableName().toLowerCase();
            List<String> dependencies = TableDependencyConfig.getDependencies(tableName);
            
            if (!dependencies.isEmpty()) {
                for (String depTable : dependencies) {
                    if (!processedTables.contains(depTable)) {
                        // 检查数据库中是否已有数据
                        if (!hasDataInTable(depTable)) {
                            if (request.getSkipIfDependencyMissing() != null && 
                                request.getSkipIfDependencyMissing()) {
                                log.warn("表 {} 的依赖表 {} 不存在数据，将跳过生成", tableName, depTable);
                            } else {
                                throw new RuntimeException(
                                    String.format("表 %s 依赖表 %s，但该表中没有数据。请先生成依赖表的数据。", 
                                    tableName, depTable));
                            }
                        }
                    }
                }
            }
            
            processedTables.add(tableName);
        }
    }
    
    /**
     * 检查表中是否有数据
     */
    private boolean hasDataInTable(String tableName) {
        switch (tableName.toLowerCase()) {
            case "users":
                return userMapper.selectCount(null) > 0;
            case "categories":
                return categoryMapper.selectCount(null) > 0;
            case "products":
                return productMapper.selectCount(null) > 0;
            case "addresses":
                return addressMapper.selectCount(null) > 0;
            case "cart":
                return cartMapper.selectCount(null) > 0;
            case "orders":
                return orderMapper.selectCount(null) > 0;
            case "order_items":
                return orderItemMapper.selectCount(null) > 0;
            case "payments":
                return paymentMapper.selectCount(null) > 0;
            default:
                return false;
        }
    }
    
    /**
     * 为已生成的用户自动生成地址
     */
    @Transactional(rollbackFor = Exception.class)
    public int autoGenerateAddressesForUsers(int userCount) {
        List<User> users = userMapper.selectList(null);
        if (users.isEmpty()) {
            throw new RuntimeException("用户表中没有数据，无法生成地址");
        }
        
        List<Address> addresses = new ArrayList<>();
        int count = Math.min(userCount, users.size());
        
        for (int i = 0; i < count; i++) {
            User user = RandomUtil.randomEle(users);
            Address address = new Address();
            
            address.setUserId(user.getId());
            address.setReceiverName(ChineseFakerUtil.generateChineseName());
            address.setReceiverPhone(ChineseFakerUtil.generatePhone());
            address.setProvince(ChineseFakerUtil.generateProvince());
            address.setCity(ChineseFakerUtil.generateCity());
            address.setDistrict(ChineseFakerUtil.generateDistrict());
            address.setDetailAddress(ChineseFakerUtil.generateDetailAddress());
            address.setPostalCode(ChineseFakerUtil.generatePostalCode());
            BooleanEnum[] booleanEnums = BooleanEnum.values();
            address.setIsDefault(RandomUtil.randomEle(booleanEnums));
            address.setCreateTime(LocalDateTime.now());
            address.setUpdateTime(LocalDateTime.now());
            
            addresses.add(address);
        }
        
        for (Address address : addresses) {
            addressMapper.insert(address);
        }
        
        return addresses.size();
    }
}

