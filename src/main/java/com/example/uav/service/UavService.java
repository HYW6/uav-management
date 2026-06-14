
package com.example.uav.service;

import com.example.uav.domain.Uav;
import java.util.List;

/**
 * 无人机业务接口 —— 定义所有无人机相关的业务操作。
 *
 * 接口与实现分离的好处：
 * 1. Controller 只依赖接口，不关心具体实现
 * 2. 方便单元测试时 Mock
 * 3. 后期可换实现（如从 MyBatis 换成 JPA 只改 impl）
 */
public interface UavService {

    /** 查询所有未删除的无人机 */
    List<Uav> listAll();

    /** 根据主键查询单架无人机 */
    Uav getById(Long id);

    /** 根据型号关键词模糊搜索 */
    List<Uav> search(String keyword);

    /** 新增无人机（默认标记为人工录入，aiGenerated=0） */
    Uav add(Uav uav);

    /** 根据 ID 更新无人机信息 */
    Uav update(Long id, Uav uav);

    /** 软删除（将 deleted 标记为 1） */
    void delete(Long id);

    /** AI 批量生成 count 架无人机 */
    List<Uav> aiGenerate(int count);
}
