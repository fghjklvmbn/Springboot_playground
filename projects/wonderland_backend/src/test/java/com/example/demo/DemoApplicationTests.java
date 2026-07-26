package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.oracle.bmc.objectstorage.ObjectStorage;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:wonderland;MODE=MySQL;NON_KEYWORDS=USER",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.hibernate.ddl-auto=none",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"oci.namespace=test-namespace",
		"oci.bucket=test-bucket"
})
class DemoApplicationTests {

	@MockBean
	private ObjectStorage objectStorage;

	@Test
	void contextLoads() {
	}

}
