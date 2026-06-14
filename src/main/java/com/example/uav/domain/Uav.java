package com.example.uav.domain;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 无人机实体 —— 对应数据库 t_uav 表，每一条记录代表一架无人机。
 *
 * 命名约定：
 * - uavCode：无人机注册编号（唯一标识）
 * - aiGenerated：0=手工录入，1=AI 自动生成
 * - deleted：0=正常，1=已删除（软删除，数据仍在库中）
 */
public class Uav {

    private Long id;

    @NotBlank(message = "注册编号不能为空")
    private String uavCode;         // 注册编号，如 UAV-AI-0001

    @NotBlank(message = "型号不能为空")
    private String model;           // 型号名称，如 "Mavic 3 Pro"

    private String manufacturer;    // 制造商，如 "DJI"
    private Double maxPayload;      // 最大载重（kg）
    private Integer maxAltitude;    // 最大飞行高度（m）
    private Integer maxFlightTime;  // 最长续航时间（min）
    private Double maxSpeed;        // 最大飞行速度（m/s）
    private Double wingspan;        // 翼展（cm）
    private Double weight;          // 自重（kg）

    @NotNull(message = "状态不能为空")
    private Integer status;         // 1=可用，0=停用

    private String remark;          // 备注
    private Integer aiGenerated;    // 0=人工录入，1=AI 生成
    private String createdAt;       // 创建时间
    private String updatedAt;       // 最后修改时间
    private Integer deleted;        // 0=正常，1=已删除（软删除）

    // ===== Getter / Setter =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUavCode() { return uavCode; }
    public void setUavCode(String uavCode) { this.uavCode = uavCode; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public Double getMaxPayload() { return maxPayload; }
    public void setMaxPayload(Double maxPayload) { this.maxPayload = maxPayload; }

    public Integer getMaxAltitude() { return maxAltitude; }
    public void setMaxAltitude(Integer maxAltitude) { this.maxAltitude = maxAltitude; }

    public Integer getMaxFlightTime() { return maxFlightTime; }
    public void setMaxFlightTime(Integer maxFlightTime) { this.maxFlightTime = maxFlightTime; }

    public Double getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(Double maxSpeed) { this.maxSpeed = maxSpeed; }

    public Double getWingspan() { return wingspan; }
    public void setWingspan(Double wingspan) { this.wingspan = wingspan; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Integer getAiGenerated() { return aiGenerated; }
    public void setAiGenerated(Integer aiGenerated) { this.aiGenerated = aiGenerated; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
