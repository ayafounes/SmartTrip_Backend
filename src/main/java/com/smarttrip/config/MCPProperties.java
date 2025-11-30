package com.smarttrip.config;





import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "mcp")
public class MCPProperties {
    private Server server = new Server();
    private Tools tools = new Tools();

    @Data
    public static class Server {
        private String name;
        private String version;
        private String description;
        private boolean enabled = true;
    }

    @Data
    public static class Tools {
        private List<String> enabled;
    }
}