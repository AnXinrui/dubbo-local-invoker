package local.tool.dubbo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @description: 本地 Dubbo 泛化调用工具启动类
 * @author: xinrui.an
 * @date: 2026-03-10
 */
@SpringBootApplication
public class DubboLocalInvokerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DubboLocalInvokerApplication.class, args);
    }
}
