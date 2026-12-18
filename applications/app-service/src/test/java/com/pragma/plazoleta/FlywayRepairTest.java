package com.pragma.plazoleta;
import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none"
})
class FlywayRepairTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void repairFlyway() {
        Flyway.configure()
                .dataSource(dataSource)
                .load()
                .repair();
    }
}