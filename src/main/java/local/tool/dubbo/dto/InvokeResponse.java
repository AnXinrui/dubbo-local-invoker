package local.tool.dubbo.dto;

/**
 * @description: 泛化调用响应
 * @author: xinrui.an
 * @date: 2026-03-10
 */
public class InvokeResponse {

    private boolean success;
    private Object data;
    private String error;

    public static InvokeResponse ok(Object data) {
        InvokeResponse r = new InvokeResponse();
        r.setSuccess(true);
        r.setData(data);
        return r;
    }

    public static InvokeResponse fail(String error) {
        InvokeResponse r = new InvokeResponse();
        r.setSuccess(false);
        r.setError(error);
        return r;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
