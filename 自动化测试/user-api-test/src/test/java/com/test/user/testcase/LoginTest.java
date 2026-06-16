package com.test.user.testcase;

import com.test.user.base.BaseTest;
import com.test.user.utils.RandomDataUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("用户注册登录模块")
@Feature("登录接口")
public class LoginTest extends BaseTest {

    @Test(priority = 1, description = "登录成功并获取 token")
    @Story("正常登录")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginSuccess() {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", password
        );

        Response response = Allure.step("使用正确用户名和密码登录", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Allure.step("校验登录成功并保存 token", () -> {
            Assert.assertEquals(response.jsonPath().getInt("code"), 0);

            token = response.jsonPath().getString("data.token");
            Assert.assertNotNull(token);
            Assert.assertFalse(token.isBlank());

            System.out.println("登录 token：" + token);
        });
    }

    @Test(priority = 2, description = "密码错误登录失败")
    @Story("登录异常")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginWrongPassword() {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", wrongPassword
        );

        Response response = Allure.step("使用错误密码登录", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40004);
        Assert.assertTrue(response.jsonPath().getString("message").contains("密码错误"));
    }

    @Test(priority = 3, description = "用户不存在登录失败")
    @Story("登录异常")
    @Severity(SeverityLevel.NORMAL)
    public void testLoginUserNotExist() {
        Map<String, Object> body = Map.of(
                "username", RandomDataUtil.randomUsername("not_exist_"),
                "password", password
        );

        Response response = Allure.step("使用不存在的用户登录", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40003);
        Assert.assertTrue(response.jsonPath().getString("message").contains("用户不存在"));
    }
}