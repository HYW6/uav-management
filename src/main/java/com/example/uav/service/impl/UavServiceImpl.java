package com.example.uav.service.impl;

import com.example.uav.domain.Uav;
import com.example.uav.repository.UavMapper;
import com.example.uav.service.UavService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 无人机业务实现。
 *
 * {@code @Transactional} 只在写操作（add/update/delete/aiGenerate）上标注，
 * 读操作不需要事务，减少数据库开销。
 */
@Service
public class UavServiceImpl implements UavService {

    @Resource
    private UavMapper uavMapper;

    @Resource
    private UavAiGenerator aiGenerator;

    @Override
    public List<Uav> listAll() {
        return uavMapper.findAll();
    }

    @Override
    public Uav getById(Long id) {
        return uavMapper.findById(id);
    }

    @Override
    public List<Uav> search(String keyword) {
        return uavMapper.searchByModel(keyword);
    }

    /**
     * 新增无人机，强制标记为人工录入（aiGenerated=0），
     * 防止前端传了 aiGenerated=1 冒充 AI 生成。
     */
    @Override
    @Transactional
    public Uav add(Uav uav) {
        uav.setAiGenerated(0);  // 强制标记为人工录入
        uavMapper.insert(uav);
        return uav;
    }

    /** 更新后重新查询返回最新数据，确保前端拿到的是数据库中的真实状态 */
    @Override
    @Transactional
    public Uav update(Long id, Uav uav) {
        uav.setId(id);
        uavMapper.update(uav);
        return uavMapper.findById(id);
    }

    /** 软删除：SQL 中只把 deleted 设为 1，数据不会真的从库中消失 */
    @Override
    @Transactional
    public void delete(Long id) {
        uavMapper.deleteById(id);
    }

    /**
     * AI 批量生成。
     *
     * 序号算法：totalCount + i + 1
     * totalCount 是数据库中已有总数（含已删除），
     * 这样即使删除了部分记录，序号也不会重复。
     */
    @Override
    @Transactional
    public List<Uav> aiGenerate(int count) {
        List<Uav> generated = new ArrayList<>();
        int totalCount = uavMapper.countAll();  // 含已删除，确保编号唯一

        for (int i = 0; i < count; i++) {
            Uav aiUav = aiGenerator.generate(totalCount + i + 1);
            uavMapper.insert(aiUav);
            generated.add(aiUav);
        }
        return generated;
    }
}
