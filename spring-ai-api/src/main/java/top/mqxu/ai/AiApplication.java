package top.mqxu.ai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI 演示项目启动类
 *
 * @author mqxu
 */
@SpringBootApplication
@MapperScan("top.mqxu.ai.mapper")
public class AiApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
        System.out.println("AI 演示项目启动成功！");
        System.out.println("接口文档地址：http://localhost:8080/doc.html");
    }
}
