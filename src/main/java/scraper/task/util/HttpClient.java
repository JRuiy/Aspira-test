package scraper.task.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpHost;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.CollectionType;

public class HttpClient {
    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;

    {
        this.objectMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    public HttpClient() {
        httpClient = HttpClients.createDefault();
    }

    public HttpClient(String hostname, int port) {

        HttpHost proxy = new HttpHost(hostname, port);
        RequestConfig config = RequestConfig.custom().setProxy(proxy).build();
        this.httpClient = HttpClients.custom().setDefaultRequestConfig(config).build();
    }


    public <T> List<T> getMany(String url, Class<T> clazz) {
        HttpGet request = new HttpGet(url);
        try (CloseableHttpResponse response = httpClient.execute(request)){
            InputStream content = response.getEntity().getContent();
            CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, clazz);
            return objectMapper.readValue(content, collectionType);
        } catch (IOException e) {
            throw new RuntimeException("Can't fetch info from URL: " + url, e);
        }
    }

    public <T> T getOne(String url, Class<T> clazz) {

        HttpGet request = new HttpGet(url);

        try (CloseableHttpResponse response = httpClient.execute(request)){
            return  objectMapper.readValue(response.getEntity().getContent(), clazz);
        } catch (IOException e) {
            throw new RuntimeException("Can't fetch info from URL: " + url, e);
        }
    }
}
