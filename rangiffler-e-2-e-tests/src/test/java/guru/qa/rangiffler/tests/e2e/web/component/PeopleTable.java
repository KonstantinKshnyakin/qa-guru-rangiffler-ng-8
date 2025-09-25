package guru.qa.rangiffler.tests.e2e.web.component;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import guru.qa.rangiffler.tests.e2e.testdata.TestUser;

import java.util.Collection;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static guru.qa.rangiffler.tests.e2e.web.condition.PeopleCollectionCondition.containsExactlyPeople;
import static guru.qa.rangiffler.tests.e2e.web.condition.PeopleCollectionCondition.containsPeople;

public class PeopleTable extends BaseComponent<PeopleTable> {

    public PeopleTable(SelenideElement self) {
        super(self);
    }

    public ElementsCollection getAllRows() {
        return $$x("//tbody/tr");
    }

    public SelenideElement getRowByUsername(String username) {
        ElementsCollection allRows = getAllRows();
        SelenideElement table = $x("//table");
        table.shouldBe(Condition.visible);
        return allRows.find(text(username));
    }

    public PeopleTable usersShouldBeContainsExactInTable(Collection<TestUser> expectedUsers) {
        getAllRows().should(containsExactlyPeople(expectedUsers));
        return this;
    }

    public PeopleTable usersShouldBeContainsInTable(Collection<TestUser> expectedUsers) {
        getAllRows().should(containsPeople(expectedUsers));
        return this;
    }

    public PeopleTable addFriend(String username) {
        SelenideElement user = getRowByUsername(username);
        user.$x(".//button[text() = 'Add']").click();
        return this;
    }

    public PeopleTable acceptInvitation(String username) {
        SelenideElement user = getRowByUsername(username);
        user.$x(".//button[text() = 'Accept']").click();
        return this;
    }

    public PeopleTable rejectInvitation(String username) {
        SelenideElement user = getRowByUsername(username);
        user.$x(".//button[text() = 'Decline']").click();
        return this;
    }

    public PeopleTable deleteFriend(String username) {
        SelenideElement user = getRowByUsername(username);
        user.$x(".//button[text() = 'Remove']").click();
        return this;
    }
}
