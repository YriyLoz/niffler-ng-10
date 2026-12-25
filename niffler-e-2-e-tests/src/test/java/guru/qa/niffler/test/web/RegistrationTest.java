package guru.qa.niffler.test.web;

import com.codeborne.selenide.Selenide;
import com.github.tomakehurst.wiremock.common.Strings;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.page.RegisterPage;
import org.junit.jupiter.api.Test;

public class RegistrationTest {
    private static final String PASSWORD = "password";
    private static final Config CFG = Config.getInstance();
    private static final String USERNAME = "duck";

    @Test
    public void shouldRegisterNewUser() {
        String username = USERNAME + Strings.randomAlphabetic(5);
        Selenide.open(CFG.registrationUrl(), RegisterPage.class)
                .registrationUser(username, PASSWORD)
                .checkThatPageLoaded();
    }

    @Test
    void shouldNotRegisterUserWithExistingUsername() {
        Selenide.open(CFG.registrationUrl(), RegisterPage.class)
                .registrationUserNegative(USERNAME, PASSWORD, PASSWORD)
                .assertError("Username `duck` already exists");
    }

    @Test
    void shouldShowErrorIfPasswordAndConfirmPasswordAreNotEqual() {
        Selenide.open(CFG.registrationUrl(), RegisterPage.class)
                .registrationUserNegative(USERNAME, PASSWORD, PASSWORD + "WRONG")
                .assertError("Passwords should be equal");
    }


}
