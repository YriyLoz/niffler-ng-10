package guru.qa.niffler.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
public class MainPage {
  private final ElementsCollection tableRows = $$("#spendings tr");
  private final SelenideElement statistics = $("#stat");
  private final SelenideElement spendings = $("#spendings");

  @Step("Check that main page is loaded")
  public MainPage checkThatPageLoaded() {
    statistics.shouldBe(visible).shouldHave(text("Statistics"));
    spendings.shouldBe(visible).shouldHave(text("History of Spendings"));
    return this;
  }

  public EditSpendingPage editSpending(String description) {
    tableRows.find(text(description)).$$("td").get(5).click();
    return new EditSpendingPage();
  }

  public MainPage checkThatTableContains(String description) {
    tableRows.find(text(description)).should(visible);
    return this;
  }
}
