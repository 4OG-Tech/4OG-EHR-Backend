package com.health.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

@ConfigurationProperties(prefix = "com.health.auth")
@Data
public class JWTConfig {

	private JWT jwt = new JWT();

	@Data
	public class JWT {
		private String secretKey;
		private AccessToken accessToken = new AccessToken();
		private RefreshToken refreshToken = new RefreshToken();

		@Data
		public class AccessToken {
			private Integer validity;
		}

		@Data
		public class RefreshToken {
			private Integer validity;
		}
	}

}
