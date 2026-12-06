package com.kartops.order.client;

import com.kartops.order.exception.ProductNotFoundException;
import com.kartops.order.exception.ProductServiceDownException;
import com.kartops.order.model.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

    private final RestClient restClient;
    private final String productServiceUrl;

    public ProductClient(
            RestClient.Builder restClientBuilder,
            @Value("${product.service.url}") String productServiceUrl) {

        this.restClient = restClientBuilder.build();
        this.productServiceUrl = productServiceUrl;
    }

    public ProductResponse getProductById(int productId) {

        try{
            return restClient.get()
                    .uri(productServiceUrl + "/products/{id}", productId)
                    .retrieve()
                    .body(ProductResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException("Product Id: "+productId+" not found");
        } catch (ResourceAccessException ex) {
            throw new ProductServiceDownException(" Unable to connect to Product Service");
        }
    }
}