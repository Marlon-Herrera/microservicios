package com.example.products;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductsIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;

    @Test
    void createAndGet(){
        Map<String,Object> body = Map.of("nombre","Mouse","precio", 50);
        ResponseEntity<Map> created = rest.postForEntity("http://localhost:"+port+"/products", body, Map.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String id = (String)((Map)created.getBody().get("data")).get("id");
        ResponseEntity<Map> got = rest.getForEntity("http://localhost:"+port+"/products/"+id, Map.class);
        assertThat(got.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
