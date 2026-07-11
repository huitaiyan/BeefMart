package com.yuanhaoran.config;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Controller 测试基类：使用 @SpringBootTest 加载完整上下文（含 H2 数据源），避免 @WebMvcTest 导致 Mapper 缺少 SqlSessionFactory。
 * 子类使用 @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK) 并继承本类即可。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public abstract class ControllerTestBase {
}
