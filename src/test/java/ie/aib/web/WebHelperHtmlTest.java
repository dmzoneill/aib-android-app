package ie.aib.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import ie.aib.entities.Payee;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.http.NameValuePair;
import org.junit.Test;

/** Extraction behaviour compared with the previous regular expressions. */
public final class WebHelperHtmlTest {
  /** Flags used by the previous page scrapers. */
  private static final int FLAGS =
      Pattern.CASE_INSENSITIVE // .
          | Pattern.DOTALL
          | Pattern.MULTILINE;

  /** Quote-separated field used for hidden input values. */
  private static final int QUOTED_VALUE = 5;

  /** Quote-separated field used for id="transactionToken" value. */
  private static final int TOKEN_FIELD = 3;

  /** Quote-separated field of the long hidden statement token. */
  private static final int HIDDEN_TOKEN_FIELD = 7;

  /** How many copies of an opening tag an adversarial page repeats. */
  private static final int ADVERSARIAL_REPEATS = 200000;

  /** Adversarial scans should finish well under this many milliseconds. */
  private static final long ADVERSARIAL_LIMIT_MS = 1000L;

  /** Columns used when comparing table rows. */
  private static final int TABLE_WIDTH = 6;

  /** Previous patterns still match the same spans on realistic pages. */
  @Test
  public void scannersMatchPreviousPatterns() {
    String forms = formSample();
    assertEquals(
        matches("<form[^>]*>(.*?)</form>", forms), // .
        WebHelper.htmlElements(forms, "form"));
    assertEquals(
        matches("<input[^>]*>", forms), // .
        WebHelper.htmlOpenTags(forms, "input"));

    String page = quickPaySample();
    List<String> quick =
        WebHelper.htmlBetween(
            page, // .
            "<form id=\"qtForm\"", // .
            "</form>");
    assertEquals(matches("<form id=\"qtForm\"(.*?)</form>", page), quick);
    String form = quick.get(0);
    assertEquals(
        matches(
            "<select[^>]*>(.*?)</select>", // .
            form),
        WebHelper.htmlElements(
            form, // .
            "select"));
    assertEquals(
        matches(
            "<option[^>]*>(.*?)</option>", // .
            form),
        WebHelper.htmlElements(
            form, // .
            "option"));
    assertEquals(
        matches("<strong>Digit(.*?)</strong>", form),
        WebHelper.htmlBetween(form, "<strong>Digit", "</strong>"));

    String nav = navSample();
    List<String> menus =
        WebHelper.htmlBetween(
            nav, // .
            "<div class=\"mainNavDivlet\">", // .
            "</ul></div>");
    assertEquals(
        matches("<div class=\"mainNavDivlet\">(.*?)</ul></div>", nav), // .
        menus);
    assertEquals(
        matches("<li>(.*?)</li>", menus.get(0)),
        WebHelper.htmlBetween(menus.get(0), "<li>", "</li>"));

    String tables = tableSample();
    assertEquals(
        matches(
            "<table[^>]*>(.*?)</table>", // .
            tables),
        WebHelper.htmlElements(
            tables, // .
            "table"));
    String first = WebHelper.htmlElements(tables, "table").get(0);
    assertEquals(
        matches("<tr[^>]*>(.*?)</tr>", first), // .
        WebHelper.htmlElements(first, "tr"));
    String row = WebHelper.htmlElements(first, "tr").get(1);
    assertEquals(
        matches("<td[^>]*>(.*?)</td>", row), // .
        WebHelper.htmlElements(row, "td"));

    String cased = "<TABLE class='x'><TR><TD>Hi</TD></TR></TABLE>";
    assertEquals(
        matches(
            "<table[^>]*>(.*?)</table>", // .
            cased),
        WebHelper.htmlElements(
            cased, // .
            "table"));

    String multi = tokenPage();
    String prefix =
        "name=\"transactionToken\" " // .
            + "id=\"transactionToken\" value=\"";
    String pattern =
        "name=\"transactionToken\" " // .
            + "id=\"transactionToken\" value=\"(.*)\">(.*?)</form>";
    assertEquals(
        matches(pattern, multi), // .
        WebHelper.htmlGreedy(multi, prefix, "\">", "</form>"));
  }

  /** Cell text still comes from the inside of the first table. */
  @Test
  public void tableCellsMatchPreviousInnerText() {
    WebHelper helper = WebHelper.getInstance();
    String html = tableSample();
    List<String[]> previous = previousRows(html, TABLE_WIDTH);
    List<String[]> current = helper.rowsOfFirstTable(html, TABLE_WIDTH);
    assertEquals(previous.size(), current.size());
    for (int index = 0; index < previous.size(); index++) {
      assertEquals(
          Arrays.asList(previous.get(index)), // .
          Arrays.asList(current.get(index)));
    }
    assertEquals("Hello W", current.get(1)[0]);
    assertEquals("1 < 2", current.get(1)[1]);
    assertEquals("ab€c", current.get(2)[0]);
  }

