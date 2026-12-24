package guru.qa.niffler.test.web;

import com.codeborne.selenide.Selenide;
import com.github.tomakehurst.wiremock.common.Strings;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.page.LoginPage;
import guru.qa.niffler.page.RegistrationPage;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.visible;

public class RegistrationTest {
    private static final String PASSWORD = "password";
    private static final Config CFG = Config.getInstance();
    private static final String USERNAME = "duck";

    @Test
    public void shouldRegisterNewUser() {
        String username = USERNAME + Strings.randomAlphabetic(5);
        Selenide.open(CFG.registrationUrl(), RegistrationPage.class)
                .registrationUser(username, PASSWORD)
                .getMainElement()
                .shouldBe(visible);
    }

    @Test
    void shouldNotRegisterUserWithExistingUsername() {
        Selenide.open(CFG.registrationUrl(), RegistrationPage.class)
                .registrationUserNegative(USERNAME, PASSWORD, PASSWORD)
                .assertError("Username `duck` already exists");
    }

    @Test
    void shouldShowErrorIfPasswordAndConfirmPasswordAreNotEqual() {
        Selenide.open(CFG.registrationUrl(), RegistrationPage.class)
                .registrationUserNegative(USERNAME, PASSWORD, PASSWORD + "WRONG")
                .assertError("Passwords should be equal");
    }

    @Test
    void mainPageShouldBeDisplayedAfterSuccessLogin() {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login(USERNAME, "12345")
                .getMainElement()
                .shouldBe(visible);
    }

    @Test
    void userShouldStayOnLoginPageAfterLoginWithBadCredentials() {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .loginNegative(USERNAME, "12345333")
                .assertErrorMessage("Bad credentials");
    }
}
