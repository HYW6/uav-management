package com.example.uav.repository;

import com.example.uav.domain.Uav;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 无人机数据访问层（MyBatis Mapper）。
 *
 * 全部使用注解 SQL，没有 XML 映射文件。
 * 所有查询都加 {@code deleted = 0} 条件，实现软删除过滤。
 *
 * 为什么用注解而不是 XML？
 * SQL 较短时注解更方便，SQL 和接口在一起也更好找。
 * SQL 变复杂（多表联查、动态条件）时可改用 XML。
 */
@Mapper
public interface UavMapper {

    /** 查询所有未删除的无人机，按 ID 倒序（最新的在前面） */
    @Select("SELECT * FROM t_uav WHERE deleted = 0 ORDER BY id DESC")
    List<Uav> findAll();

    /** 按主键查询单条，排除已删除 */
    @Select("SELECT * FROM t_uav WHERE id = #{id} AND deleted = 0")
    Uav findById(Long id);

    /** 按注册编号查询（用于唯一性校验） */
    @Select("SELECT * FROM t_uav WHERE uav_code = #{uavCode} AND deleted = 0")
    Uav findByCode(String uavCode);

    /**
     * 按型号模糊搜索。
     * SQLite 的字符串拼接用 ||，MySQL 用 CONCAT()，
     * 这里用的是 SQLite 语法。
     */
    @Select("SELECT * FROM t_uav WHERE model LIKE '%' || #{keyword} || '%' AND deleted = 0 ORDER BY id DESC")
    List<Uav> searchByModel(String keyword);

    /**
     * 插入新记录。
     * {@code @Options(useGeneratedKeys = true)} 让 MyBatis 自动回填自增主键到 uav.id。
     */
    @Insert("INSERT INTO t_uav(uav_code, model, manufacturer, max_payload, max_altitude, " +
            "max_flight_time, max_speed, wingspan, weight, status, remark, ai_generated) " +
            "VALUES(#{uavCode}, #{model}, #{manufacturer}, #{maxPayload}, #{maxAltitude}, " +
            "#{maxFlightTime}, #{maxSpeed}, #{wingspan}, #{weight}, #{status}, #{remark}, #{aiGenerated})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Uav uav);

    /** 全量更新：所有字段都重新赋值 */
    @Update("UPDATE t_uav SET uav_code=#{uavCode}, model=#{model}, manufacturer=#{manufacturer}, " +
            "max_payload=#{maxPayload}, max_altitude=#{maxAltitude}, max_flight_time=#{maxFlightTime}, " +
            "max_speed=#{maxSpeed}, wingspan=#{wingspan}, weight=#{weight}, status=#{status}, " +
            "remark=#{remark} WHERE id=#{id}")
    int update(Uav uav);

    /** 软删除：只改 deleted 标记，不删数据 */
    @Update("UPDATE t_uav SET deleted=1 WHERE id=#{id}")
    int deleteById(Long id);

    /** 统计未删除的记录数 */
    @Select("SELECT COUNT(*) FROM t_uav WHERE deleted=0")
    int count();

    /** 统计所有记录数（含已删除），用于 AI 生成时计算序号 */
    @Select("SELECT COUNT(*) FROM t_uav")
    int countAll();
}
