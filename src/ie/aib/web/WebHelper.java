package ie.aib.web;

import android.util.Log;
import ie.aib.Timeout;
import ie.aib.entities.Account;
import ie.aib.entities.Payee;
import ie.aib.entities.StandingOrder;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.params.ConnManagerPNames;
import org.apache.http.conn.params.ConnPerRouteBean;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.cookie.Cookie;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.SingleClientConnManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.CoreProtocolPNames;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.HTTP;

/** HTTP session and HTML extraction for AIB internet banking. */
public final class WebHelper {
  /** Shared session. */
  private static WebHelper instance = null;

  /** HTTP port. */
  private static final int HTTP_PORT = 80;

  /** HTTPS port. */
  private static final int HTTPS_PORT = 443;

  /** Connection pool size. */
  private static final int MAX_CONNECTIONS = 30;

  /** Quote field of id="transactionToken" value. */
  private static final int FIELD_TOKEN = 3;

  /** Quote field of name/id/value token inputs. */
  private static final int FIELD_QUOTED = 5;

  /** Quote field of the long hidden statement token. */
  private static final int FIELD_HIDDEN = 7;

  /** Fourth navigation entry, counting from zero. */
  private static final int SLOT_FOUR = 3;

  /** Challenge code for a work phone number. */
  private static final int WORK_PHONE = 3;

  /** Challenge code for a mobile phone number. */
  private static final int MOBILE_PHONE = 4;

  /** Columns in a payee, log, or standing-order table. */
  private static final int WIDE_TABLE = 6;

  /** Columns in a statement table. */
  private static final int STATEMENT_WIDTH = 5;

  /** National sort code column. */
  private static final int COL_NSC = 3;

  /** Account number column. */
  private static final int COL_ACCOUNT = 4;

  /** Options column. */
  private static final int COL_OPTIONS = 5;

  /** baseUrl. */
  private String baseUrl;

  /** pageAccountOverview. */
  private String pageAccountOverview;

  /** pageLogin. */
  private String pageLogin;

  /** pageLogout. */
  private String pageLogout;

  /** pageStatement. */
  private String pageStatement;

  /** makePayment. */
  private String makePayment;

  /** paymentsLog. */
  private String paymentsLog;

  /** managePayees. */
  private String managePayees;

  /** standingOrders. */
  private String standingOrders;

  /** userAgent. */
  private String userAgent;

  /** token. */
  private String token;

  /** tokenStatement. */
  private String tokenStatement;

  /** tokenTransfer. */
  private String tokenTransfer;

  /** tokenMobiletopup. */
  private String tokenMobiletopup;

  /** tokenMakePayment. */
  private String tokenMakePayment;

  /** tokenPaymentLog. */
  private String tokenPaymentLog;

  /** tokenManagePayees. */
  private String tokenManagePayees;

  /** tokenStandingOrders. */
  private String tokenStandingOrders;

  /** tokenPaymentLogExpanded. */
  private String tokenPaymentLogExpanded;

  /** tokenLogout. */
  private String tokenLogout;

  /** quickPayToken. */
  private String quickPayToken;

  /** quickPayPacDigit. */
  private String quickPayPacDigit;

  /** paymentTypes. */
  private ArrayList<String> paymentTypes;

  /** paymentFrom. */
  private ArrayList<String> paymentFrom;

  /** paymentTo. */
  private ArrayList<String> paymentTo;

  /** paymentTypesSelected. */
  private String paymentTypesSelected;

  /** paymentFromSelected. */
  private String paymentFromSelected;

  /** paymentToSelected. */
  private String paymentToSelected;

  /** regNumber. */
  private String regNumber;

  /** pac1. */
  private int pac1;

  /** pac2. */
  private int pac2;

  /** pac3. */
  private int pac3;

  /** challenge. */
  private int challenge;

  /** cookies. */
  private List<Cookie> cookies;

  /** httpclient. */
  private DefaultHttpClient httpclient;

  /** response. */
  private HttpResponse response;

  /** entity. */
  private HttpEntity entity;

  /** postFields. */
  private List<NameValuePair> postFields;

  /** lastError. */
  private String lastError;

  /** error. */
  private boolean error;

  /** result. */
  private String result;

  /** output. */
  private boolean output;

