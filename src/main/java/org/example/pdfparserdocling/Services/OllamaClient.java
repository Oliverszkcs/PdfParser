package org.example.pdfparserdocling.Services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class OllamaClient {

    private static final Logger logger = LoggerFactory.getLogger(OllamaClient.class);

    private final WebClient webClient;

    @Value("${ollama.mock}")
    private boolean mock;

    public OllamaClient(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("http://localhost:11434")
                .codecs(c -> c.defaultCodecs().maxInMemorySize(20 * 1024 * 1024))
                .build();
    }

    public Mono<String> generate(Map<String, Object> body) {

        if (mock) {
            logger.info("🔹 OllamaClient MOCK MODE enabled, returning dummy OCR HTML");
            String mockHtml = """
                <html><body>
                    <p>MOCK OCR TEXT</p>
                    <table>
                        <tr><td>1</td><td>Description</td><td>2026-01-10</td><td>100</td><td>27%</td><td>27</td><td>127</td></tr>
                    </table>
                </body></html>
                """;
            return Mono.just(mockHtml);
        }

        return webClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_PLAIN)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(html -> logger.info("🔹 OllamaClient received HTML response of length {}", html.length()));
    }

    public boolean isMock() {
        return mock;
    }
}
