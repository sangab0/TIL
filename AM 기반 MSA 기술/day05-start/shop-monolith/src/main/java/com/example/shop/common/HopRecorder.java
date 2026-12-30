package com.example.shop.common;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// 시연용. 다른 서비스를 부를 때마다 응답 헤더 X-Hop 에 한 줄씩 적는다. 프론트가 이것으로 서비스끼리 오간 길을 그린다
// 한 줄 = 깊이|부른 쪽|불린 쪽|메서드|경로|상태|걸린 시간(ms)
// 불린 쪽이 또 다른 서비스를 불렀으면, 그 응답에 실려 온 X-Hop 을 깊이를 하나 늘려 뒤에 붙인다
@Component
public class HopRecorder implements ClientHttpRequestInterceptor {

    public static final String HEADER = "X-Hop";

    private final String me;

    public HopRecorder(@Value("${spring.application.name}") String me) {
        this.me = me;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        long start = System.currentTimeMillis();
        ClientHttpResponse response = execution.execute(request, body);
        HttpServletResponse current = currentResponse();
        if (current != null && !current.isCommitted()) {
            current.addHeader(HEADER, String.join("|", "0", me, request.getURI().getHost(),
                    request.getMethod().name(), request.getURI().getPath(),
                    String.valueOf(response.getStatusCode().value()),
                    String.valueOf(System.currentTimeMillis() - start)));
            for (String values : response.getHeaders().getOrEmpty(HEADER)) {
                for (String hop : values.split(",")) {
                    String[] f = hop.trim().split("\\|", 2);
                    current.addHeader(HEADER, (Integer.parseInt(f[0]) + 1) + "|" + f[1]);
                }
            }
        }
        return response;
    }

    // 지금 처리 중인 요청의 응답. 요청을 받는 스레드 밖에서 부르면 없다
    private HttpServletResponse currentResponse() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getResponse();
        }
        return null;
    }
}