  /** Web helper. */
  private WebHelper() {
    this.baseUrl = "https://aibinternetbanking.aib.ie/inet/roi/";
    this.userAgent =
        "Mozilla/5.0 (X11; U; Linux i686; en-US; rv:1.9.1.4pre) "
            + "Gecko/20090829 Ubuntu/9.04 (jaunty)"
            + " Shiretoko/3.5.4pre";
    this.pageAccountOverview = "accountoverview.htm";
    this.pageLogin = "login.htm";
    this.pageLogout = "logout.htm";
    this.pageStatement = "statement.htm";
    this.makePayment = "transfersandpaymentslanding.htm";
    this.paymentsLog = "paymentlogs.htm";
    this.managePayees = "managemypayees.htm";
    this.standingOrders = "standingorderlist.htm";
    this.token = "";
  }

  /** Init h t t p client. */
  public void initHTTPClient() {
    try {
      SchemeRegistry schemeRegistry = new SchemeRegistry();
      schemeRegistry.register(
          new Scheme(
              "http", // .
              PlainSocketFactory.getSocketFactory(), // .
              HTTP_PORT));
      schemeRegistry.register(
          new Scheme(
              "https", // .
              new EasySSLSocketFactory(), // .
              HTTPS_PORT));

      HttpParams params = new BasicHttpParams();
      params.setParameter(
          ConnManagerPNames.MAX_TOTAL_CONNECTIONS, // .
          MAX_CONNECTIONS);
      params.setParameter(
          ConnManagerPNames.MAX_CONNECTIONS_PER_ROUTE, // .
          new ConnPerRouteBean(MAX_CONNECTIONS));
      params.setParameter(CoreProtocolPNames.USE_EXPECT_CONTINUE, false);
      HttpProtocolParams.setVersion(params, HttpVersion.HTTP_1_1);

      ClientConnectionManager cm =
          new SingleClientConnManager(
              params, // .
              schemeRegistry);
      this.httpclient = new DefaultHttpClient(cm, params);

    } catch (Exception e) {
      this.error = true;
      this.lastError = e.getMessage();
    }
  }

  private boolean getRequest(final String url) {
    Timeout.getInstance().autoLogoutTimer();

    try {
      HttpGet httpget = new HttpGet(url);
      httpget.setHeader("User-Agent", this.userAgent);
      this.response = this.httpclient.execute(httpget);
      this.readPage();
      this.getTokens();
      return true;
    } catch (Exception e) {
      this.error = true;
      this.lastError = e.getMessage();
      return false;
    }
  }

  private boolean postRequest(
      final String url, // .
      final List<NameValuePair> fields) {
    Timeout.getInstance().autoLogoutTimer();

    try {
      HttpPost reqPost = new HttpPost(url);
      reqPost.setHeader("User-Agent", this.userAgent);
      reqPost.setEntity(new UrlEncodedFormEntity(fields, HTTP.UTF_8));
      this.response = this.httpclient.execute(reqPost);
      this.readPage();
      this.getTokens();
      this.prepareQuickPay();
      return true;
    } catch (Exception e) {
      this.error = true;
      this.lastError = e.getMessage();
      return false;
    }
  }

  /** Prepare quick pay. */
  public void prepareQuickPay() {
    try {
      List<String> quickPayForms =
          htmlBetween(
              this.result, // .
              "<form id=\"qtForm\"", // .
              "</form>");

      for (String quickPayForm : quickPayForms) {
        Pattern tokenRegex =
            Pattern.compile(
                "id=\"transactionToken\" value=\"(.*)\"", // .
                Pattern.CASE_INSENSITIVE);
        Matcher tokenMatcher = tokenRegex.matcher(quickPayForm);

        while (tokenMatcher.find()) {
          String[] match = tokenMatcher.group().split("\"");
          this.quickPayToken = match[FIELD_TOKEN];
          break;
        }

        List<String> pacDigits =
            htmlBetweenLine(
                quickPayForm, // .
                "<strong>Digit", // .
                "</strong>");
        if (!pacDigits.isEmpty()) {
          String[] match = pacDigits.get(0).split(";");
          String[] match2 = match[1].split("<");
          this.quickPayPacDigit = match2[0];
        }

        int count = 0;

        this.paymentTypes = new ArrayList<String>();
        this.paymentFrom = new ArrayList<String>();
        this.paymentTo = new ArrayList<String>();

        this.paymentTypesSelected = "-1";
        this.paymentFromSelected = "-1";
        this.paymentToSelected = "-1";

        for (String select : htmlElements(quickPayForm, "select")) {
          for (String option : htmlElements(select, "option")) {
            if (option.contains("selected")) {
              String[] selected = option.split("\"");

              if (count == 0) {
                this.paymentTypesSelected = selected[1];
                if (this.paymentTypesSelected.length() == 0) {
                  this.paymentTypesSelected = "-1";
                }
              } else if (count == 1) {
                this.paymentFromSelected = selected[1];
              } else if (count == 2) {
                this.paymentToSelected = selected[1];
              }
            }

            String[] opt = option.split(">");
            opt = opt[1].split("<");
            String entry = opt[0].replace(":", "");

            if (count == 0) {
              this.paymentTypes.add(entry);
            } else if (count == 1) {
              this.paymentFrom.add(entry);
            } else if (count == 2) {
              this.paymentTo.add(entry);
            }
          }

          count++;
        }
      }
    } catch (Exception e) {

    }
  }

