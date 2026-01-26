package com.ecommerce.products.config;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.AnyTypePermission;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Axon Framework Configuration
 * Configures XStream to allow custom event classes
 */
@Configuration
public class AxonConfig {

    @Bean
    public XStream xStream() {
        XStream xStream = new XStream();
        
        // Allow all types (for development)
        // In production, use: xStream.allowTypes(new Class[]{...specific classes...})
        xStream.addPermission(AnyTypePermission.ANY);
        
        // Or allow specific packages (more secure):
        // xStream.allowTypesByWildcard(new String[] {
        //     "com.ecommerce.events.**",
        //     "com.ecommerce.products.**"
        // });
        
        return xStream;
    }
}
