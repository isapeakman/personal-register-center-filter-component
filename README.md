# Register Center Filter

基于 Spring Boot 自动装配机制的注册中心过滤器组件，支持 Nacos 与 Eureka 注册中心的运行时切换。

## 特性

- **运行时切换**：通过配置属性即可切换注册中心，无需修改代码
- **版本兼容**：支持 Spring Boot 2.x 和 3.x
- **精确过滤**：只排除服务发现相关的自动配置类，不影响配置中心功能

## 使用方法

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>register-center-filter</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. 配置注册中心类型

在 `application.properties` 或 `application.yml` 中配置：

```properties
# 使用 Nacos（默认）
service.register.type=nacos

# 使用 Eureka
service.register.type=eureka
```

### 3. 添加注册中心依赖

根据选择的注册中心类型，在项目中添加对应的依赖：

**Nacos：**
```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

**Eureka：**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

## 注意事项

### Spring Boot 版本兼容性

本组件使用 `spring.factories` 文件注册过滤器，同时兼容 Spring Boot 2.x 和 3.x：

- **Spring Boot 2.x**：直接读取 `spring.factories`
- **Spring Boot 3.x**：兼容读取 `spring.factories`

### 注册中心版本适配

Nacos 和 Eureka 的自动配置类可能会随版本变化而调整。如果在使用过程中发现某些 Bean 没有被正确过滤，需要更新以下文件中的配置类列表：

- [NacosAutoConfigurationBean.java](src/main/java/com/example/bean/NacosAutoConfigurationBean.java)：Nacos 自动配置类列表
- [EurekaAutoConfigurationBean.java](src/main/java/com/example/bean/EurekaAutoConfigurationBean.java)：Eureka 自动配置类列表

**查看方式**：启动应用时添加 `debug=true` 配置，日志中会显示所有自动配置类的加载情况。

## 工作原理

组件通过 `AutoConfigurationImportFilter` 接口拦截自动配置类的加载，根据配置的 `service.register.type` 值，过滤掉不需要的注册中心自动配置类。

### 执行流程

#### 流程一：过滤器注册与初始化

![执行流程一](process1.png)

#### 流程二：自动配置类过滤

![执行流程二](process2.png)

## License

MIT License