  /**
   * Login1.
   *
   * @param registrationNumber registrationNumber
   * @return result
   */
  public boolean login1(final String registrationNumber) {
    this.regNumber = registrationNumber;
    Pattern tokenRegex =
        Pattern.compile(
            "id=\"transactionToken\" value=\"(.*)\"", // .
            Pattern.CASE_INSENSITIVE);

    if (this.getRequest(this.baseUrl + this.pageLogin)) {
      Matcher tokenMatcher = tokenRegex.matcher(this.result);

      while (tokenMatcher.find()) {
        String[] match = tokenMatcher.group().split("\"");
        this.token = match[FIELD_TOKEN];
        break;
      }

      if (this.token == "") {
        this.error = true;
        this.lastError = "Unable to find token";
        return false;
      }

      this.postFields = new ArrayList<NameValuePair>();
      addField("jsEnabled", "TRUE");
      addField("transactionToken", this.token);
      addField("regNumber", this.regNumber);
      addField("_target1", "true");

      if (this.postRequest(this.baseUrl + this.pageLogin, this.postFields)) {
        if (!this.result.contains("last four digits")) {
          this.lastError = "You must enter an eight digit registration number";
          return false;
        }

        tokenMatcher = tokenRegex.matcher(this.result);

        while (tokenMatcher.find()) {
          String[] match = tokenMatcher.group().split("\"");
          this.token = match[FIELD_TOKEN];
          break;
        }

        List<String> pac1Labels =
            htmlBetweenLine(
                this.result, // .
                "<label for=\"digit1\"><strong>Digit ", // .
                "</strong></label>");
        List<String> pac2Labels =
            htmlBetweenLine(
                this.result, // .
                "<label for=\"digit2\"><strong>Digit ", // .
                "</strong></label>");
        List<String> pac3Labels =
            htmlBetweenLine(
                this.result, // .
                "<label for=\"digit3\"><strong>Digit ", // .
                "</strong></label>");

        if (!pac1Labels.isEmpty()) {
          this.pac1 = Integer.parseInt(this.getPacRequested(pac1Labels.get(0)));
        }

        if (!pac2Labels.isEmpty()) {
          this.pac2 = Integer.parseInt(this.getPacRequested(pac2Labels.get(0)));
        }

        if (!pac3Labels.isEmpty()) {
          this.pac3 = Integer.parseInt(this.getPacRequested(pac3Labels.get(0)));
        }

        if (this.result.contains("home phone number")) {
          this.challenge = 1;
        } else if (this.result.contains("work phone number")) {
          this.challenge = WORK_PHONE;
        } else if (this.result.contains("mobile phone number")) {
          this.challenge = MOBILE_PHONE;
        } else {
          this.challenge = 2;
        }

        return true;

      } else {
        return false;
      }
    } else {
      return false;
    }
  }

  /**
   * Login2.
   *
   * @param digit1 digit1
   * @param digit2 digit2
   * @param digit3 digit3
   * @param phoneChallenge phoneChallenge
   * @return result
   */
  public boolean login2(
      final String digit1, // .
      final String digit2, // .
      final String digit3, // .
      final String phoneChallenge) {
    this.postFields = new ArrayList<NameValuePair>();
    addField("_finish", "true");
    addField("transactionToken", this.token);
    addField("regNumber", this.regNumber);
    addField("pacDetails.pacDigit1", digit1);
    addField("pacDetails.pacDigit2", digit2);
    addField("pacDetails.pacDigit3", digit3);
    addField("challengeDetails.challengeEntered", phoneChallenge);

    if (this.postRequest(this.baseUrl + this.pageLogin, this.postFields)) {
      if (this.result.contains("continue to account overview")) {
        List<String> tokenValues =
            htmlBetweenLine(
                this.result, // .
                "id=\"transactionToken\" value=\"", // .
                "\"><input");
        if (!tokenValues.isEmpty()) {
          String[] match = tokenValues.get(0).split("\"");
          this.token = match[FIELD_TOKEN];
        }

        this.postFields = new ArrayList<NameValuePair>();
        addField("iBankFormSubmission", "false");
        addField("transactionToken", this.token);
        if (!this.postRequest(
            this.baseUrl + this.pageAccountOverview, // .
            this.postFields)) {
          return false;
        }
      }

      if (this.result.contains("You are securely logged in.")) {
        return true;
      } else if (this.result.contains("unsupported browser action")) {
        this.lastError =
            "You have been logged out of AIB Internet banking "
                + "due to an unsupported browser"
                + " action.";
        return false;
      } else {
        this.lastError = "The details you have entered are incorrect";
        return false;
      }
    } else {
      return false;
    }
  }

