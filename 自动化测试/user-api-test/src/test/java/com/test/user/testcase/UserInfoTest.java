package com.test.user.testcase;

import com.test.user.base.BaseTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("用户注册登录模块")
@Feature("查询用户信息接口")
public class UserInfoTest extends BaseTest {

    @Test(priority = 1, description = "携带有效 token 查询用户信息成功")
    @Story("正常查询用户信息")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetUserInfoSuccess() {
        Assert.assertNotNull(token, "token 为空，请确认 LoginTest 是否执行成功");

        Response response = Allure.step("携带有效 token 查询用户信息", () ->
                jsonRequest()
                        .header("Authorization", "Bearer " + token)
                        .when()
                        .get("/api/user/info")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Allure.step("校验返回的用户信息", () -> {
            Assert.assertEquals(response.jsonPath().getInt("code"), 0);
            Assert.assertEquals(response.jsonPath().getString("data.username"), username);
            Assert.assertEquals(response.jsonPath().getString("data.phone"), phone);
            Assert.assertEquals(response.jsonPath().getString("data.email"), email);
        });
    }

    @Test(priority = 2, description = "缺少 token 查询用户信息失败")
    @Story("鉴权异常")
    @Severity(SeverityLevel.NORMAL)
    public void testGetUserInfoMissingToken() {
        Response response = Allure.step("不携带 token 查询用户信息", () ->
                jsonRequest()
                        .when()
                        .get("/api/user/info")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40005);
        Assert.assertTrue(response.jsonPath().getString("message").contains("token缺失或无效"));
    }

    @Test(priority = 3, description = "无效 token 查询用户信息失败")
    @Story("鉴权异常")
    @Severity(SeverityLevel.NORMAL)
    public void testGetUserInfoInvalidToken() {
        Response response = Allure.step("携带无效 token 查询用户信息", () ->
                jsonRequest()
                        .header("Authorization", "Bearer invalid_token_123456")
                        .when()
                        .get("/api/user/info")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response()
        );

        Assert.assertEquals(response.jsonPath().getInt("code"), 40005);
        Assert.assertTrue(response.jsonPath().getString("message").contains("token缺失或无效"));
    }
}