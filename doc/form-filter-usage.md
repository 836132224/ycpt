# 流程表单过滤功能使用文档

## 功能概述
系统现在支持根据流程表单的字段值对任务和流程实例进行过滤查询。该功能基于Flowable的流程变量机制实现，能够灵活地根据表单数据筛选相关的流程数据。

## 核心变更

### 1. ProcessQuery扩展
- 新增 `formFilters` 字段，支持通过Map形式传递表单过滤条件
- 支持字符串的模糊匹配和数值的精确匹配

### 2. ProcessUtils增强
- 为TaskQuery、HistoricTaskInstanceQuery、HistoricProcessInstanceQuery添加表单过滤支持
- 自动处理不同类型查询对象的表单过滤逻辑

### 3. 新增控制器
- `WfProcessFormController` 提供REST API接口

## 使用方法

### 代码使用示例

```java
// 1. 基本用法
ProcessQuery processQuery = new ProcessQuery();
Map<String, Object> formFilters = new HashMap<>();
formFilters.put("applicant", "张三");
formFilters.put("amount", 10000.0);
formFilters.put("status", "approved");
processQuery.setFormFilters(formFilters);

// 查询待办任务
List<WfTaskVo> tasks = wfProcessService.selectPageTodoProcessList(processQuery);

// 2. 字符串模糊匹配（自动添加%通配符）
Map<String, Object> filters = new HashMap<>();
filters.put("title", "采购");  // 会自动转换为 LIKE '%采购%'
processQuery.setFormFilters(filters);

// 3. 数值精确匹配
Map<String, Object> numFilters = new HashMap<>();
numFilters.put("budget", 50000);  // 精确匹配
processQuery.setFormFilters(numFilters);
```

### REST API使用

#### 查询待办任务（POST）
```bash
POST /workflow/process/form/todo/tasks?processKey=leave_approval
Content-Type: application/json

{
  "applicant": "张三",
  "department": "技术部",
  "amount": 5000
}
```

#### 示例查询（GET）
```bash
GET /workflow/process/form/example/filter?applicant=李四&amount=10000&status=pending
```

## 支持的表单字段类型

### 1. 字符串类型
and
- 自动使用 `LIKE '%value%'` 进行模糊匹配
- 适用场景：姓名、部门、描述等文本字段

### 2. 数值类型
- 使用 `=` 进行精确匹配
- 适用场景：金额、数量、编号等

### 3. 其他对象类型
- 使用 `=` 进行精确匹配
- 适用场景：布尔值、日期等

## 技术实现原理

### 1. 数据存储
- Flowable将表单数据存储为流程变量（ACT_RU_VARIABLE表）
- 变量名对应表单字段名，变量值对应表单值

### 2. 查询机制
- Task查询：使用 `processVariableValueLike` 和 `processVariableValueEquals`
- 历史任务查询：使用 `processVariableValueLike` 和 `processVariableValueEquals`
- 历史流程实例查询：使用 `variableValueLike` 和 `variableValueEquals`

### 3. 性能考虑
- 表单过滤基于数据库索引优化
- 建议为常用表单字段在ACT_RU_VARIABLE表建立索引

## 最佳实践

### 1. 字段命名规范
- 使用有意义的英文或拼音字段名
- 避免使用特殊字符和空格

### 2. 性能优化
- 优先使用精确匹配而非模糊匹配
- 组合查询时，将最常用的条件放在前面

### 3. 错误处理
- 表单过滤出错不会影响主查询
- 系统会记录警告日志并继续执行

## 注意事项

1. **字段名一致性**：确保查询时的字段名与表单设计中定义的字段名完全一致
2. **数据类型匹配**：数值类型查询时需要传递正确的数据类型
3. **权限控制**：过滤结果仍受系统权限控制，用户只能看到自己有权限的数据
4. **性能监控**：大量数据查询时建议分页处理

## 扩展开发

如需支持更复杂的查询条件（如范围查询、多值查询），可扩展ProcessUtils类：

```java
// 支持范围查询示例
public static void addRangeFilter(TaskQuery query, String fieldName, Object minValue, Object maxValue) {
    // 实现范围查询逻辑
}
```

## 调试技巧

启用调试日志可查看SQL执行详情，在 `logback.xml` 中配置：

```xml
<logger name="org.flowable" level="debug" />
<logger name="java.sql" level="debug" />
```