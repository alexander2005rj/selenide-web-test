package pages;

import com.codeborne.selenide.*;
import java.time.Duration;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.CollectionCondition.*;

public class SearchResultPage {

    // Cabeçalho: "Resultados encontrados para: <span>TERMO</span>"
    private final SelenideElement heading =
            $("section.ast-archive-description h1.page-title.ast-archive-title");
    private final SelenideElement headingTerm =
            $("section.ast-archive-description h1.page-title.ast-archive-title span");

    // Caixa exibida quando não há resultados
    private final SelenideElement noResults =
            $("main.site-main section.no-results.not-found");

    // Lista de resultados (cards) + seus títulos
    private final ElementsCollection resultArticles =
            $$("main.site-main article.ast-archive-post");
    private final ElementsCollection resultTitles =
            $$("main.site-main article.ast-archive-post h2.entry-title a");

    public void assertSearchOutcomeFor(String term) {
        assertHeader(term);
        waitForEitherResultsOrNoResults(10);

        if (noResults.exists()) {
            assertNoResults();
        } else {
            assertHasResults(term);
        }
    }

    private void assertHeader(String term) {
        heading.should(exist, Duration.ofSeconds(10));
        // Checa o <span> do título para não depender do texto estático ao redor
        headingTerm.should(exist).shouldHave(textCaseInsensitive(term));
    }

    private WebElementCondition textCaseInsensitive(String text) {
        String regex = "(?i).*" + Pattern.quote(text) + ".*";
        return matchText(regex);
    }

    /** Espera até ter ao menos 1 artigo OU a seção de 'no results' aparecer. */
    private void waitForEitherResultsOrNoResults(int timeoutSeconds) {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (noResults.exists() || resultArticles.size() > 0) return;
            Selenide.sleep(200);
        }
    }

    private void assertNoResults() {
        noResults.should(exist);
        // Mensagem padrão do WP/Astra quando não há resultados
        noResults.$("p").shouldHave(matchText("(?i)Lamentamos.*nada foi encontrado"));
        // E não deve haver artigos
        resultArticles.shouldHave(size(0));
    }

    private void assertHasResults(String term) {
        // Em headless evitamos exigir 'visible' — só existência e atributos válidos
        resultArticles.shouldHave(sizeGreaterThan(0));
        resultTitles.shouldHave(sizeGreaterThan(0));

        // Pelo menos um título contém o termo (case-insensitive)
        resultTitles.findBy(textCaseInsensitive(term)).should(exist);

        // E ao menos um link parece válido
        resultTitles.first().shouldHave(attributeMatching("href", "https?://.+"));
    }
}
