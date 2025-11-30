package com.ecommerce.datagenerator.util;

import com.github.javafaker.Faker;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

/**
 * 中文数据生成工具类
 * 基于Java Faker和Hutool生成中文测试数据
 */
public class ChineseFakerUtil {
    
    private static final Faker faker = new Faker(new Locale("zh-CN"));
    
    /**
     * 生成中文姓名
     */
    public static String generateChineseName() {
        return faker.name().fullName();
    }
    
    /**
     * 生成中文姓氏
     */
    public static String generateChineseLastName() {
        return faker.name().lastName();
    }
    
    /**
     * 生成中文名字
     */
    public static String generateChineseFirstName() {
        return faker.name().firstName();
    }
    
    /**
     * 生成手机号
     */
    public static String generatePhone() {
        // 中国手机号：1开头，第二位3-9，共11位
        String[] prefixes = {"130", "131", "132", "133", "134", "135", "136", "137", "138", "139",
                            "150", "151", "152", "153", "155", "156", "157", "158", "159",
                            "180", "181", "182", "183", "184", "185", "186", "187", "188", "189"};
        String prefix = RandomUtil.randomEle(prefixes);
        String suffix = String.format("%08d", RandomUtil.randomInt(0, 100000000));
        return prefix + suffix;
    }
    
    /**
     * 生成邮箱
     */
    public static String generateEmail() {
        return faker.internet().emailAddress();
    }
    
    /**
     * 生成中文地址
     */
    public static String generateAddress() {
        return faker.address().fullAddress();
    }
    
    /**
     * 生成省份
     */
    public static String generateProvince() {
        String[] provinces = {"北京市", "上海市", "天津市", "重庆市", "河北省", "山西省", "内蒙古自治区",
                             "辽宁省", "吉林省", "黑龙江省", "江苏省", "浙江省", "安徽省", "福建省",
                             "江西省", "山东省", "河南省", "湖北省", "湖南省", "广东省", "广西壮族自治区",
                             "海南省", "四川省", "贵州省", "云南省", "西藏自治区", "陕西省", "甘肃省",
                             "青海省", "宁夏回族自治区", "新疆维吾尔自治区"};
        return RandomUtil.randomEle(provinces);
    }
    
    /**
     * 生成城市
     */
    public static String generateCity() {
        String[] cities = {"北京", "上海", "广州", "深圳", "杭州", "南京", "成都", "武汉", "西安",
                          "重庆", "天津", "苏州", "长沙", "郑州", "青岛", "大连", "宁波", "厦门",
                          "无锡", "福州", "合肥", "济南", "哈尔滨", "长春", "沈阳", "石家庄", "太原",
                          "南昌", "昆明", "贵阳", "南宁", "海口", "兰州", "银川", "西宁", "乌鲁木齐"};
        return RandomUtil.randomEle(cities);
    }
    
    /**
     * 生成区县
     */
    public static String generateDistrict() {
        String[] districts = {"朝阳区", "海淀区", "西城区", "东城区", "丰台区", "石景山区", "通州区",
                             "昌平区", "大兴区", "房山区", "顺义区", "怀柔区", "平谷区", "密云区", "延庆区"};
        return RandomUtil.randomEle(districts);
    }
    
    /**
     * 生成详细地址
     */
    public static String generateDetailAddress() {
        String[] streets = {"中山路", "解放路", "人民路", "建设路", "和平路", "胜利路", "光明路",
                           "友谊路", "文化路", "新华路", "青年路", "公园路", "学院路", "科技路"};
        String street = RandomUtil.randomEle(streets);
        int number = RandomUtil.randomInt(1, 999);
        return street + number + "号";
    }
    
    /**
     * 生成邮编
     */
    public static String generatePostalCode() {
        return String.format("%06d", RandomUtil.randomInt(100000, 999999));
    }
    
    /**
     * 生成日期（过去30年内）
     */
    public static LocalDate generateDate() {
        Date date = faker.date().birthday(18, 80);
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    
    /**
     * 生成日期时间
     */
    public static LocalDateTime generateDateTime() {
        Date date = faker.date().between(
            Date.from(LocalDateTime.now().minusYears(1).atZone(ZoneId.systemDefault()).toInstant()),
            new Date()
        );
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    
    /**
     * 生成随机整数
     */
    public static Integer generateInteger(int min, int max) {
        return RandomUtil.randomInt(min, max);
    }
    
    /**
     * 生成随机小数（价格）
     */
    public static Double generatePrice(double min, double max) {
        return RandomUtil.randomDouble(min, max);
    }
    
    /**
     * 生成商品名称
     */
    public static String generateProductName() {
        String[] categories = {"手机", "电脑", "电视", "冰箱", "洗衣机", "空调", "耳机", "键盘", "鼠标",
                              "平板", "相机", "手表", "包包", "鞋子", "衣服", "裤子", "化妆品", "护肤品",
                              "食品", "饮料", "书籍", "玩具", "家具", "灯具", "厨具", "运动用品"};
        String category = RandomUtil.randomEle(categories);
        String[] brands = {"品牌A", "品牌B", "品牌C", "品牌D", "品牌E", "优质", "精选", "高端", "经典"};
        String brand = RandomUtil.randomEle(brands);
        return brand + category + " " + RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 4);
    }
    
    /**
     * 生成品牌名称
     */
    public static String generateBrand() {
        String[] brands = {"Apple", "Samsung", "华为", "小米", "OPPO", "vivo", "联想", "戴尔", "惠普",
                          "索尼", "松下", "美的", "格力", "海尔", "海信", "TCL", "创维", "长虹"};
        return RandomUtil.randomEle(brands);
    }
    
    /**
     * 生成商品描述
     */
    public static String generateDescription() {
        String[] templates = {
            "高品质{0}，性能卓越，值得拥有",
            "全新{0}，品质保证，售后无忧",
            "精选{0}，物美价廉，性价比高",
            "热销{0}，用户好评如潮",
            "经典{0}，传承品质，值得信赖"
        };
        String template = RandomUtil.randomEle(templates);
        return StrUtil.format(template, "商品");
    }
    
    /**
     * 生成用户名
     */
    public static String generateUsername() {
        return "user_" + RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz0123456789", 8);
    }
    
    /**
     * 生成昵称
     */
    public static String generateNickname() {
        String[] adjectives = {"阳光", "快乐", "勇敢", "智慧", "优雅", "温柔", "坚强", "自信", "开朗", "活泼"};
        String[] nouns = {"小明", "小红", "小刚", "小美", "小强", "小丽", "小华", "小芳", "小军", "小静"};
        return RandomUtil.randomEle(adjectives) + RandomUtil.randomEle(nouns);
    }
    
    /**
     * 生成订单号
     */
    public static String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + RandomUtil.randomString("0123456789", 4);
    }
    
    /**
     * 生成支付流水号
     */
    public static String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + RandomUtil.randomString("0123456789", 4);
    }
}

