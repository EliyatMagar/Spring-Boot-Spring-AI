package com.eliyat.spring_agents_ai_tools.aitools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CurrencyExchangeTool {

    private final RestClient restClient;

    public CurrencyExchangeTool(RestClient.Builder builder){
        this.restClient = builder
                .baseUrl("https://api.frankfurter.dev")
                .build();
    }

    @Tool(description = "Gets the latest exchange rate " + "between two currencies.")
    public String getExchangeRate(
            @ToolParam(description = "Source currency code, " +"from example USD")
            String from,
            @ToolParam(description = "Target currency code," + "from example NPR")
            String to){
        System.out.println("Currency Exchange tool called");

        return restClient.get()
                .uri("/v2/rate/{from}/{to}", from, to)
                .retrieve()
                .body(String.class);
    }

}
