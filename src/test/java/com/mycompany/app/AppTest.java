package com.mycompany.app;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test for simple App.
 */
@ExtendWith(AllureLogExtension.class)
public class AppTest  {
    @Test
    @Tag("fast")
    public void testAppConstructor() {
        App app1 = Allure.step("创建第一个 App 实例", App::new);
        App app2 = Allure.step("创建第二个 App 实例", App::new);
        Allure.step("校验两个实例的消息一致", () -> {
            System.out.println("app1.getMessage() = " + app1.getMessage());
            System.out.println("app2.getMessage() = " + app2.getMessage());
            assertEquals(app1.getMessage(), app2.getMessage());
            System.out.println("testAppConstructor 断言通过：两个实例的消息一致");
        });
    }

    @Test
    @Tag("regression")
    public void testAppMessage() {
        App app = Allure.step("创建 App 实例", App::new);
        String message = Allure.step("获取 App 消息", app::getMessage);
        Allure.step("校验消息为 Hello World!", () -> {
            System.out.println("app.getMessage() = " + message);
            assertEquals("Hello World!", message);
            System.out.println("testAppMessage 断言通过：消息为 Hello World!");
        });
    }
}
