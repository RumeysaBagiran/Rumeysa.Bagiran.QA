package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;

import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class JobsPage extends BasePage {

    // ---------- Filtre alanları ----------
    private final By locationDropdown = By.xpath(
            "//label[contains(normalize-space(),'Filter by Location')]/following::*[self::div or self::button]" +
                    "[contains(@class,'select') or contains(@class,'dropdown') or @role='combobox'][1]"
    );
    private final By departmentDropdown = By.xpath(
            "//label[contains(normalize-space(),'Filter by Department')]/following::*[self::div or self::button]" +
                    "[contains(@class,'select') or contains(@class,'dropdown') or @role='combobox'][1]"
    );
    private By optionWithText(String text) {
        return By.xpath(
                "//*[(@role='listbox' or contains(@class,'menu') or contains(@class,'list'))]" +
                        "//*[self::div or self::li or self::a or self::span][contains(normalize-space(),'" + text + "')]"
        );
    }


    private final By jobCard = By.xpath(
            "//section[contains(.,'Open Positions') or contains(.,'Open roles') or contains(.,'Pozisyon')]" +
                    "//div[contains(@class,'posting') or contains(@class,'position') or contains(@class,'card') or contains(@class,'job')]"
    );

    private final By leverLink = By.xpath(
            "//section[contains(.,'Open Positions') or contains(.,'Open roles') or contains(.,'Pozisyon')]" +
                    "//a[contains(@href,'lever.co') or contains(@href,'jobs.lever.co')]"
    );

    private final By viewRoleBtnInCard = By.xpath(".//a[contains(.,'View Role') or contains(.,'View role')]");
    private final By viewRoleBtnGlobal = By.xpath("//a[contains(.,'View Role') or contains(.,'View role')]");

    private final By filterChips = By.xpath(
            "//*[contains(@class,'chip') or contains(@class,'tag') or contains(@class,'selected') or contains(@class,'filter')]"
    );

    public JobsPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void applyFilters(String location, String department) {
        try { click(locationDropdown); click(optionWithText(location)); }
        catch (Exception ignored) { jsClick(locationDropdown); jsClick(optionWithText(location)); }

        try { click(departmentDropdown); click(optionWithText(department)); }
        catch (Exception ignored) { jsClick(departmentDropdown); jsClick(optionWithText(department)); }

        sleep(900); // re-render toleransı
    }

    public boolean selectedFiltersApplied(String location, String department) {
        String url = driver.getCurrentUrl().toLowerCase();

        String locKey = location.toLowerCase();
        String locCity = locKey.contains(",") ? locKey.substring(0, locKey.indexOf(",")) : locKey;
        String depKey = department.toLowerCase();

        boolean urlOk = (url.contains(locCity.replace(" ", "-")) || url.contains(locCity));
        urlOk = urlOk && (url.contains(depKey.replace(" ", "-")) || url.contains(depKey) || url.contains("qa"));

        var chips = driver.findElements(filterChips);
        StringBuilder all = new StringBuilder();
        for (WebElement c : chips) all.append(" ").append(c.getText().toLowerCase());
        boolean chipsOk = all.toString().contains(locCity) &&
                (all.toString().contains(depKey) || all.toString().contains("qa"));

        return urlOk || chipsOk;
    }

    private List<WebElement> loadAllCandidates() {
        int same = 0, last = -1;
        for (int i = 0; i < 24; i++) {
            try { ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)"); } catch (Exception ignored) {}
            sleep(250);
            int size = driver.findElements(jobCard).size() + driver.findElements(leverLink).size();
            if (size == last) {
                if (++same >= 3) break;
            } else {
                same = 0;
                last = size;
            }
        }

        List<WebElement> all = new ArrayList<>();
        all.addAll(driver.findElements(jobCard));
        all.addAll(driver.findElements(leverLink));
        return all;
    }

    public List<WebElement> getVisibleJobCandidates() {
        List<WebElement> all = loadAllCandidates();
        List<WebElement> vis = new ArrayList<>();
        for (WebElement el : all) {
            try {
                if (!el.isDisplayed()) continue;
                Dimension sz = el.getSize();
                if (sz != null && sz.getHeight() > 0 && sz.getWidth() > 0) {
                    vis.add(el);
                }
            } catch (StaleElementReferenceException ignored) {}
        }
        return vis;
    }

    public boolean verifyAllCardsForQAinIstanbul(String expPositionKey, String expDepartmentKey, String expLocationKey) {
        String qaKey   = norm(expPositionKey);    // "quality assurance"
        String depKey  = norm(expDepartmentKey);  // "quality assurance"
        String locKey  = norm(expLocationKey);    // "istanbul, turkey"
        String cityKey = norm(locKey.contains(",") ? locKey.substring(0, locKey.indexOf(",")) : locKey); // "istanbul"

        List<WebElement> items = getVisibleJobCandidates();
        if (items.isEmpty()) return false;

        int found = 0, violations = 0, idx = 0;

        for (WebElement item : items) {
            idx++;

            // kart ise onu, link ise en yakın üst kapsayıcıyı kullan
            WebElement scope = item;
            try {
                if ("a".equalsIgnoreCase(item.getTagName())) {
                    // link kartın içindeyse, kart benzeri bir üst kapsayıcı ara; yoksa linkin kendisini kullan
                    scope = nearestCardLike(item);
                }
            } catch (Exception ignored) {}

            jsScrollIntoView(scope);
            sleep(100); // rendering sonrası küçük bekleme

            String raw = combinedText(scope);
            String n   = norm(raw);

            boolean qaOk  = n.contains(qaKey) || n.matches(".*\\bqa\\b.*");
            boolean depOk = n.contains(depKey) || n.matches(".*\\bqa\\b.*");
            boolean locOk = n.contains(cityKey); // "istanbul" geçmeli

            if (!qaOk && depOk) qaOk = true;

            if (qaOk && depOk && locOk) {
                found++;
            } else {
                violations++;
                System.out.println("---- VISIBLE ITEM VIOLATION @ " + idx + " ----");
                System.out.println("TEXT       : " + raw);
                System.out.println("qaOk=" + qaOk + ", depOk=" + depOk + ", locOk=" + locOk);
            }
        }
        return found > 0 && violations == 0;
    }

    public LeverPage openFirstViewRole() {
        dismissCookiesIfAny();

        List<WebElement> items = getVisibleJobCandidates();
        if (items.isEmpty()) throw new RuntimeException("İlan bulunamadı.");

        WebElement first = items.get(0);
        jsScrollIntoView(first);

        try {
            // kartsa hover + "View Role" dene
            if (!"a".equalsIgnoreCase(first.getTagName())) {
                try {
                    new Actions(driver).moveToElement(first).pause(Duration.ofMillis(200)).perform();
                } catch (Exception ignored) {}

                try {
                    WebElement btn = first.findElement(viewRoleBtnInCard);
                    jsScrollIntoView(btn);
                    jsClick(btn);
                } catch (Exception e1) {
                    // kart içinde lever linki
                    WebElement a = first.findElement(leverLinkInCard());
                    jsScrollIntoView(a); jsClick(a);
                }
            } else {
                // doğrudan linkse tıkla
                jsClick(first);
            }
        } catch (Exception e) {
            // sayfa genelindeki herhangi bir view role
            try {
                WebElement btn = waitVisible(viewRoleBtnGlobal);
                jsScrollIntoView(btn); jsClick(btn);
            } catch (Exception ignored) {}
        }

        switchToNewTabIfAny();
        return new LeverPage(driver, 20);
    }

    private By leverLinkInCard() {
        return By.xpath(".//a[contains(@href,'lever.co') or contains(@href,'jobs.lever.co')]");
    }

    private WebElement nearestCardLike(WebElement link) {
        try {
            return link.findElement(By.xpath("./ancestor::*[self::div or self::li or self::section]" +
                    "[contains(@class,'posting') or contains(@class,'position') or contains(@class,'card') or contains(@class,'job')][1]"));
        } catch (Exception e) {
            return link; // yoksa linkin kendisi
        }
    }

    private String combinedText(WebElement el) {
        String text = "";
        try { text = el.getText(); } catch (Exception ignored) {}

        if (text == null || text.trim().isEmpty()) {
            try { text = (String)((JavascriptExecutor)driver).executeScript("return arguments[0].innerText || '';", el); }
            catch (Exception ignored) {}
        }

        if (text == null || text.trim().isEmpty()) {
            try {
                String aria = el.getAttribute("aria-label");
                if (aria != null && !aria.isBlank()) text = aria;
                else {
                    String title = el.getAttribute("title");
                    if (title != null && !title.isBlank()) text = title;
                    else {
                        String href = el.getAttribute("href");
                        if (href != null) text = href;
                    }
                }
            } catch (Exception ignored) {}
        }
        return text == null ? "" : text;
    }

    private void switchToNewTabIfAny() {
        String current = driver.getWindowHandle();
        Set<String> before = driver.getWindowHandles();
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end) {
            if (driver.getWindowHandles().size() > before.size()) break;
            sleep(120);
        }
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(current)) {
                driver.switchTo().window(h);
                break;
            }
        }
    }

    private boolean matchesQA(String s) {
        String n = norm(s);
        return n.contains("quality assurance") || n.matches(".*\\bqa\\b.*");
    }

    private String norm(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s, Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
        t = t.replace('\u00A0',' ').replaceAll("[\\s\\u200B]+"," ").trim().toLowerCase(java.util.Locale.ROOT);
        t = t.replace("i̇","i").replace("ı","i").replace("ï","i")
                .replace("ş","s").replace("ğ","g").replace("ç","c")
                .replace("ö","o").replace("ü","u").replace("â","a")
                .replace("î","i").replace("û","u").replace("ê","e").replace("ô","o");
        t = t.replace("türkiye","turkey").replace("turkiye","turkey");
        t = t.replaceAll("[\\p{Punct}]+"," ").replaceAll("\\s+"," ").trim();
        return t;
    }

    private String safeText(WebElement root, By subSel) {
        try { return root.findElement(subSel).getText(); }
        catch (Exception e) { return ""; }
    }
}
