package tests;

import core.BaseTest;
import io.qameta.allure.*;
import org.testng.annotations.Test;

@Epic("Busca")
@Feature("Busca no blog")
public class HomeTest extends BaseTest {

    @Test
    @Story("Usuário busca por termo existente")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Valida que a busca por 'consignado' retorna resultados")
    public void shoulSearchForATerm()  {
        String termo = "consignado";
        homePage.visit();
        homePage.clickOnSearch();
        homePage.fillField(termo);
        Allure.addAttachment("Termo pesquisado", "text/plain", termo);
        searchResultPage.assertSearchOutcomeFor(termo);
    }

    @Test
    @Story("Usuário busca por termo inexistente")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Valida que a busca por 'aaaa' não retorna resultados")
    public void shoulSearchForAnInvalidTerm()  {
        String termo = "aaaa";
        homePage.visit();
        homePage.clickOnSearch();
        homePage.fillField(termo);
        Allure.addAttachment("Termo pesquisado", "text/plain", termo);
        searchResultPage.assertSearchOutcomeFor("aaaa");
    }
}
