package guru.qa.rangiffler.tests.e2e.web.component;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.tests.e2e.testdata.TestCountry;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;
import org.openqa.selenium.By;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class UserCard extends BaseComponent<UserCard> {

    private final ElementsCollection attributeCells = root.$$x(".//td");
    private final SelenideElement avatar = root.$x(".//th//img");

  public UserCard(SelenideElement self) {
    super(self);
  }

  public byte[] getAvatar() {
    return Objects.requireNonNull(avatar.getAttribute("src")).getBytes(StandardCharsets.UTF_8);
  }

  public String getUsername() {
    return attributeCells.get(0).getText();
  }

  public String getFirstname() {
    return attributeCells.get(1).getText();
  }

  public String getLastName() {
    return attributeCells.get(2).getText();
  }

  public TestCountry getCountry() {
    return new TestCountry(
        null,
        attributeCells.get(3).getText(),
        attributeCells.get(3).findElement(By.xpath("img")).getAttribute("src").getBytes(StandardCharsets.UTF_8)
    );
  }

  public TestUser toTestUser() {
      return new TestUser()
          .setUsername(getUsername())
          .setFirstname(getFirstname())
          .setLastname(getLastName())
          .setCountry(getCountry())
          .setAvatar(getAvatar());
  }
}
