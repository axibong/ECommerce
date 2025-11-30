package com.ecommerce.datagenerator.config;

import lombok.Getter;

import java.util.*;

/**
 * 表依赖关系配置
 * 定义表之间的依赖关系和自动生成规则
 */
@Getter
public class TableDependencyConfig {
    
    /**
     * 表的依赖关系映射
     * Key: 表名
     * Value: 依赖的表名列表
     */
    private static final Map<String, List<String>> DEPENDENCIES = new HashMap<>();
    
    /**
     * 自动生成关系映射
     * Key: 主表名
     * Value: 自动生成的从表名列表
     */
    private static final Map<String, List<String>> AUTO_GENERATE_RELATIONS = new HashMap<>();
    
    /**
     * 表的生成顺序（拓扑排序后的顺序）
     */
    private static final List<String> GENERATION_ORDER = new ArrayList<>();
    
    static {
        // 初始化依赖关系
        DEPENDENCIES.put("products", Arrays.asList("categories"));
        DEPENDENCIES.put("addresses", Arrays.asList("users"));
        DEPENDENCIES.put("cart", Arrays.asList("users", "products"));
        DEPENDENCIES.put("orders", Arrays.asList("users", "addresses"));
        DEPENDENCIES.put("order_items", Arrays.asList("orders", "products"));
        DEPENDENCIES.put("payments", Arrays.asList("orders"));
        
        // 初始化自动生成关系（生成主表时，自动生成从表）
        AUTO_GENERATE_RELATIONS.put("users", Arrays.asList("addresses"));
        
        // 计算生成顺序
        GENERATION_ORDER.addAll(calculateGenerationOrder());
    }
    
    /**
     * 获取表的依赖关系
     */
    public static List<String> getDependencies(String tableName) {
        return DEPENDENCIES.getOrDefault(tableName, Collections.emptyList());
    }
    
    /**
     * 获取自动生成的关联表
     */
    public static List<String> getAutoGenerateTables(String tableName) {
        return AUTO_GENERATE_RELATIONS.getOrDefault(tableName, Collections.emptyList());
    }
    
    /**
     * 检查表是否有依赖
     */
    public static boolean hasDependencies(String tableName) {
        return DEPENDENCIES.containsKey(tableName) && !DEPENDENCIES.get(tableName).isEmpty();
    }
    
    /**
     * 检查是否可以自动生成关联表
     */
    public static boolean canAutoGenerate(String tableName) {
        return AUTO_GENERATE_RELATIONS.containsKey(tableName) && 
               !AUTO_GENERATE_RELATIONS.get(tableName).isEmpty();
    }
    
    /**
     * 获取表的生成顺序
     */
    public static List<String> getGenerationOrder() {
        return new ArrayList<>(GENERATION_ORDER);
    }
    
    /**
     * 根据依赖关系计算生成顺序（拓扑排序）
     */
    private static List<String> calculateGenerationOrder() {
        Set<String> allTables = new HashSet<>();
        allTables.addAll(DEPENDENCIES.keySet());
        for (List<String> deps : DEPENDENCIES.values()) {
            allTables.addAll(deps);
        }
        // 添加没有依赖关系的表
        allTables.add("users");
        allTables.add("categories");
        
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> visiting = new HashSet<>();
        
        for (String table : allTables) {
            if (!visited.contains(table)) {
                topologicalSort(table, visited, visiting, result);
            }
        }
        
        return result;
    }
    
    /**
     * 拓扑排序递归函数
     */
    private static void topologicalSort(String table, Set<String> visited, 
                                       Set<String> visiting, List<String> result) {
        if (visited.contains(table)) {
            return;
        }
        if (visiting.contains(table)) {
            // 检测到循环依赖，但我们的依赖关系应该是无环的
            return;
        }
        
        visiting.add(table);
        
        // 先处理依赖
        List<String> deps = DEPENDENCIES.get(table);
        if (deps != null) {
            for (String dep : deps) {
                if (!visited.contains(dep)) {
                    topologicalSort(dep, visited, visiting, result);
                }
            }
        }
        
        visiting.remove(table);
        visited.add(table);
        result.add(table);
    }
    
    /**
     * 按依赖顺序排序表列表
     */
    public static List<String> sortByDependency(List<String> tableNames) {
        List<String> order = getGenerationOrder();
        List<String> sorted = new ArrayList<>();
        
        // 按生成顺序添加
        for (String table : order) {
            if (tableNames.contains(table)) {
                sorted.add(table);
            }
        }
        
        // 添加不在依赖关系中的表（如果有）
        for (String table : tableNames) {
            if (!sorted.contains(table)) {
                sorted.add(table);
            }
        }
        
        return sorted;
    }
}

