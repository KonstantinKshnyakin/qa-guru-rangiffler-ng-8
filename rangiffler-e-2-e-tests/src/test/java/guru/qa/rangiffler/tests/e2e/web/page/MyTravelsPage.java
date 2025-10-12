package guru.qa.rangiffler.tests.e2e.web.page;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.tests.e2e.web.component.AddNewPhotoForm;
import guru.qa.rangiffler.tests.e2e.web.component.Header;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;

import javax.annotation.Nonnull;
import java.awt.image.BufferedImage;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class MyTravelsPage extends BasePage<MyTravelsPage> {

  protected final Header header = new Header();
  private final SelenideElement descriptionInput = $("#description");
  private final SelenideElement likeButton = $x("//button[@aria-label=\"like\"]");
  private final SelenideElement withFriendsButton = $x("//button[text()='With friends']");
  private final SelenideElement likeAlert = $x("//div[text()='Post was succesfully liked']");
  private final SelenideElement addPhotoButton = $x("//button[text()='Add photo']");
  private final SelenideElement saveButton = $x("//button[text()='Save']");
  private final SelenideElement deletePostAlert = $x("//div[text()='Post deleted']");
  private final SelenideElement deletePhotoButton = $x("//button[text()='Delete']");
  private final SelenideElement imageRequiredError = $x("//div[text()='Please upload an image']");
  private final AddNewPhotoForm addNewPhotoForm = new AddNewPhotoForm($x("//form[contains(@class, 'MuiGrid-root')]"));
  private final SelenideElement worldMap = $x("//figure[contains(@class, 'worldmap__figure-container')]");
  private final SelenideElement likeCount = $x("//button[@aria-label='like']/preceding-sibling::p");

  public static MyTravelsPage open() {
    Allure.step("Открыть страницу путешествий", () -> {
      Selenide.open("/my-travels");
    });
    return new MyTravelsPage();
  }

  @Step("Поставить лайк")
  public MyTravelsPage clickLikeButton() {
    likeButton.click();
    return this;
  }

  @Step("Установить description")
  public MyTravelsPage setDescription(String value) {
    descriptionInput.setValue(value);
    return this;
  }

  @Step("Проверить текст удаления фотокарточки")
  public MyTravelsPage shouldDeletePostAlert(String value) {
    deletePostAlert.shouldHave(text(value));
    return this;
  }

  @Step("Нажать на кнопку удаления фотокарточки")
  public MyTravelsPage clickDeleteCardButton() {
    deletePhotoButton.click();
    return this;
  }

  @Step("Проверить количество лайков")
  public MyTravelsPage checkLikeCount(String value) {
    likeCount.shouldHave(text(value));
    return this;
  }

  @Step("Проверить текст установки лайка")
  public MyTravelsPage checkLikeAlert(String value) {
    likeAlert.shouldHave(text(value));
    return this;
  }

  @Step("Нажать на фильтр С Друзьями")
  public MyTravelsPage clickWithFriendsButton() {
    withFriendsButton.click();
    return this;
  }

  @Step("Добавить фотокарточку")
  public void addPhoto(String fileName, String countryCode, String description) {
    addPhotoButton.click();
    addNewPhotoForm.addPhoto(fileName, countryCode, description);
    Selenide.refresh();
  }

  @Override
  @Step("Проверить загрузку страницы")
  public MyTravelsPage checkThatPageLoaded() {
    worldMap.shouldBe(visible);
    addPhotoButton.shouldBe(visible);
    return null;
  }

  @Nonnull
  @Step("Нажать на кнопку добавления фотокарточки")
  public MyTravelsPage clickAddPhotoButton() {
    addPhotoButton.click();
    return this;
  }

  @Nonnull
  @Step("Нажать на кнопку сохранения фотокарточки")
  public MyTravelsPage clickSavePhotoButton() {
    saveButton.click();
    return this;
  }

  @Nonnull
  @Step("Проверить текст ошибки обязательности фотокарточки")
  public MyTravelsPage checkPhotoError(String value) {
    imageRequiredError.shouldHave(text(value));
    return this;
  }

  @Step("Проверяем аватар")
  public MyTravelsPage checkWorldMapScreenshot(BufferedImage expImage) {
    BufferedImage actImage = worldMap.screenshotAsImage();
    checkScreenshot(expImage, actImage);
    return this;
  }

  @Step("Проверить загрузку страницы")
  public void checkThatHeaderPageLoaded() {
      header.getRoot().should(visible);
  }
}
