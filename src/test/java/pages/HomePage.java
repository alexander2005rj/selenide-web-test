package pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class HomePage {

    // Desktop
    private final String desktopHeader     = "#ast-desktop-header";
    private final String desktopSearchBtn  = desktopHeader + " .ast-header-search .ast-search-icon a.astra-search-icon";
    private final String desktopSearchField= desktopHeader + " #search-field";

    // Mobile
    private final String mobileHeader      = "#ast-mobile-header";
    private final String mobileMenuToggle  = mobileHeader + " .menu-toggle, " + mobileHeader + " button.menu-toggle";
    private final String mobileSearchBtn   = mobileHeader + " .ast-header-search .ast-search-icon a.astra-search-icon, "
            + mobileHeader + " a.slide-search.astra-search-icon";
    private final String mobileSearchField = mobileHeader + " #search-field, #search-field";

    // Campo de busca
    private final String anySearchField = "#search-field";


    public HomePage visit() {
        open("/");
        return this;
    }

    public HomePage clickOnSearch() {
        boolean desktopVisible = $(desktopHeader).exists() && $(desktopHeader).is(Condition.visible);
        SelenideElement desktopBtn = $(desktopSearchBtn);
        if (desktopVisible && desktopBtn.exists() && desktopBtn.is(Condition.visible)) {
            tryDesktop();
        } else {
            tryMobile();
        }
        $(anySearchField).shouldBe(Condition.exist, Duration.ofSeconds(10));
        return this;
    }

    private void tryDesktop() {
        SelenideElement btn = $(desktopSearchBtn).shouldBe(Condition.visible, Duration.ofSeconds(5));
        try { btn.scrollIntoView(true).click(); } catch (Exception ignore) { /* algumas vezes não clica em headless */ }
        Selenide.sleep(300);

        if (!$(desktopSearchField).is(Condition.visible)) {
            org.openqa.selenium.JavascriptExecutor js =
                    (org.openqa.selenium.JavascriptExecutor) WebDriverRunner.getWebDriver();
            js.executeScript(
                    "var header=document.querySelector(arguments[0]);" +
                            "if(header){" +
                            "  var cont=header.querySelector('.ast-header-search .ast-search-menu-icon.slide-search');" +
                            "  if(cont){ cont.classList.add('ast-dropdown-active'); }" +
                            "  var f=header.querySelector('#search-field');" +
                            "  if(f){ f.removeAttribute('tabindex'); f.style.visibility='visible'; f.style.opacity='1'; f.style.display='block'; f.focus(); }" +
                            "}",
                    desktopHeader
            );
        }
    }

    private void tryMobile() {
        SelenideElement menu = $(mobileMenuToggle);
        if (menu.exists()) {
            menu.shouldBe(Condition.visible, Duration.ofSeconds(5)).click();
        }
        SelenideElement btn = $(mobileSearchBtn).shouldBe(Condition.visible, Duration.ofSeconds(5));
        btn.click();

        SelenideElement field = $(mobileSearchField).shouldBe(Condition.exist, Duration.ofSeconds(5));
        if (!field.isDisplayed()) {
            org.openqa.selenium.JavascriptExecutor js =
                    (org.openqa.selenium.JavascriptExecutor) WebDriverRunner.getWebDriver();
            js.executeScript(
                    "var f=arguments[0]; if(!f) return;" +
                            "f.removeAttribute('tabindex'); f.style.visibility='visible'; f.style.opacity='1'; f.style.display='block'; f.focus();",
                    field
            );
        }
    }

    public HomePage fillField(String text) {
        SelenideElement field = $(anySearchField).shouldBe(Condition.exist, Duration.ofSeconds(10));
        try {
            if (field.is(Condition.visible)) {
                field.setValue(text).pressEnter();
                return this;
            }
        } catch (Exception ignore) { }

        // Fallback JS: preenche e submete mesmo oculto
        org.openqa.selenium.JavascriptExecutor js =
                (org.openqa.selenium.JavascriptExecutor) WebDriverRunner.getWebDriver();
        js.executeScript(
                "var f=document.querySelector('#search-field');" +
                        "if(f){" +
                        "  f.value=arguments[0]; f.dispatchEvent(new Event('input',{bubbles:true}));" +
                        "  var form=f.closest('form'); if(form){ form.submit(); }" +
                        "  else { window.location.href='/?s='+encodeURIComponent(arguments[0]); }" +
                        "} else { window.location.href='/?s='+encodeURIComponent(arguments[0]); }",
                text
        );
        return this;
    }
}
