package hng14.stage0.nameclassifier.client;

import hng14.stage0.nameclassifier.dto.external.GenderizeResponse;
import hng14.stage0.nameclassifier.exception.UpstreamServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GenderizeClient {
    private static final Logger log = LoggerFactory.getLogger(GenderizeClient.class);

    private final RestClient restClient;

    public GenderizeClient(
            RestClient.Builder restClientBuilder,
            @Value("${genderize.base-url:https://api.genderize.io}") String baseUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public GenderizeResponse classifyName(String name) {
        try {
            GenderizeResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.queryParam("name", name).build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, clientResponse) -> {
                        throw new UpstreamServiceException("Genderize returned an invalid response");
                    })
                    .body(GenderizeResponse.class);

            if (response == null) {
                throw new UpstreamServiceException("Genderize returned an invalid response");
            }

            return response;
        } catch (RestClientException ex) {
            log.error("Genderize call failed", ex);
            throw new UpstreamServiceException("Genderize returned an invalid response");
        }
    }
}