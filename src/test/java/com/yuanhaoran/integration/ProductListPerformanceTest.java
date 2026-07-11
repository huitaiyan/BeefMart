package com.yuanhaoran.integration;

import com.yuanhaoran.config.ControllerTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * P1: 商品列表分页查询性能压测
 * 基准测试 + 10/20/50并发 + 混合查询场景
 */
@DisplayName("P1: 商品列表分页查询性能压测")
class ProductListPerformanceTest extends ControllerTestBase {

    @Autowired private MockMvc mockMvc;

    @Test @DisplayName("基准 - 单线程10次请求")
    void baseline() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/product/page").param("page", "1").param("size", "10"))
                    .andExpect(status().isOk());
        }
        List<Long> times = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            long start = System.currentTimeMillis();
            mockMvc.perform(get("/product/page").param("page", "1").param("size", "10"))
                    .andExpect(status().isOk());
            times.add(System.currentTimeMillis() - start);
        }
        printStats("单线程基准", times);
    }

    @Test @DisplayName("10并发用户浏览商品")
    void concurrent10() throws Exception {
        runConcurrent("10并发", 10, "/product/page?page=1&size=10");
    }

    @Test @DisplayName("20并发用户浏览商品")
    void concurrent20() throws Exception {
        runConcurrent("20并发", 20, "/product/page?page=1&size=10");
    }

    @Test @DisplayName("50并发用户浏览商品")
    void concurrent50() throws Exception {
        runConcurrent("50并发", 50, "/product/page?page=1&size=10");
    }

    @Test @DisplayName("混合查询场景")
    void mixedQueries() throws Exception {
        String[] queries = {"/product/page?page=1&size=10", "/product/page?page=1&size=10&categoryId=3",
                "/product/page?page=1&size=10&sort=price&order=desc", "/product/search?keyword=牛排",
                "/product/hot?limit=5"};
        int total = 25;
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch latch = new CountDownLatch(total);
        List<Long> times = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger errors = new AtomicInteger(0);
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < total; i++) {
            final String query = queries[i % queries.length];
            executor.submit(() -> {
                try {
                    long s = System.currentTimeMillis();
                    mockMvc.perform(get(query)).andExpect(status().isOk());
                    times.add(System.currentTimeMillis() - s);
                } catch (Exception e) { errors.incrementAndGet(); }
                finally { latch.countDown(); }
            });
        }
        latch.await(30, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - startTime;
        executor.shutdown();
        printStats("混合查询(5种查询x5)", times);
        System.out.printf("  总耗时=%dms 错误=%d 吞吐=%.1f req/s%n", elapsed, errors.get(), (double)total/(elapsed/1000.0));
    }

    private void runConcurrent(String label, int n, String url) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(n, 16));
        CountDownLatch latch = new CountDownLatch(n);
        List<Long> times = Collections.synchronizedList(new ArrayList<>());
        long start = System.currentTimeMillis();
        for (int i = 0; i < n; i++) {
            executor.submit(() -> {
                try {
                    long s = System.currentTimeMillis();
                    mockMvc.perform(get(url)).andExpect(status().isOk());
                    times.add(System.currentTimeMillis() - s);
                } catch (Exception e) {} finally { latch.countDown(); }
            });
        }
        latch.await(30, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - start;
        executor.shutdown();
        printStats(label, times);
        System.out.printf("  总耗时=%dms 吞吐=%.1f req/s%n", elapsed, (double)n/(elapsed/1000.0));
    }

    private void printStats(String label, List<Long> t) {
        if (t.isEmpty()) return;
        Collections.sort(t);
        double avg = t.stream().mapToLong(Long::longValue).average().orElse(0);
        System.out.printf("  [%s] n=%d avg=%.1fms min=%dms max=%dms p50=%dms p95=%dms%n",
                label, t.size(), avg, t.get(0), t.get(t.size()-1),
                t.get((int)(t.size()*0.5)), t.get((int)(t.size()*0.95)));
    }
}