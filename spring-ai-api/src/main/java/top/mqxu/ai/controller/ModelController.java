package top.mqxu.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import top.mqxu.ai.service.AIQnaService;
import top.mqxu.ai.service.ModelService;
import top.wxy.starter.common.result.Result;

import java.util.List;
import java.util.Map;

/**
 * 模型控制器
 *
 * @author mqxu
 */
@RestController
@RequestMapping("/model")
@RequiredArgsConstructor
@Tag(name = "模型模块")
public class ModelController {

    private final ModelService modelService;
    private final AIQnaService aiQnaService;

    /**
     * 获取模型列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取模型列表", description = "获取所有可用的AI模型列表")
    public Result<List<ModelService.ModelInfo>> getModelList() {
        try {
            List<ModelService.ModelInfo> models = modelService.getModelList();
            return Result.success(models);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前模型
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前模型", description = "获取当前正在使用的AI模型")
    public Result<Map<String, String>> getCurrentModel() {
        try {
            // 这里可以从配置或用户设置中获取当前模型
            // 暂时返回默认模型
            String defaultModel = modelService.getDefaultModel();
            return Result.success(Map.of("model", defaultModel));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 切换模型
     */
    @PostMapping("/switch")
    @Operation(summary = "切换模型", description = "切换当前使用的AI模型")
    public Result<Void> switchModel(@RequestBody Map<String, String> request) {
        try {
            String model = request.get("model");
            if (model == null || model.isEmpty()) {
                return Result.error("模型名称不能为空");
            }
            aiQnaService.changeModel(model);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

