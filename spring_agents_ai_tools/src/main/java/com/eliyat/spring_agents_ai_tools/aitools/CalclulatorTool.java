package com.eliyat.spring_agents_ai_tools.aitools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;


@Component
public class CalclulatorTool {

    @Tool(description = """
            Perform arthimetic calculateion.
            Supported operations: add, subtract, multiply, divide, power ,mod
            """)
    public double calculate(
            @ToolParam(description = "Operation: add, subtract, multiply, divide , power, mod")
            String operation,
            @ToolParam(description = "First number")
            double a,
            @ToolParam(description = "Second number")
            double b){
        System.out.println("Calculator tool called");

        if(operation.equals("add")){
            return  a+b;
        }
        else if(operation.equals("subtract")){
            return a-b;
        }
        else if(operation.equals("divide")){
            if(b == 0){
                throw new IllegalArgumentException("Cannot divide bu 0");
            }
            return a/b;
        }

        else if(operation.equals("multiply")){
            return a*b;
        }

        else if(operation.equals("mod")){
            if(b==0) {
                throw new IllegalArgumentException(("Cannot calculate by mode 0"));
            }
        }

        else if(operation.equals("power")){
            return Math.pow(a,b);
        }
        else {
            throw new IllegalArgumentException("Unsupported operation " + operation);
        }

        return 0;
    }
}