  /**
   * Get result.
   *
   * @return result
   */
  public String getResult() {
    return this.result;
  }

  /** Get tokens. */
  public void getTokens() {
    String tokenPrefix =
        "name=\"transactionToken\" " // .
            + "id=\"transactionToken\" value=\"";
    List<String> menus =
        htmlBetween(
            this.result, // .
            "<div class=\"mainNavDivlet\">", // .
            "</ul></div>");

    int count = 0;

    if (!menus.isEmpty()) {
      for (String entry : htmlBetween(menus.get(0), "<li>", "</li>")) {
        for (String form : htmlGreedy(entry, tokenPrefix, "\">", "</form>")) {
          String[] match = form.split("\"");

          if (count == 1) {
            this.tokenStatement = match[FIELD_QUOTED];
          } else if (count == 2) {
            this.tokenTransfer = match[FIELD_QUOTED];
          } else if (count == SLOT_FOUR) {
            this.tokenMobiletopup = match[FIELD_QUOTED];
          }
        }

        count++;
      }
    }

    List<String> submenus =
        htmlBetween(
            this.result, // .
            "<div class=\"subNavDivlet\">", // .
            "</ul></div>");

    count = 0;

    if (!submenus.isEmpty()) {
      if (menus.isEmpty()) {
        throw new IllegalStateException("No match available");
      }

      for (String entry : htmlBetween(menus.get(0), "<li>", "</li>")) {
        for (String form : htmlGreedy(entry, tokenPrefix, "\">", "</form>")) {
          String[] match = form.split("\"");

          if (count == 0) {
            this.tokenMakePayment = match[FIELD_QUOTED];
          } else if (count == 1) {
            this.tokenPaymentLog = match[FIELD_QUOTED];
          } else if (count == 2) {
            this.tokenManagePayees = match[FIELD_QUOTED];
          } else if (count == SLOT_FOUR) {
            this.tokenStandingOrders = match[FIELD_QUOTED];
          }
        }

        count++;
      }
    }

    for (String form : htmlGreedy(this.result, tokenPrefix, "\">", "</form>")) {
      if (form.contains("showAllBills")) {
        String[] match = form.split("\"");
        this.tokenPaymentLogExpanded = match[FIELD_QUOTED];
      } else if (form.contains("log out")) {
        String[] match = form.split("\"");
        this.tokenLogout = match[FIELD_QUOTED];
        break;
      }
    }
  }

  /**
   * Get accounts.
   *
   * @return result
   */
  public ArrayList<Account> getAccounts() {
    ArrayList<Account> temp = new ArrayList<Account>();
    Pattern accountsRegex =
        Pattern.compile(
            "<img src=\"/roi/_img/buttons/plus_pl_db.gif\" alt=\"expand\""
                + " />(.*?)<span>(.*?)</span>(.*?)</button>(.*?)<h3>(.*?)</h3>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);
    Matcher matcher = accountsRegex.matcher(this.result);

    int sequence = 0;

    while (matcher.find()) {
      String name = "";
      String balance = "";

      Pattern accountName =
          Pattern.compile(
              "<span>(.*?)</span>", // .
              Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);
      Matcher accountNameMatcher = accountName.matcher(matcher.group());

      while (accountNameMatcher.find()) {
        name = accountNameMatcher.group().trim();
        name = this.removeHTML(name);
      }

      Pattern accountBalance =
          Pattern.compile(
              "<h3>(.*?)</h3>", // .
              Pattern.CASE_INSENSITIVE | Pattern.DOTALL | Pattern.MULTILINE);
      Matcher accountBalanceMatcher = accountBalance.matcher(matcher.group());

      while (accountBalanceMatcher.find()) {
        balance = accountBalanceMatcher.group().trim();
        balance = this.removeHTML(balance);
      }

      temp.add(new Account(name, balance, sequence));

      sequence++;
    }

    return temp;
  }

  /**
   * Get payees.
   *
   * @return result
   */
  public ArrayList<Payee> getPayees() {
    if (!this.goToTransferAndPayments()) {
      return new ArrayList<Payee>();
    }

    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenManagePayees);
    addField("isFormButtonClicked", "false");

    if (!this.postRequest(this.baseUrl + this.managePayees, this.postFields)) {
      return new ArrayList<Payee>();
    }

    ArrayList<Payee> temp = new ArrayList<Payee>();
    ArrayList<String[]> rows = this.rowsOfFirstTable(this.result, WIDE_TABLE);
    for (int index = 1; index < rows.size(); index++) {
      String[] payeeEntry = rows.get(index);
      temp.add(
          new Payee(
              payeeEntry[0],
              payeeEntry[1],
              payeeEntry[2],
              payeeEntry[COL_NSC],
              payeeEntry[COL_ACCOUNT],
              payeeEntry[COL_OPTIONS]));
    }

    return temp;
  }

