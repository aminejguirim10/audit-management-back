package tn.enicarthage.auditmanagementback.service.integration;

// TI-NF-01 : Pool HikariCP, 25 requetes simultanees (pool max = 15). Responsable : Wiem
// ATTENTION : utiliser une base de TEST, jamais la base de production.

import static org.junit.jupiter.api.Assertions.*;

import com.zaxxer.hikari.HikariDataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HikariPoolIT {

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    @Test
    @DisplayName("TI-NF-01 - 25 requetes simultanees sans ConnectionTimeout ni fuite")
    void vingtCinqRequetesSimultanees() throws Exception {
        HikariDataSource hikari = (HikariDataSource) dataSource;
        assertEquals(15, hikari.getMaximumPoolSize(), "maximum-pool-size attendu = 15");

        ExecutorService pool = Executors.newFixedThreadPool(25);
        List<Future<Long>> futures = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            futures.add(pool.submit(() -> {
                long t0 = System.nanoTime();
                jdbc.queryForObject("SELECT 1", Integer.class); // lecture
                return (System.nanoTime() - t0) / 1_000_000;    // ms
            }));
        }
        long maxMs = 0;
        for (Future<Long> f : futures) {
            maxMs = Math.max(maxMs, f.get(30, TimeUnit.SECONDS)); // leve une exception si timeout
        }
        pool.shutdown();

        System.out.println("Duree max d'une requete : " + maxMs + " ms");
        Thread.sleep(500);
        assertEquals(0, hikari.getHikariPoolMXBean().getActiveConnections(),
                "Toutes les connexions doivent etre rendues au pool");
    }
}
