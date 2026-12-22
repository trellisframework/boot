package net.trellisframework.http.exception;

import net.trellisframework.core.message.Error;
import net.trellisframework.core.message.MessageHandler;
import okhttp3.Protocol;
import okhttp3.internal.http.RealResponseBody;
import okio.Buffer;
import okio.ByteString;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import retrofit2.Response;
import tools.jackson.databind.json.JsonMapper;

import java.io.Serializable;
import java.util.Map;
import java.util.Optional;

public class HttpException extends retrofit2.HttpException {

    private final HttpErrorMessage errorMessage;

    public HttpException(MessageHandler message, HttpStatus httpStatus) {
        this(written(httpStatus, message.getMessage(), message.getCode()));
    }

    public HttpException(String message, HttpStatus httpStatus) {
        this(new HttpErrorMessage(Optional.ofNullable(httpStatus).orElse(HttpStatus.INTERNAL_SERVER_ERROR), message));
    }

    public HttpException(Error error, HttpStatus httpStatus) {
        this(written(httpStatus, error.getMessage(), error.getCode()));
    }

    public HttpException(String message, Integer status, HttpStatus httpStatus) {
        this(new HttpErrorMessage(Optional.ofNullable(httpStatus).orElse(HttpStatus.INTERNAL_SERVER_ERROR), message, status));
    }

    public HttpException(HttpErrorMessage error) {
        super(
                Response.error(
                        new RealResponseBody(MediaType.APPLICATION_JSON_VALUE,
                                Optional.ofNullable(error).map(HttpErrorMessage::getError).orElse(StringUtils.EMPTY).length(),
                                new Buffer()),
                        new okhttp3.Response.Builder()
                                .body(RealResponseBody.create(okhttp3.MediaType.get(MediaType.APPLICATION_JSON_VALUE), ByteString.EMPTY))
                                .protocol(Protocol.HTTP_1_1)
                                .request((new okhttp3.Request.Builder()).url("http://localhost/").build())
                                .code(Optional.ofNullable(error).map(HttpErrorMessage::getHttpStatus).orElse(HttpStatus.INTERNAL_SERVER_ERROR).value())
                                .message(Optional.ofNullable(error).map(HttpErrorMessage::getError).orElse(StringUtils.EMPTY))
                                .build()));
        this.errorMessage = error;
    }

    private static HttpErrorMessage written(HttpStatus httpStatus, String message, Integer code) {
        HttpErrorMessage result = new HttpErrorMessage(Optional.ofNullable(httpStatus).orElse(HttpStatus.INTERNAL_SERVER_ERROR), message, code);
        result.setError(Optional.ofNullable(message).orElse(StringUtils.EMPTY));
        return result;
    }

    public void setPath(String path) {
        if (errorMessage != null)
            errorMessage.setPath(path);
    }

    public HttpErrorMessage getErrorMessage() {
        return errorMessage;
    }

    @Override
    public String getMessage() {
        return getErrorMessage().getError();
    }

    public HttpStatus getHttpStatus() {
        return ObjectUtils.isNotEmpty(errorMessage) && ObjectUtils.isNotEmpty(errorMessage.getHttpStatus()) ? errorMessage.getHttpStatus() : HttpStatus.NOT_IMPLEMENTED;
    }

    public Map<String, Serializable> body() {
        return errorMessage.body();
    }

    @Override
    public String toString() {
        return toString(errorMessage);
    }

    protected String toString(Object value) {
        try {
            return JsonMapper.builder().build().writeValueAsString(value);
        } catch (Exception e) {
            return "";
        }
    }
}
