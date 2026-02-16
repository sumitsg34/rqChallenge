package com.reliaquest.api.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.config.ApiServiceConfigurations;
import com.reliaquest.api.exception.DataValidationException;
import com.reliaquest.api.model.BaseEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.Response;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MockEmployeeServiceClient {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ApiServiceConfigurations apiServiceConfigurations;

    private String employeeMockServiceUrl;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        employeeMockServiceUrl = apiServiceConfigurations.getApiUrl() + "/employee";
    }


    public List<Employee> getAllEmployees() {
        return exchange(employeeMockServiceUrl,
                HttpMethod.GET, null, new ParameterizedTypeReference<Response<List<Employee>>>() {}).data();
    }

    public Employee getEmployeeById(String id) {
        return exchange(employeeMockServiceUrl + "/" + id,
                HttpMethod.GET, null, new ParameterizedTypeReference<Response<Employee>>() {}).data();
    }

    public Employee createEmployee(BaseEmployee employee) {
        return exchange(employeeMockServiceUrl,
                HttpMethod.POST, employee, new ParameterizedTypeReference<Response<Employee>>() {}).data();
    }

    public Boolean deleteEmployeeById(String name) {
        return exchange(employeeMockServiceUrl,
                HttpMethod.DELETE, Map.of("name", name),
                new ParameterizedTypeReference<Response<Boolean>>() {}).data();
    }

    private <RequestBody, ResponseType> ResponseType exchange(String url, HttpMethod method, RequestBody requestBody, ParameterizedTypeReference<ResponseType> responseType) {

        try {
            log.info("Making REST Call for URL: {}, HttpMethod: {}", url, method);

            if(log.isDebugEnabled()) {
                log.debug("Making REST Call for URL: {}, HttpMethod: {}, RequestBody: {}",
                        url, method, requestBody == null ? null : objectMapper.writeValueAsString(requestBody));
            }

            return restTemplate.exchange(url, method,
                            requestBody == null ? null : new HttpEntity<>(requestBody),
                            responseType).getBody();

        } catch (JsonProcessingException jsonPRocessingException) {
            log.error("Failed to parse response for URL: {}, HttpMethod: {}", url, method, jsonPRocessingException);
            throw new DataValidationException("Invalid request body");
        } catch (HttpClientErrorException clientErrorException) {
            log.error("REST Call failed for URL: {}, HttpMethod: {}, Error response: {}",
                    url, method, clientErrorException.getResponseBodyAsString(), clientErrorException);
            throw clientErrorException;
        } catch (Exception exception) {
            log.error("REST Call failed for URL: {}, HttpMethod: {} ", url, method, exception);
           throw exception;
        }

    }

}
