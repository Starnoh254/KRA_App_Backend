package com.starnoh.kraAppBackend;

import com.starnoh.kraAppBackend.config.KraConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {"CONSUMER_KEY=synthetic-env-key", "CONSUMER_SECRET=synthetic-env-secret"})
@ActiveProfiles("test")
class KraAppBackendApplicationTests {

	@Test
	void testProfileUsesOnlyDummyCredentials(@Autowired KraConfig config) {
		assertTrue("dummy".equals(config.getConsumerKey()), "Expected the test consumer key");
		assertTrue("dummy".equals(config.getConsumerSecret()), "Expected the test consumer secret");
	}

}
