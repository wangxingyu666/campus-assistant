package top.mqxu.ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型服务
 *
 * @author mqxu
 */
@Service
@RequiredArgsConstructor
public class ModelService {

    /**
     * 获取模型列表
     */
    public List<ModelInfo> getModelList() {
        List<ModelInfo> models = new ArrayList<>();
        
        // 通义千问模型列表
        models.add(new ModelInfo("qwen-turbo", "通义千问-Turbo", "快速响应版本"));
        models.add(new ModelInfo("qwen-plus", "通义千问-Plus", "平衡版本"));
        models.add(new ModelInfo("qwen-max", "通义千问-Max", "最强版本"));
        models.add(new ModelInfo("qwen-max-longcontext", "通义千问-Max长文本", "长文本版本"));
        models.add(new ModelInfo("qwen-vl-max-latest", "通义千问-VL", "多模态版本"));
        
        return models;
    }

    /**
     * 获取默认模型
     */
    public String getDefaultModel() {
        return "qwen-turbo";
    }

    /**
     * 模型信息
     */
    public static class ModelInfo {
        private String modelId;
        private String modelName;
        private String description;

        public ModelInfo(String modelId, String modelName, String description) {
            this.modelId = modelId;
            this.modelName = modelName;
            this.description = description;
        }

        // Getters and Setters
        public String getModelId() {
            return modelId;
        }

        public void setModelId(String modelId) {
            this.modelId = modelId;
        }

        public String getModelName() {
            return modelName;
        }

        public void setModelName(String modelName) {
            this.modelName = modelName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}

