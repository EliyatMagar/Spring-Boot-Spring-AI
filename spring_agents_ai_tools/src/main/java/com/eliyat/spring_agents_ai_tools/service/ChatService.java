package com.eliyat.spring_agents_ai_tools.service;

import com.eliyat.spring_agents_ai_tools.aitools.CalclulatorTool;
import com.eliyat.spring_agents_ai_tools.aitools.CurrencyExchangeTool;
import com.eliyat.spring_agents_ai_tools.aitools.WeatherTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private  CalclulatorTool calclulatorTool;
    private  WeatherTool weatherTool;
    private CurrencyExchangeTool currencyExchangeTool;

    private final List<Message> history = new ArrayList<>();

    public ChatService(ChatClient.Builder builder,
                       CalclulatorTool calclulatorTool,
                       WeatherTool weatherTool,
                       CurrencyExchangeTool currencyExchangeTool){
        this.chatClient=builder.build();
        this.calclulatorTool = calclulatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyExchangeTool;
    }

    private static final String SYSTEM_PROMPT = """
            You are a helpful AI assistant with access to external tools.
            
            Follow the rules:
            1. For arithmetic calculations, ALWAYS use the calculator tool.
            2. Always use calculator tool for even trivial calculation.
            3. For current weather, ALWAYS use the currentWeather tool.
            4. For currency conversation or exchange rates, ALWAYS use the convertCurrency tool.
            5. You may call multiple tools when solving a multi-step request.
            6. After receiving tool results, explain the answer naturally.
            7. Never invent current weather or exchange-rate information.
            """;

    public String chat(String message){

        //User role
        history.add(new UserMessage(message));

        //System + Conversation history
        String response = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .tools(calclulatorTool, weatherTool, currencyExchangeTool)
                .call()
                .content();

        //Assistant role
        history.add(new AssistantMessage(response));

        return response;

    }
}
