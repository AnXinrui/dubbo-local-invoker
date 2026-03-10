package local.tool.dubbo.service;

import com.alibaba.fastjson.JSON;
import local.tool.dubbo.dto.InvokeRequest;
import local.tool.dubbo.dto.InvokeResponse;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.rpc.service.GenericService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description: Dubbo 泛化调用
 * @author: xinrui.an
 * @date: 2026-03-10
 */
@Service
public class DubboGenericInvokeService {

    private static final Logger LOG = LoggerFactory.getLogger(DubboGenericInvokeService.class);

    private static final String DEFAULT_VERSION = "1.0.0";
    private static final String DEFAULT_GROUP = "dubbo";
    private static final int DEFAULT_TIMEOUT = 100000;

    public InvokeResponse invoke(InvokeRequest req) {
        if (req.getHostPort() == null || req.getHostPort().trim().isEmpty()) {
            return InvokeResponse.fail("hostPort 不能为空，格式: ip:20880");
        }
        if (req.getInterfaceClass() == null || req.getInterfaceClass().trim().isEmpty()) {
            return InvokeResponse.fail("interfaceClass 不能为空");
        }
        if (req.getMethod() == null || req.getMethod().trim().isEmpty()) {
            return InvokeResponse.fail("method 不能为空");
        }
        String url = buildUrl(req);
        ReferenceConfig<GenericService> reference = new ReferenceConfig<>();
        try {
            reference.setApplication(new ApplicationConfig("dubbo-local-invoker"));
            reference.setUrl(url);
            reference.setInterface(req.getInterfaceClass());
            reference.setGeneric("true");
            reference.setTimeout(req.getTimeout() != null ? req.getTimeout() : DEFAULT_TIMEOUT);
            GenericService genericService = reference.get();
            String[] types = null;
            if (req.getParameterTypes() != null && !req.getParameterTypes().isEmpty()) {
                types = req.getParameterTypes().toArray(new String[0]);
            }
            Object[] args = convertArgs(req.getParameterTypes(), req.getArgs());
            Object result = genericService.$invoke(req.getMethod(), types, args);
            return InvokeResponse.ok(result);
        } catch (Exception e) {
            LOG.error("dubbo invoke error", e);
            return InvokeResponse.fail(e.getMessage());
        } finally {
            reference.destroy();
        }
    }

    private String buildUrl(InvokeRequest req) {
        String hostPort = req.getHostPort().trim();
        if (!hostPort.startsWith("dubbo://")) {
            hostPort = "dubbo://" + hostPort;
        }
        StringBuilder sb = new StringBuilder(hostPort);
        if (!hostPort.contains("?")) {
            sb.append("?");
        } else {
            sb.append("&");
        }
        sb.append("version=").append(req.getVersion() != null ? req.getVersion() : DEFAULT_VERSION);
        sb.append("&group=").append(req.getGroup() != null ? req.getGroup() : DEFAULT_GROUP);
        sb.append("&timeout=").append(req.getTimeout() != null ? req.getTimeout() : DEFAULT_TIMEOUT);
        return sb.toString();
    }

    private Object[] convertArgs(List<String> parameterTypes, List<Object> args) {
        if (args == null || args.isEmpty()) {
            return new Object[0];
        }
        if (parameterTypes == null || parameterTypes.size() != args.size()) {
            return args.toArray();
        }
        Object[] out = new Object[args.size()];
        for (int i = 0; i < args.size(); i++) {
            out[i] = convertArg(parameterTypes.get(i), args.get(i));
        }
        return out;
    }

    private Object convertArg(String type, Object value) {
        if (value == null) {
            return null;
        }
        if (type == null) {
            return value;
        }
        if (value instanceof Map) {
            return value;
        }
        switch (type) {
            case "int":
            case "java.lang.Integer":
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                return Integer.parseInt(String.valueOf(value));
            case "long":
            case "java.lang.Long":
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                }
                return Long.parseLong(String.valueOf(value));
            case "double":
            case "java.lang.Double":
                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                }
                return Double.parseDouble(String.valueOf(value));
            case "float":
            case "java.lang.Float":
                if (value instanceof Number) {
                    return ((Number) value).floatValue();
                }
                return Float.parseFloat(String.valueOf(value));
            case "boolean":
            case "java.lang.Boolean":
                if (value instanceof Boolean) {
                    return value;
                }
                return Boolean.parseBoolean(String.valueOf(value));
            case "byte":
            case "java.lang.Byte":
                if (value instanceof Number) {
                    return ((Number) value).byteValue();
                }
                return Byte.parseByte(String.valueOf(value));
            case "short":
            case "java.lang.Short":
                if (value instanceof Number) {
                    return ((Number) value).shortValue();
                }
                return Short.parseShort(String.valueOf(value));
            case "java.lang.String":
                return String.valueOf(value);
            default:
                if (value instanceof String && type.startsWith("com.")) {
                    return JSON.parseObject((String) value, Map.class);
                }
                return value;
        }
    }
}
