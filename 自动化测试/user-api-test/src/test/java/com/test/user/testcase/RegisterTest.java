package com.test.user.testcase;

import com.test.user.base.BaseTest;
import com.test.user.utils.JdbcUtil;
import com.test.user.utils.RandomDataUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("用户注册登录模块")
@Feature("注册接口")
public class RegisterTest extends BaseTest {

    @Test(priority = 1, description = "注册成功")
    @Story("正常注册")
    @Severity(SeverityLevel.CRITICAL)
    public void testRegisterSuccess() {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", password,
                "phone", phone,
                "email", email
        );

        Response response = Allure.step("发送注册请求", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/register")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Allure.step("校验响应业务码和用户名", () -> {
            Assert.assertEquals(response.jsonPath().getInt("code"), 0);
            Assert.assertEquals(response.jsonPath().getString("data.username"), username);
        });

        Allure.step("通过 JDBC 校验用户已落库", () -> {
            int count = JdbcUtil.countUserByUsername(username);
            Assert.assertEquals(count, 1);
        });
    }

    @Test(priority = 2, description = "用户名重复注册")
    @Story("重复数据校验")
    @Severity(SeverityLevel.NORMAL)
    public void testRegisterDuplicateUsername() {
        int beforeCount = JdbcUtil.countUserByUsername(username);

        Map<String, Object> body = Map.of(
                "username", username,
                "password", password,
                "phone", phone,
                "email", email
        );

        Response response = Allure.step("使用已存在用户名再次注册", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/register")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Allure.step("校验返回用户名已存在", () -> {
            Assert.assertEquals(response.jsonPath().getInt("code"), 40002);
            Assert.assertTrue(response.jsonPath().getString("message").contains("用户名已存在"));
        });

        Allure.step("通过 JDBC 校验数据库未新增重复用户", () -> {
            int afterCount = JdbcUtil.countUserByUsername(username);
            Assert.assertEquals(afterCount, beforeCount);
        });
    }

    @Test(priority = 3, description = "用户名为空")
    @Story("参数校验")
    @Severity(SeverityLevel.NORMAL)
    public void testRegisterUsernameEmpty() {
        Map<String, Object> body = Map.of(
                "username", "",
                "password", password,
                "phone", RandomDataUtil.randomPhone(),
                "email", "empty_username@test.com"
        );

        Response response = Allure.step("发送用户名为空的注册请求", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/register")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40001);
        Assert.assertTrue(response.jsonPath().getString("message").contains("用户名不能为空"));
    }

    @Test(priority = 4, description = "密码为空")
    @Story("参数校验")
    @Severity(SeverityLevel.NORMAL)
    public void testRegisterPasswordEmpty() {
        Map<String, Object> body = Map.of(
                "username", RandomDataUtil.randomUsername("empty_pwd_"),
                "password", "",
                "phone", RandomDataUtil.randomPhone(),
                "email", "empty_password@test.com"
        );

        Response response = Allure.step("发送密码为空的注册请求", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/register")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40001);
        Assert.assertTrue(response.jsonPath().getString("message").contains("密码不能为空"));
    }

    @Test(priority = 5, description = "手机号格式错误")
    @Story("参数校验")
    @Severity(SeverityLevel.NORMAL)
    public void testRegisterInvalidPhone() {
        Map<String, Object> body = Map.of(
                "username", RandomDataUtil.randomUsername("invalid_phone_"),
                "password", password,
                "phone", "12345",
                "email", "invalid_phone@test.com"
        );

        Response response = Allure.step("发送手机号格式错误的注册请求", () ->
                jsonRequest()
                        .body(body)
                        .when()
                        .post("/api/user/register")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40001);
        Assert.assertTrue(response.jsonPath().getString("message").contains("手机号格式错误"));
    }
}