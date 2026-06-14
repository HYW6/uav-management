package com.example.uav.service.impl;

import com.example.uav.domain.Uav;
import org.springframework.stereotype.Component;
import java.util.Random;

/**
 * AI 无人机生成器 —— 根据真实厂商和型号，随机生成合理范围内的无人机参数。
 *
 * 数据来源：大疆（DJI）、SenseFly、Wingtra、极飞（XAircraft）等厂商的公开产品规格。
 *
 * 生成思路：
 * 1. 随机选一个无人机类别（如"消费级四旋翼"）
 * 2. 从该类别的型号池中随机挑一个型号
 * 3. 根据该类别的真实参数范围，随机生成性能指标
 * 4. 打上 AI 生成的标记
 */
@Component
public class UavAiGenerator {

    private static final Random RANDOM = new Random();

    /**
     * 无人机类别定义：{类别名, 制造商}
     * 索引与 MODELS 数组一一对应。
     */
    private static final String[][] CATEGORIES = {
        {"消费级四旋翼", "DJI"},
        {"工业级多旋翼", "DJI"},
        {"固定翼测绘", "SenseFly"},
        {"垂直起降", "Wingtra"},
        {"农业植保", "XAircraft"},
    };

    /**
     * 各类别的候选型号池，索引必须和 CATEGORIES 对齐。
     * 每次随机从对应池中挑一个。
     */
    private static final String[][] MODELS = {
        {"Mini 4 Pro", "Air 3S", "Mavic 3 Pro"},
        {"Matrice 350 RTK", "FlyCart 30", "Inspire 3"},
        {"eBee X", "eBee TAC", "eBee Ag"},
        {"WingtraOne Gen II", "VTOL Mapper X"},
        {"P100 Pro", "V40 Pro", "P150"},
    };

    /**
     * 生成一架无人机。
     *
     * 参数范围参考真实产品规格设定，单位为：
     * - 载重 kg、高度 m、续航 min、速度 m/s、翼展 cm、重量 kg
     *
     * @param sequenceNumber 递增序号，用于生成唯一编号 UAV-AI-XXXX
     */
    public Uav generate(int sequenceNumber) {
        // 随机选一个类别，然后从该类别的型号池中随机挑一个
        int idx = RANDOM.nextInt(CATEGORIES.length);
        String[] category = CATEGORIES[idx];
        String[] modelPool = MODELS[idx];

        Uav uav = new Uav();
        uav.setUavCode(String.format("UAV-AI-%04d", sequenceNumber));  // 如 UAV-AI-0001
        uav.setModel(modelPool[RANDOM.nextInt(modelPool.length)]);
        uav.setManufacturer(category[1]);

        // 根据类别设置不同的参数范围，模拟真实数据
        switch (category[0]) {
            case "消费级四旋翼":
                // 轻便型：载重 0.2~1.7kg，续航 20~45min，适合航拍
                uav.setMaxPayload(round(RANDOM.nextDouble() * 1.5 + 0.2));
                uav.setMaxAltitude(2000 + RANDOM.nextInt(4000));
                uav.setMaxFlightTime(20 + RANDOM.nextInt(25));
                uav.setMaxSpeed(round(10.0 + RANDOM.nextDouble() * 15.0));
                uav.setWingspan(round(20.0 + RANDOM.nextDouble() * 40.0));
                uav.setWeight(round(0.2 + RANDOM.nextDouble() * 1.3));
                break;
            case "工业级多旋翼":
                // 重型：载重 1~9kg，续航 30~70min，适合物流、巡检
                uav.setMaxPayload(round(1.0 + RANDOM.nextDouble() * 8.0));
                uav.setMaxAltitude(3000 + RANDOM.nextInt(5000));
                uav.setMaxFlightTime(30 + RANDOM.nextInt(40));
                uav.setMaxSpeed(round(15.0 + RANDOM.nextDouble() * 15.0));
                uav.setWingspan(round(300.0 + RANDOM.nextDouble() * 600.0));
                uav.setWeight(round(3.0 + RANDOM.nextDouble() * 12.0));
                break;
            case "固定翼测绘":
                // 长航程：载重 0.5~3.5kg，续航 40~90min，适合大范围测绘
                uav.setMaxPayload(round(0.5 + RANDOM.nextDouble() * 3.0));
                uav.setMaxAltitude(2000 + RANDOM.nextInt(4000));
                uav.setMaxFlightTime(40 + RANDOM.nextInt(50));
                uav.setMaxSpeed(round(15.0 + RANDOM.nextDouble() * 20.0));
                uav.setWingspan(round(90.0 + RANDOM.nextDouble() * 130.0));
                uav.setWeight(round(1.0 + RANDOM.nextDouble() * 4.0));
                break;
            case "农业植保":
                // 大载重低空：载重 10~40kg，飞行高度低（500~2000m），速度慢，适合喷药撒肥
                uav.setMaxPayload(round(10.0 + RANDOM.nextDouble() * 30.0));
                uav.setMaxAltitude(500 + RANDOM.nextInt(1500));
                uav.setMaxFlightTime(10 + RANDOM.nextInt(15));
                uav.setMaxSpeed(round(3.0 + RANDOM.nextDouble() * 7.0));
                uav.setWingspan(round(150.0 + RANDOM.nextDouble() * 200.0));
                uav.setWeight(round(10.0 + RANDOM.nextDouble() * 30.0));
                break;
            default:
                // "垂直起降"类别：通用范围
                uav.setMaxPayload(round(RANDOM.nextDouble() * 5.0));
                uav.setMaxAltitude(1000 + RANDOM.nextInt(5000));
                uav.setMaxFlightTime(15 + RANDOM.nextInt(60));
                uav.setMaxSpeed(round(5.0 + RANDOM.nextDouble() * 25.0));
                uav.setWingspan(round(50.0 + RANDOM.nextDouble() * 500.0));
                uav.setWeight(round(0.5 + RANDOM.nextDouble() * 15.0));
        }

        uav.setStatus(1);
        uav.setRemark("由AI规则引擎自动生成");
        uav.setAiGenerated(1);  // 标记为 AI 生成
        return uav;
    }

    /** 保留两位小数，如 3.14159 → 3.14 */
    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
