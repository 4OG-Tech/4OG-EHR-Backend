package com.health.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.stripe.Stripe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;

@Configuration
public class StripeConfig {

    private static final Logger log = LoggerFactory.getLogger(StripeConfig.class);

    private final String stripeKey;

    public StripeConfig(
        @Value("${stripe.secret.key.test}") String stripeTestKey,
        @Value("${stripe.secret.key.live}") String stripeLiveKey,
        Environment env
    ) {
        String activeProfile = env.getProperty("spring.profiles.active", "local").toLowerCase();

        if ("prod".equals(activeProfile)) {
            this.stripeKey = stripeLiveKey;
        } else {
            this.stripeKey = stripeTestKey;
        }

        Stripe.apiKey = this.stripeKey;

        log.info("Spring Active Profile: {}", activeProfile);
        log.info("Stripe API Key: {}", (stripeKey.startsWith("sk_live") ? "Live Key" : "Test Key"));
    }

    public String getStripeApiKey() {
        return Stripe.apiKey;
    }
}
