package nz.ac.canterbury.seng302.homehelper.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration class that sets up WebSocket messaging with STOMP.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configures the message broker for handling messages from and to clients.
     * Enables a simple broker for broadcasting messages on "/topic" destinations
     * Designates "/app" as the prefix for messages bound for methods annotated with @MessageMapping.
     *
     * @param config the registry to configure message broker options
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Registers the STOMP endpoint that clients will use to connect to this WebSocket server.
     * The endpoint is available at "/ws" and supports SockJS fallback options for browsers
     * that do not support native WebSocket.
     *
     * @param registry the registry for STOMP endpoint registration
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns(
                "https://csse-seng302-team600.canterbury.ac.nz",
                "http://localhost:*",
                "https://localhost:*"
        ).withSockJS();
    }
}
