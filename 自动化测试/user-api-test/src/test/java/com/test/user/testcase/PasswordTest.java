package com.test.user.testcase;

import com.test.user.base.BaseTest;
import com.test.user.utils.JdbcUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("用户注册登录模块")
@Feature("修改密码接口")
public class PasswordTest extends BaseTest {

    @Test(priority = 1, description = "修改密码成功后旧密码失效，新密码生效")
    @Story("修改密码")
    @Severity(SeverityLevel.CRITICAL)
    public void testUpdatePasswordAndLoginAgain() {
        Assert.assertNotNull(token, "token 为空，请确认 LoginTest 是否执行成功");

        updatePasswordSuccess();
        checkOldPasswordLoginFailed();
        checkNewPasswordLoginSuccess();
        checkPasswordUpdatedInDatabase();
    }

    @Step("修改密码成功")
    private void updatePasswordSuccess() {
        Map<String, Object> body = Map.of(
                "oldPassword", password,
                "newPassword", newPassword
        );

        Response response = jsonRequest()
                .header("Authorization", "Bearer " + token)
                .body(body)
                .when()
                .put("/api/user/password")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assert.assertEquals(response.jsonPath().getInt("code"), 0);
    }

    @Step("使用旧密码登录，预期失败")
    private void checkOldPasswordLoginFailed() {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", password
        );

        Response response = jsonRequest()
                .body(body)
                .when()
                .post("/api/user/login")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assert.assertEquals(response.jsonPath().getInt("code"), 40004);
        Assert.assertTrue(response.jsonPath().getString("message").contains("密码错误"));
    }

    @Step("使用新密码登录，预期成功")
    private void checkNewPasswordLoginSuccess() {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", newPassword
        );

        Response response = jsonRequest()
                .body(body)
                .when()
                .post("/api/user/login")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Assert.assertEquals(response.jsonPath().getInt("code"), 0);

        String newToken = response.jsonPath().getString("data.token");
        Assert.assertNotNull(newToken);
        Assert.assertFalse(newToken.isBlank());
    }

    @Step("通过 JDBC 校验数据库中的密码已更新")
    private void checkPasswordUpdatedInDatabase() {
        String dbPassword = JdbcUtil.findPasswordByUsername(username);
        Assert.assertEquals(dbPassword, newPassword);
    }
}