  /** Tag removal still leaves the same text, including a bare less-than. */
  @Test
  public void stripTagsMatchesPreviousRemoval() {
    WebHelper helper = WebHelper.getInstance();
    String[] samples = {
      " <b>Hello</b> &nbsp; world <br/> <span class=\"a\">X</span> <> <",
      "<td class=\"x\"> Hello <b>W</b> &nbsp;</td>",
      "1 < 2",
      "<td>a&amp;b&euro;c</td>",
      ""
    };
    for (String sample : samples) {
      assertEquals(previousRemove(sample), helper.removeHTML(sample));
    }
  }

  /** Payee option forms still fill the amend and delete fields. */
  @Test
  public void payeeReadsFormInputs() {
    String options = formSample();
    Payee payee =
        new Payee(
            "Ada", // .
            "Bill", // .
            "ref", // .
            "93-12-34", // .
            "12345678", // .
            options);
    assertEquals("A1", payee.getAmmendToken());
    assertEquals("BT", payee.getAmmendBillkey());
    assertEquals("S1", payee.getDeleteToken());
    assertEquals("SEL", payee.getDeleteBillkey());
    assertEquals("DBT", payee.getDeleteBillType());
    String input = WebHelper.htmlOpenTags(thirdForm(options), "input").get(0);
    assertEquals("S1", input.split("\"")[QUOTED_VALUE]);
  }

  /** Quick pay lists and the PAC digit still come from the qtForm. */
  @Test
  public void quickPayExtraction() throws Exception {
    WebHelper helper = WebHelper.getInstance();
    setResult(helper, quickPaySample());
    helper.prepareQuickPay();
    assertEquals("QPT", field(helper, "quickPayToken"));
    assertEquals("3", helper.getQuickPayPacDigit());
    assertEquals("1", helper.getPaymentTypesSelected());
    assertEquals("2", helper.getPaymentFromSelected());
    assertEquals("5", helper.getPaymentToSelected());
    assertEquals(
        Arrays.asList("Transfer", "Bill"), // .
        Arrays.asList(helper.getPaymentTypes()));
    assertEquals(
        Arrays.asList("Current  123"), // .
        Arrays.asList(helper.getPaymentFrom()));
    assertEquals(
        Arrays.asList("Savings", "Payee"), // .
        Arrays.asList(helper.getPaymentTo()));
  }

  /** Menu tokens and the swallowed payment-log form keep the old values. */
  @Test
  public void menuTokens() throws Exception {
    WebHelper helper = WebHelper.getInstance();
    setResult(helper, navSample());
    helper.getTokens();
    assertEquals("ST", field(helper, "tokenStatement"));
    assertEquals("TR", field(helper, "tokenTransfer"));
    assertEquals("MO", field(helper, "tokenMobiletopup"));
    assertEquals("OVER", field(helper, "tokenMakePayment"));
    assertEquals("ST", field(helper, "tokenPaymentLog"));
    assertEquals("TR", field(helper, "tokenManagePayees"));
    assertEquals("MO", field(helper, "tokenStandingOrders"));
    assertEquals("OVER", field(helper, "tokenPaymentLogExpanded"));
    assertEquals(null, field(helper, "tokenLogout"));
  }

  /**
   * A sub-nav reuses the main menu list after the first match.
   *
   * <p>The old loop stops with break, so group() stays valid.
   *
   * <p>It throws only when the main menu was never found.
   */
  @Test
  public void subNavWithoutMainMenuThrows() throws Exception {
    WebHelper helper = WebHelper.getInstance();
    setResult(helper, "<div class=\"subNavDivlet\"><ul><li>x</li></ul></div>");
    try {
      helper.getTokens();
      throw new AssertionError("expected no match");
    } catch (IllegalStateException ex) {
      assertEquals("No match available", ex.getMessage());
    }
  }

