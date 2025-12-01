package academy.util;

import static org.apache.hc.core5.io.Closer.closeQuietly;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.stream.Stream;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpClientManager implements AutoCloseable {
    private static final Logger logger = LogManager.getLogger(HttpClientManager.class);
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
        CloseableHttpResponse response = null;

        try {
            response = httpClient.execute(new HttpGet(url));
            int statusCode = response.getCode();

            if (statusCode == HttpStatus.SC_NOT_FOUND) {
                EntityUtils.consumeQuietly(response.getEntity());
                closeQuietly(response);
                throw new IllegalArgumentException("Remote file not found (404): " + url);
            }
            if (statusCode != HttpStatus.SC_OK) {
                EntityUtils.consumeQuietly(response.getEntity());
                closeQuietly(response);
                throw new IllegalArgumentException("Failed to download file. HTTP status: " + statusCode + " - " + url);
            }

            InputStream inputStream = response.getEntity().getContent();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            return createAutoClosingStream(reader, inputStream, response, url);

        } catch (IOException e) {
            closeQuietly(response);
            throw new IllegalArgumentException("Failed to download remote file: " + url + " — " + e.getMessage());
        }
    }

    private Stream<String> createAutoClosingStream(
            BufferedReader reader, InputStream inputStream, CloseableHttpResponse response, String url) {
        Stream<String> stream = Stream.generate(() -> {
                    try {
                        return reader.readLine();
                    } catch (IOException e) {
                        throw new UncheckedIOException("Error reading remote file: " + url, e);
                    }
                })
                .takeWhile(line -> line != null);

        return stream.onClose(() -> {
            try {
                reader.close();
                inputStream.close();
                EntityUtils.consumeQuietly(response.getEntity());
                response.close();
            } catch (IOException e) {
                logger.warn("Error closing HTTP resources: {}", e.getMessage());
            }
        });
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
