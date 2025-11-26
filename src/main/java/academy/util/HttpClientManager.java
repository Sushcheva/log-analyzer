package academy.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class HttpClientManager implements AutoCloseable {
    private static final LoggerWrapper logger = LoggerWrapper.getLogger(HttpClientManager.class);
    private final CloseableHttpClient httpClient;

    public HttpClientManager() {
        this.httpClient = HttpClients.createDefault();
    }

    public void validateRemoteFile(String url) {
        HttpGet request = new HttpGet(url);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            EntityUtils.consume(response.getEntity());

            if (statusCode == HttpStatus.SC_NOT_FOUND) {
                throw new IllegalArgumentException("Remote file not found (404): " + url);
            }
            if (statusCode != HttpStatus.SC_OK) {
                throw new IllegalArgumentException("Remote file unavailable. HTTP status: " + statusCode + " - " + url);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot access remote file: " + url + " — " + e.getMessage());
        }
    }

    public Stream<String> downloadFileAsStream(String url) {
        List<String> lines = new ArrayList<>();

        try (CloseableHttpResponse response = httpClient.execute(new HttpGet(url))) {
            int statusCode = response.getCode();

            if (statusCode == HttpStatus.SC_NOT_FOUND) {
                EntityUtils.consume(response.getEntity());
                throw new IllegalArgumentException("Remote file not found (404): " + url);
            }
            if (statusCode != HttpStatus.SC_OK) {
                EntityUtils.consume(response.getEntity());
                throw new IllegalArgumentException("Failed to download file. HTTP status: " + statusCode + " - " + url);
            }

            // Читаем все строки в память и закрываем ресурсы автоматически
            try (InputStream inputStream = response.getEntity().getContent();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to download remote file: " + url + " — " + e.getMessage());
        }

        return lines.stream();
    }

    @Override
    public void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            logger.warn("Error closing HTTP client: {}", e.getMessage());
        }
    }
}
