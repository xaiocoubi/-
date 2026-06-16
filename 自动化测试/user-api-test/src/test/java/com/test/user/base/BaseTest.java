package com.test.user.base;

import com.test.user.utils.JdbcUtil;
import com.test.user.utils.RandomDataUtil;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class BaseTest {

    protected static String baseUrl;

    protected static String username;
    protected static String password;
    protected static String newPassword;
    protected static String wrongPassword;
    protected static String phone;
    protected static String email;
    protected static String token;

    @BeforeSuite
    public void initSuite() {
        loadConfig();

        username = RandomDataUtil.randomUsername();
        password = "123456";
        newPassword = "654321";
        wrongPassword = "111111";
        phone = RandomDataUtil.randomPhone();
        email = RandomDataUtil.randomEmail(username);

        RestAssured.baseURI = baseUrl;

        System.out.println("本轮测试用户：" + username);
    }

    @AfterSuite(alwaysRun = true)
    public void cleanTestData() {
        if (username != null && !username.isBlank()) {
            JdbcUtil.deleteUserByUsername(username);
            System.out.println("已清理测试用户：" + username);
        }
    }

    protected RequestSpecification jsonRequest() {
        return RestAssured
                .given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    private void loadConfig() {
        Properties properties = new Properties();

        try (InputStream inputStream = BaseTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                throw new RuntimeException("未找到 config.properties 配置文件");
            }

            properties.load(inputStream);
            baseUrl = properties.getProperty("base.url");

            if (baseUrl == null || baseUrl.isBlank()) {
                throw new RuntimeException("base.url 配置不能为空");
            }

        } catch (IOException e) {
            throw new RuntimeException("读取 config.properties 失败", e);
        }
    }
}