  /** Posted fields are stored, and quick pay does not recurse. */
  @Test
  public void addFieldStoresThePair() throws Exception {
    WebHelper helper = WebHelper.getInstance();
    Field post = WebHelper.class.getDeclaredField("postFields");
    post.setAccessible(true);
    List<NameValuePair> fields = new ArrayList<NameValuePair>();
    post.set(helper, fields);
    Method add =
        WebHelper.class.getDeclaredMethod(
            "addField", // .
            String.class, // .
            String.class);
    add.setAccessible(true);
    add.invoke(helper, "transferType", "bill");
    assertEquals(1, fields.size());
    assertEquals("transferType", fields.get(0).getName());
    assertEquals("bill", fields.get(0).getValue());

    helper.changeQuickPayOptions("bill");
    Object saved = post.get(helper);
    assertTrue(saved instanceof List);
    List<?> written = (List<?>) saved;
    Object last = written.get(written.size() - 1);
    assertTrue(last instanceof NameValuePair);
    assertEquals("bill", ((NameValuePair) last).getValue());
  }

  /** Digit labels keep the first same-line match, as the old loop did. */
  @Test
  public void firstPacLabelWinsAndNewlineStopsTheMatch() {
    String open = "<label for=\"digit1\"><strong>Digit ";
    String close = "</strong></label>";
    String page =
        "<label for=\"digit1\"><strong>Digit 4</strong></label>"
            + "<label for=\"digit1\"><strong>Digit 9</strong></label>";
    List<String> labels = WebHelper.htmlBetweenLine(page, open, close);
    assertEquals(2, labels.size());
    assertTrue(labels.get(0).contains("Digit 4"));
    String split = "<strong>Digit 4\n</strong>";
    List<String> stopped =
        WebHelper.htmlBetweenLine(
            split, // .
            "<strong>Digit", // .
            "</strong>");
    List<String> crossed =
        WebHelper.htmlBetween(
            split, // .
            "<strong>Digit", // .
            "</strong>");
    assertTrue(stopped.isEmpty());
    assertEquals(1, crossed.size());
  }

  /** A long unclosed tag finishes quickly and does not throw. */
  @Test
  public void adversarialInputFinishesQuickly() {
    StringBuilder page = new StringBuilder();
    for (int index = 0; index < ADVERSARIAL_REPEATS; index++) {
      page.append("<table");
    }
    String html = page.toString();
    long started = System.nanoTime();
    List<String> elements = WebHelper.htmlElements(html, "table");
    String stripped = WebHelper.stripTags(html);
    List<String> forms =
        WebHelper.htmlGreedy(
            html + "\"></form>",
            "name=\"transactionToken\" id=\"transactionToken\" value=\"",
            "\">",
            "</form>");
    long nanos = System.nanoTime() - started;
    long elapsedMs = nanos / ADVERSARIAL_LIMIT_MS / ADVERSARIAL_LIMIT_MS;
    assertTrue(elements.isEmpty());
    assertEquals(html, stripped);
    assertTrue(forms.isEmpty());
    assertTrue(elapsedMs < ADVERSARIAL_LIMIT_MS);
  }

  /** Hidden statement token still occupies quote field 7. */
  @Test
  public void hiddenStatementTokenField() {
    String html =
        "<input type=\"hidden\" name=\"transactionToken\" "
            + "id=\"transactionToken\" value=\"HID\">";
    String prefix =
        "<input type=\"hidden\" " // .
            + "name=\"transactionToken\" id=\"transactionToken\" value=\"";
    List<String> found = WebHelper.htmlBetween(html, prefix, "\">");
    String previous =
        matches(
                "<input type=\"hidden\" "
                    + "name=\"transactionToken\" id=\"transactionToken\""
                    + " value=\"(.*)\">",
                html)
            .get(0);
    assertEquals(
        previous.split("\"")[HIDDEN_TOKEN_FIELD], // .
        found.get(0).split("\"")[HIDDEN_TOKEN_FIELD]);
    assertEquals("HID", found.get(0).split("\"")[HIDDEN_TOKEN_FIELD]);
    String loginToken =
        WebHelper.htmlBetween(
                "id=\"transactionToken\" value=\"TOK\"><input",
                "id=\"transactionToken\" value=\"",
                "\"><input")
            .get(0);
    assertEquals("TOK", loginToken.split("\"")[TOKEN_FIELD]);
  }

  private static void setResult(
      final WebHelper helper, // .
      final String html)
      throws Exception {
    Field result = WebHelper.class.getDeclaredField("result");
    result.setAccessible(true);
    result.set(helper, html);
  }

  private static Object field(
      final WebHelper helper, // .
      final String name)
      throws Exception {
    Field target = WebHelper.class.getDeclaredField(name);
    target.setAccessible(true);
    return target.get(helper);
  }

  private static List<String> matches(final String pattern, final String html) {
    Matcher matcher = Pattern.compile(pattern, FLAGS).matcher(html);
    List<String> found = new ArrayList<String>();
    while (matcher.find()) {
      found.add(matcher.group());
    }
    return found;
  }