  /**
   * Get paymentlog.
   *
   * @return result
   */
  public ArrayList<String[]> getPaymentlog() {
    if (!this.goToTransferAndPayments()) {
      return new ArrayList<String[]>();
    }

    if (!this.goToTransferLog()) {
      return new ArrayList<String[]>();
    }

    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenPaymentLogExpanded);
    addField("showAllBills", "true");

    if (!this.postRequest(this.baseUrl + this.paymentsLog, this.postFields)) {
      return new ArrayList<String[]>();
    }

    ArrayList<String[]> temp = new ArrayList<String[]>();
    ArrayList<String[]> rows = this.rowsOfFirstTable(this.result, WIDE_TABLE);
    for (int index = 1; index < rows.size(); index++) {
      temp.add(rows.get(index));
    }

    return temp;
  }

  /**
   * Get standing orders.
   *
   * @return result
   */
  public ArrayList<StandingOrder> getStandingOrders() {
    if (!this.goToTransferAndPayments()) {
      return new ArrayList<StandingOrder>();
    }

    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenStandingOrders);
    addField("isFormButtonClicked", "false");

    if (!this.postRequest(
        this.baseUrl + this.standingOrders, // .
        this.postFields)) {
      return new ArrayList<StandingOrder>();
    }

    ArrayList<StandingOrder> temp = new ArrayList<StandingOrder>();
    ArrayList<String[]> rows = this.rowsOfFirstTable(this.result, WIDE_TABLE);
    for (int index = 1; index < rows.size(); index++) {
      String[] logEntry = rows.get(index);
      temp.add(
          new StandingOrder(
              logEntry[0],
              logEntry[1],
              logEntry[2],
              logEntry[COL_NSC],
              logEntry[COL_ACCOUNT],
              logEntry[COL_OPTIONS]));
    }

    return temp;
  }

  String removeHTML(final String html) {
    String text = html.trim();
    text = stripTags(text);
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

  private void addField(final String name, final String value) {
    this.postFields.add(new BasicNameValuePair(name, value));
  }

  /**
   * Go to transfer and payments.
   *
   * @return result
   */
  public boolean goToTransferAndPayments() {
    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenTransfer);
    addField("isFormButtonClicked", "false");

    if (this.postRequest(this.baseUrl + this.makePayment, this.postFields)) {
      return true;
    }

    return false;
  }

  /**
   * Change quick pay options.
   *
   * @param selected selected
   * @return result
   */
  public boolean changeQuickPayOptions(final String selected) {
    this.postFields = new ArrayList<NameValuePair>();
    addField("quickPay", "true");
    addField("quickPaySubmitType", "1");
    addField("transactionToken", this.quickPayToken);
    addField("isFormButtonClicked", "false");
    addField("iBankFormSubmission", "true");
    addField("transferType", selected);

    if (this.postRequest(
        this.baseUrl + this.pageAccountOverview, // .
        this.postFields)) {
      return true;
    }

    return false;
  }

  /**
   * Submit quick pay options.
   *
   * @param fromIndex fromIndex
   * @param toIndex toIndex
   * @param euro euro
   * @param cent cent
   * @param pac pac
   * @param type type
   * @return result
   */
  public boolean submitQuickPayOptions(
      final String fromIndex,
      final String toIndex,
      final String euro,
      final String cent,
      final String pac,
      final String type) {
    this.postFields = new ArrayList<NameValuePair>();
    addField("quickPay", "true");
    addField("quickPaySubmitType", "0");
    addField("transactionToken", this.quickPayToken);
    addField("isFormButtonClicked", "true");
    addField("iBankFormSubmission", "true");
    addField("transferType", type);
    addField("fromAccountIndex", fromIndex);
    addField("toAccountIndex", toIndex);
    addField("amount.euro", euro);
    addField("amount.cent", cent);
    addField("confirmPac.pacDigit", pac);

    if (this.postRequest(
        this.baseUrl + this.pageAccountOverview, // .
        this.postFields)) {
      if (this.result.contains("You have completed a payment from your")) {
        return true;
      } else {
        if (this.result.contains("Your payment cannot")) {
          this.lastError =
              "Your payment cannot be completed. " // .
                  + "Please check your details again";
        }

        return false;
      }
    }

    this.lastError = "Unable to process request, please try again";
    return false;
  }

  /**
   * Go to transfer log.
   *
   * @return result
   */
  public boolean goToTransferLog() {
    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenPaymentLog);
    addField("isFormButtonClicked", "false");

    if (this.postRequest(this.baseUrl + this.paymentsLog, this.postFields)) {
      return true;
    }

    return false;
  }

  /**
   * Logout.
   *
   * @return result
   */
  public boolean logout() {
    this.postFields = new ArrayList<NameValuePair>();
    addField("transactionToken", this.tokenLogout);

    if (this.postRequest(this.baseUrl + this.pageLogout, this.postFields)) {
      return true;
    }

    return false;
  }

  /**
   * Get account statement.
   *
   * @param index index
   * @return result
   */
  public ArrayList<String[]> getAccountStatement(final int index) {
    ArrayList<String[]> temp = new ArrayList<String[]>();

    this.postFields = new ArrayList<NameValuePair>();
    addField("index", String.valueOf(index));
    addField("transactionToken", this.tokenStatement);
    addField("isFormButtonClicked", "false");
    this.postRequest(this.baseUrl + this.pageStatement, this.postFields);

    List<String> hiddenTokens =
        htmlBetween(
            this.result,
            "<input type=\"hidden\" name=\"transactionToken\" "
                + "id=\"transactionToken\" value=\"",
            "\">");
    if (!hiddenTokens.isEmpty()) {
      String[] match = hiddenTokens.get(0).split("\"");
      this.token = match[FIELD_HIDDEN];
    }

    this.postFields = new ArrayList<NameValuePair>();
    addField("index", String.valueOf(index));
    addField("transactionToken", this.token);
    addField("iBankFormSubmission", "true");
    this.postRequest(this.baseUrl + this.pageStatement, this.postFields);

    temp.addAll(this.rowsOfFirstTable(this.result, STATEMENT_WIDTH));

    temp.remove(0);
    return temp;
  }

  private String getPacRequested(final String html) {
    String[] match = html.split("<strong>");
    String[] exp = match[1].split("</strong>");
    String[] digits = exp[0].split(" ");
    return digits[1].trim();
  }

  private void readPage() {
    this.cookies = this.httpclient.getCookieStore().getCookies();

    String html = "";
    try {
      InputStream in = this.response.getEntity().getContent();
      BufferedReader reader = new BufferedReader(new InputStreamReader(in));
      StringBuilder str = new StringBuilder();
      String line = null;
      while ((line = reader.readLine()) != null) {
        if (this.output) {
          Log.e("WebHelper", line);
        }
        str.append(line);
      }
      in.close();
      html = str.toString();
    } catch (Exception e) {
      html = e.getMessage();
      e.printStackTrace();
    }

    this.result = html;
  }

  /**
   * Get last error.
   *
   * @return result
   */
  public String getLastError() {
    this.error = false;
    return this.lastError;
  }

  /**
   * Elements for one tag, case-insensitive, through the first close.
   *
   * @param html page text
   * @param tag tag name such as table
   * @return each element, including its tags, in order
   */
  public static List<String> htmlElements(final String html, final String tag) {
    String open = "<" + tag;
    String close = "</" + tag + ">";
    List<String> found = new ArrayList<String>();
    int from = 0;
    while (from < html.length()) {
      int openAt = indexOfIgnoreCase(html, open, from);
      if (openAt < 0) {
        break;
      }
      int gt = html.indexOf('>', openAt + open.length());
      if (gt < 0) {
        break;
      }
      int closeAt = indexOfIgnoreCase(html, close, gt + 1);
      if (closeAt < 0) {
        break;
      }
      int end = closeAt + close.length();
      found.add(html.substring(openAt, end));
      from = end;
    }
    return found;
  }

  /**
   * Spans from a literal prefix through the first closing literal.
   *
   * @param html page text
   * @param open opening literal
   * @param close closing literal
   * @return each span, in order
   */
  public static List<String> htmlBetween(
      final String html, // .
      final String open, // .
      final String close) {
    List<String> found = new ArrayList<String>();
    int from = 0;
    while (from < html.length()) {
      int openAt = indexOfIgnoreCase(html, open, from);
      if (openAt < 0) {
        break;
      }
      int closeAt = indexOfIgnoreCase(html, close, openAt + open.length());
      if (closeAt < 0) {
        break;
      }
      int end = closeAt + close.length();
      found.add(html.substring(openAt, end));
      from = end;
    }
    return found;
  }

  /**
   * Spans from a prefix through the first close on the same line.
   *
   * <p>A newline ends the attempt. A later line can still match.
   *
   * @param html page text
   * @param open opening literal
   * @param close closing literal
   * @return each span, in order
   */
  public static List<String> htmlBetweenLine(
      final String html, // .
      final String open, // .
      final String close) {
    List<String> found = new ArrayList<String>();
    int from = 0;
    while (from < html.length()) {
      int openAt = indexOfIgnoreCase(html, open, from);
      if (openAt < 0) {
        break;
      }
      int closeAt = indexOfIgnoreCase(html, close, openAt + open.length());
      if (closeAt < 0) {
        break;
      }
      int newline = html.indexOf('\n', openAt);
      if (newline >= 0 && closeAt >= newline) {
        from = newline + 1;
        continue;
      }
      int end = closeAt + close.length();
      found.add(html.substring(openAt, end));
      from = end;
    }
    return found;
  }

  /**
   * Tags matching {@code <tag[^>]*>} , case-insensitive.
   *
   * @param html page text
   * @param tag tag name such as input
   * @return each opening tag, in order
   */
  public static List<String> htmlOpenTags(final String html, final String tag) {
    String open = "<" + tag;
    List<String> found = new ArrayList<String>();
    int from = 0;
    while (from < html.length()) {
      int openAt = indexOfIgnoreCase(html, open, from);
      if (openAt < 0) {
        break;
      }
      int gt = html.indexOf('>', openAt + open.length());
      if (gt < 0) {
        break;
      }
      found.add(html.substring(openAt, gt + 1));
      from = gt + 1;
    }
    return found;
  }

  /**
   * Greedy prefix spans through the closing literal.
   *
   * @param html page text
   * @param prefix literal that starts a match
   * @param marker literal that ends the greedy part
   * @param end literal that ends the match
   * @return each span, in order
   */
  public static List<String> htmlGreedy(
      final String html, // .
      final String prefix, // .
      final String marker, // .
      final String end) {
    List<String> found = new ArrayList<String>();
    int from = 0;
    int globalLastEnd = lastIndexBefore(html, end, 0, html.length());
    while (from < html.length()) {
      int start = indexOfIgnoreCase(html, prefix, from);
      if (start < 0) {
        break;
      }
      int prefixEnd = start + prefix.length();
      if (globalLastEnd < 0 || globalLastEnd + end.length() <= prefixEnd) {
        break;
      }
      int markerAt = lastIndexBefore(html, marker, prefixEnd, globalLastEnd);
      if (markerAt < 0 || markerAt + marker.length() > globalLastEnd) {
        break;
      }
      int endAt = indexOfIgnoreCase(html, end, markerAt + marker.length());
      if (endAt < 0) {
        break;
      }
      int stop = endAt + end.length();
      found.add(html.substring(start, stop));
      from = stop;
    }
    return found;
  }

  /**
   * Removes {@code <...>} the way a reluctant tag pattern does.
   *
   * @param html text that may contain tags
   * @return the text with those tags removed
   */
  static String stripTags(final String html) {
    StringBuilder out = new StringBuilder(html.length());
    int index = 0;
    while (index < html.length()) {
      int lt = html.indexOf('<', index);
      if (lt < 0) {
        out.append(html, index, html.length());
        break;
      }
      int gt = html.indexOf('>', lt + 1);
      if (gt < 0) {
        out.append(html, index, html.length());
        break;
      }
      out.append(html, index, lt);
      index = gt + 1;
    }
    return out.toString();
  }

  private static int indexOfIgnoreCase(
      final String text, // .
      final String needle, // .
      final int from) {
    int start = from;
    if (start < 0) {
      start = 0;
    }
    int last = text.length() - needle.length();
    for (int index = start; index <= last; index++) {
      if (regionEqualsIgnoreCase(text, index, needle)) {
        return index;
      }
    }
    return -1;
  }

  private static int lastIndexBefore(
      final String text, final String needle, final int from, final int limit) {
    int begin = from;
    if (begin < 0) {
      begin = 0;
    }
    int end = limit;
    if (end > text.length()) {
      end = text.length();
    }
    int found = -1;
    int index = begin;
    while (index >= 0 && index + needle.length() <= end) {
      int at = indexOfIgnoreCase(text, needle, index);
      if (at < 0 || at + needle.length() > end) {
        break;
      }
      found = at;
      index = at + 1;
    }
    return found;
  }

  private static boolean regionEqualsIgnoreCase(
      final String text, final int offset, final String needle) {
    if (offset < 0 || offset + needle.length() > text.length()) {
      return false;
    }
    for (int index = 0; index < needle.length(); index++) {
      char left = text.charAt(offset + index);
      char right = needle.charAt(index);
      if (left != right && asciiLower(left) != asciiLower(right)) {
        return false;
      }
    }
    return true;
  }

  private static char asciiLower(final char character) {
    if (character >= 'A' && character <= 'Z') {
      return (char) (character + ('a' - 'A'));
    }
    return character;
  }

  private String cellText(final String cell) {
    int gt = cell.indexOf('>');
    int closeAt = indexOfIgnoreCase(cell, "</td>", gt + 1);
    return this.removeHTML(cell.substring(gt + 1, closeAt));
  }

  ArrayList<String[]> rowsOfFirstTable(final String html, final int width) {
    ArrayList<String[]> rows = new ArrayList<String[]>();
    List<String> tables = htmlElements(html, "table");
    if (tables.isEmpty()) {
      return rows;
    }
    for (String rowHtml : htmlElements(tables.get(0), "tr")) {
      String[] cells = new String[width];
      for (int index = 0; index < width; index++) {
        cells[index] = "";
      }
      int count = 0;
      for (String cell : htmlElements(rowHtml, "td")) {
        cells[count] = this.cellText(cell);
        count++;
      }
      rows.add(cells);
    }
    return rows;
  }

  /**
   * Get instance.
   *
   * @return result
   */
  public static WebHelper getInstance() {
    if (WebHelper.instance == null) {
      WebHelper.instance = new WebHelper();
    }

    return WebHelper.instance;
  }

  /**
   * Get pac1.
   *
   * @return result
   */
  public int getPac1() {
    return pac1;
  }

  /**
   * Get pac2.
   *
   * @return result
   */
  public int getPac2() {
    return pac2;
  }

  /**
   * Get pac3.
   *
   * @return result
   */
  public int getPac3() {
    return pac3;
  }

  /**
   * Get challenge.
   *
   * @return result
   */
  public int getChallenge() {
    return challenge;
  }

  /**
   * Get reg number.
   *
   * @return result
   */
  public String getRegNumber() {
    return regNumber;
  }

  /**
   * Get payment types.
   *
   * @return result
   */
  public String[] getPaymentTypes() {
    String[] types = new String[this.paymentTypes.size()];

    for (int y = 0; y < this.paymentTypes.size(); y++) {
      types[y] = this.paymentTypes.get(y);
    }

    return types;
  }

  /**
   * Get payment from.
   *
   * @return result
   */
  public String[] getPaymentFrom() {
    String[] fromAccounts = new String[this.paymentFrom.size()];

    for (int y = 0; y < this.paymentFrom.size(); y++) {
      fromAccounts[y] = this.paymentFrom.get(y);
    }

    return fromAccounts;
  }

  /**
   * Get payment to.
   *
   * @return result
   */
  public String[] getPaymentTo() {
    String[] toAccounts = new String[this.paymentTo.size()];

    for (int y = 0; y < this.paymentTo.size(); y++) {
      toAccounts[y] = this.paymentTo.get(y);
    }

    return toAccounts;
  }

  /**
   * Get payment types selected.
   *
   * @return result
   */
  public String getPaymentTypesSelected() {
    return this.paymentTypesSelected;
  }

  /**
   * Get payment from selected.
   *
   * @return result
   */
  public String getPaymentFromSelected() {
    return this.paymentFromSelected;
  }

  /**
   * Get payment to selected.
   *
   * @return result
   */
  public String getPaymentToSelected() {
    return this.paymentToSelected;
  }

  /**
   * Get quick pay pac digit.
   *
   * @return result
   */
  public String getQuickPayPacDigit() {
    return this.quickPayPacDigit + "";
  }
}
