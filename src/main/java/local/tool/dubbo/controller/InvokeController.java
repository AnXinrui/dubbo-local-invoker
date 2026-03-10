package local.tool.dubbo.controller;

import local.tool.dubbo.dto.InvokeRequest;
import local.tool.dubbo.dto.InvokeResponse;
import local.tool.dubbo.service.DubboGenericInvokeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 泛化调用 HTTP 接口
 * @author: xinrui.an
 * @date: 2026-03-10
 */
@RestController
@RequestMapping("/api")
public class InvokeController {

    private final DubboGenericInvokeService dubboGenericInvokeService;

    public InvokeController(DubboGenericInvokeService dubboGenericInvokeService) {
        this.dubboGenericInvokeService = dubboGenericInvokeService;
    }

    @PostMapping("/invoke")
    public InvokeResponse invoke(@RequestBody InvokeRequest request) {
        return dubboGenericInvokeService.invoke(request);
    }
}