  private static String previousRemove(final String html) {
    String text = html.trim();
    text = text.replaceAll("\\<.*?>", "");
    text = text.trim();
    text = text.replaceAll("&nbsp;", "");
    text = text.trim();
    text = text.replaceAll("&amp;", "");
    text = text.trim();
    text = text.replaceAll("\\n", "");
    text = text.trim();
    text = text.replaceAll("\\n\\r", "");
    text = text.trim();
    text = text.replaceAll("&euro;", "€");
    return text;
  }

  private static List<String[]> previousRows(
      final String html, // .
      final int width) {
    List<String[]> rows = new ArrayList<String[]>();
    List<String> tables = matches("<table[^>]*>(.*?)</table>", html);
    if (tables.isEmpty()) {
      return rows;
    }
    for (String rowHtml : matches("<tr[^>]*>(.*?)</tr>", tables.get(0))) {
      String[] cells = new String[width];
      for (int index = 0; index < width; index++) {
        cells[index] = "";
      }
      int count = 0;
      Matcher columns =
          Pattern.compile(
                  "<td[^>]*>(.*?)</td>", // .
                  FLAGS)
              .matcher(rowHtml);
      WebHelper helper = WebHelper.getInstance();
      while (columns.find()) {
        cells[count] = helper.removeHTML(columns.group(1));
        count++;
      }
      rows.add(cells);
    }
    return rows;
  }

  private static String formSample() {
    return "<div><FORM class=\"a\">"
        + "<input type=\"hidden\" name=\"Token\" value=\"A1\">"
        + "<input type=\"hidden\" name=\"billkey\" value=\"BK\">"
        + "<input type=\"hidden\" name=\"billtype\" value=\"BT\"></form>"
        + "<form><input type=\"hidden\" name=\"Token\" value=\"D1\">"
        + "<input type=\"hidden\" name=\"billkey\" value=\"DBK\">"
        + "<input type=\"hidden\" name=\"billtype\" value=\"DBT\"></FORM>"
        + "<form><input type=\"hidden\" name=\"Token\" value=\"S1\">"
        + "<input type=\"hidden\" name=\"selectedBill\" "
        + "value=\"SEL\"></form></div>";
  }

  private static String thirdForm(final String options) {
    return WebHelper.htmlElements(options, "form").get(2);
  }

  private static String quickPaySample() {
    return "<form id=\"qtForm\" action=\"x\">"
        + "<input id=\"transactionToken\" value=\"QPT\">"
        + "<strong>Digit&nbsp;3</strong>"
        + "<select name=\"type\">"
        + "<option value=\"0\">Transfer</option>"
        + "<option value=\"1\" selected=\"selected\">Bill</option>"
        + "</select>"
        + "<select name=\"from\">"
        + "<option value=\"2\" selected=\"selected\">Current : 123</option>"
        + "</select>"
        + "<select name=\"to\">"
        + "<option value=\"4\">Savings</option>"
        + "<option value=\"5\" selected>Payee</option>"
        + "</select>"
        + "</form>";
  }

  private static String navSample() {
    return "<div class=\"mainNavDivlet\"><ul>"
        + item("OVER")
        + item("ST")
        + item("TR")
        + item("MO")
        + "</ul></div>"
        + "<div class=\"subNavDivlet\"><ul><li>present</li></ul></div>"
        + "<form>name=\"transactionToken\" "
        + "id=\"transactionToken\" value=\"T1\">"
        + "<b>showAllBills</b></form>"
        + "name=\"transactionToken\" id=\"transactionToken\" value=\"T4\">"
        + "<b>log out</b></form>";
  }

  private static String item(final String token) {
    return "<li><form>name=\"transactionToken\" "
        + "id=\"transactionToken\" value=\""
        + token
        + "\"><span>x</span></form></li>";
  }

  private static String tokenPage() {
    return "<ul>"
        + item("T1")
        + item("T2")
        + "<li>name=\"transactionToken\" id=\"transactionToken\" value=\"T3\">"
        + "<b>showAllBills</b></form>"
        + "name=\"transactionToken\" id=\"transactionToken\" value=\"T4\">"
        + "<b>log out</b></form></li></ul>";
  }

  private static String tableSample() {
    return "<table id=\"t\"><tr><td>H</td><td>I</td></tr>"
        + "<tr><td> Hello <b>W</b> &nbsp;</td><td>1 < 2</td></tr>"
        + "<tr><td>a&amp;b&euro;c</td></tr></table>"
        + "<table><tr><td>Z</td></tr></table>";
  }
}
