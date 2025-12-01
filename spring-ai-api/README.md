# Spring AI Alibaba 演示项目

基于 Spring Boot 3.5.5 + Spring AI Alibaba 1.0.0.4 的 AI 功能演示项目

## 一、项目简介

本项目演示了 Spring AI Alibaba 的核心功能，包括：

- AI 问答
- 作业点评（结构化输出）
- 课程推荐
-  知识点总结
- 思维导图生成（markdown）

## 二、技术栈

- **Java**：17
- **Spring Boot**：3.5.5
- **Spring AI Alibaba**：1.0.0.4
- **通义千问模型**：qwen-plus
- **构建工具**：Maven 3.8+

## 三、快速开始

### 3.1 环境准备

1. 安装 JDK 17+
2. 安装 Maven 3.8+

### 3.2 获取 API Key

1. 登录阿里云百炼：https://bailian.console.aliyun.com/?tab=model#/model-market，开通阿里云百炼模型服务
3. 创建 API Key：https://bailian.console.aliyun.com/?tab=model#/api-key
5. 复制 API Key（sk-xxx 格式）

### 3.3 配置 API Key

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: {DASHSCOPE_API_KEY}
```

这里的 `DASHSCOPE_API_KEY` 是配置到系统的环境变量。

> 这是 Linux/Mac 方式，Windows 方式可以参考 JAVA_HOME 的方式添加

```bash
export DASHSCOPE_API_KEY=sk-your-api-key-here
```

### 3.4 启动项目

```bash
# 进入项目目录
cd spring-ai-api

# 编译项目
mvn clean package

# 启动项目
mvn spring-boot:run
```

## 四、API 接口文档

> 想快速在 IDE 里体验接口，可直接使用模块化的 `.http` 文件（IntelliJ IDEA >= 2021.2、VS Code + REST Client 插件均支持）。  
> - `http/qna.http`：问答、联网搜索、模型切换、图片分析  
> - `http/homework.http`：作业点评  
> - `http/recommend.http`：课程推荐  
> - `http/summary.http`：课程总结 & 思维导图  
> 修改文件顶部的变量（如 `@baseUrl`、`@question`），然后点击每个 `###` 标题旁的 `Run`/`Send Request` 即可触发对应接口。

### 4.1 AI 问答

```http
POST /ai/qna/ask?question="什么是 Spring Boot？"
Content-Type: application/json
```

**响应示例**

```json
{
  "code": 200,
  "message": "success",
  "data": "Spring Boot 是..."
}
```

### 4.2 作业点评

```http
POST /ai/homework/review
Content-Type: application/json

{
  "taskDescription": "实现 Java 版本的冒泡排序算法",
  "studentAnswer": "public class Calculator { ... }"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "score": 85,
    "summary": "代码整体结构清晰...",
    "strengths": "1. 代码规范 2. 逻辑清晰",
    "weaknesses": "1. 缺少异常处理 2. 没有单元测试",
    "suggestions": "建议添加异常处理机制..."
  }
}
```

### 4.3 课程推荐

```http
POST /ai/recommend/courses
Content-Type: application/json

{
  "userLevel": "中级",
  "completedCourses": ["Java 基础", "Spring 入门"]
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    "Spring Boot 进阶",
    "Spring Cloud 微服务",
    "MyBatis 实战",
    "Redis 缓存应用",
    "Docker 容器化部署"
  ]
}
```

### 4.4 知识点总结

```http
POST /ai/summary/course
Content-Type: application/json

{
  "courseContent": "Spring Boot 是一个简化 Spring 应用开发的框架"
}
```

### 4.5 思维导图生成

```http
POST /ai/summary/mindmap
Content-Type: application/json

{
  "courseContent": "Java 集合框架包括 List、Set、Map..."
}
```

## 五、项目结构

```
spring-ai-api/
├── src/
│   ├── main/
│   │   ├── java/top/mqxu/ai/
│   │   │   ├── AiApplication.java      					 # 启动类
│   │   │   ├── config/
│   │   │   │   └── Knife4jConfig.java     				 # Knife4j 配置
│   │   │   ├── controller/
│   │   │   │   ├── AIQnaController.java          # 问答接口
│   │   │   │   ├── HomeworkReviewController.java  # 点评接口
│   │   │   │   ├── CourseRecommendController.java # 推荐接口
│   │   │   │   └── KnowledgeSummaryController.java # 总结接口
│   │   │   ├── service/
│   │   │   │   ├── AIQnaService.java
│   │   │   │   ├── HomeworkReviewService.java
│   │   │   │   ├── CourseRecommendService.java
│   │   │   │   └── KnowledgeSummaryService.java
│   │   │   └── model/
│   │   │       └── ReviewResult.java         # 点评结果
│   │   └── resources/
│   │       └── application.yml               # 配置文件
│   └── test/
│       └── java/top/mqxu/ai/
├── pom.xml
└── README.md
```

## 六、常见问题

### 6.1 API Key 无效

**错误信息**：`API Key is invalid`

**解决方法**：
1. 确认 API Key 格式正确（sk- 开头）
2. 检查阿里云账号是否有可用额度
3. 确认 API Key 已正确配置

### 6.2 请求超时

**错误信息**：`Request timeout`

**解决方法**：
1. 检查网络连接
2. 尝试使用流式响应
3. 减少输入内容长度

### 6.3 Token 超限

**错误信息**：`Token limit exceeded`

**解决方法**：
1. 减少输入文本长度
2. 调整 `max-tokens` 参数
3. 分段处理长文本

## 七、开发建议

1. **成本优化**
   - 使用缓存避免重复请求
   - 选择合适的模型（qwen-plus 性价比高）
   - 限制 `max-tokens` 控制输出长度

2. **性能优化**
   - 使用流式响应提升用户体验
   - 使用异步处理避免阻塞
   - 添加请求限流

3. **安全建议**
   - API Key 使用环境变量
   - 添加用户输入过滤
   - 限制请求频率

