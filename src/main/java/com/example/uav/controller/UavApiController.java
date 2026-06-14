package com.example.uav.controller;

import com.example.uav.common.core.domain.AjaxResult;
import com.example.uav.domain.Uav;
import com.example.uav.service.UavService;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 无人机管理 —— REST API 端（返回 JSON）。
 *
 * 接口列表：
 * GET    /api/uav         查询全部 / 按型号搜索
 * GET    /api/uav/{id}    查询单个
 * POST   /api/uav         新增
 * PUT    /api/uav/{id}    更新
 * DELETE /api/uav/{id}    删除（软删除）
 * POST   /api/uav/ai-generate  AI 批量生成
 *
 * 所有返回都用 AjaxResult 统一包装，前端只需处理一种格式。
 */
@RequiresAuthentication
@RestController
@RequestMapping("/api/uav")
public class UavApiController {

    @Resource
    private UavService uavService;

    /** 查询列表：传 keyword 则搜索，不传则返回全部 */
    @GetMapping
    public AjaxResult list(@RequestParam(required = false) String keyword) {
        List<Uav> list = (keyword != null && !keyword.isEmpty())
                ? uavService.search(keyword)
                : uavService.listAll();
        return AjaxResult.success(list);
    }

    /** 查询单个：找不到返回错误信息而非空 */
    @GetMapping("/{id}")
    public AjaxResult getById(@PathVariable Long id) {
        Uav uav = uavService.getById(id);
        if (uav == null) {
            return AjaxResult.error("无人机不存在");
        }
        return AjaxResult.success(uav);
    }

    /**
     * 新增无人机。
     * @Valid 触发的校验失败会由 GlobalExceptionHandler 兜底（Spring 自动抛 MethodArgumentNotValidException）。
     */
    @PostMapping
    public AjaxResult add(@Valid @RequestBody Uav uav) {
        uavService.add(uav);
        return AjaxResult.success("新增成功", uav);
    }

    /** 更新无人机：传入的 JSON 字段会覆盖原有值 */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @Valid @RequestBody Uav uav) {
        Uav updated = uavService.update(id, uav);
        return AjaxResult.success("更新成功", updated);
    }

    /** 删除无人机（软删除：deleted=1） */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        uavService.delete(id);
        return AjaxResult.success("删除成功");
    }

    /** AI 批量生成无人机，默认 5 架 */
    @PostMapping("/ai-generate")
    public AjaxResult aiGenerate(@RequestParam(defaultValue = "5") int count) {
        List<Uav> generated = uavService.aiGenerate(count);
        return AjaxResult.success("AI 已生成 " + generated.size() + " 架无人机", generated);
    }
}
