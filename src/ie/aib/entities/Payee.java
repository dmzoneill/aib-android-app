package ie.aib.entities;

import ie.aib.web.WebHelper;

/** A saved payee, including the tokens scraped from its option forms. */
public final class Payee {
  /** Quote-separated value on a hidden input with type, name, and value. */
  private static final int QUOTED_VALUE = 5;

  /** Payee display name. */
  private String name;

  /** Payment type label. */
  private String paymentType;

  /** Payee reference. */
  private String referenceNumber;

  /** Sort code. */
  private String nsc;

  /** Account number. */
  private String accountNumber;

  /** Token posted when amending the payee. */
  private String ammendToken;

  /** Bill key posted when amending the payee. */
  private String ammendBillkey;

  /** Bill type posted when amending the payee. */
  private String ammendBillType;

  /** Token posted when deleting the payee. */
  private String deleteToken;

  /** Bill key posted when deleting the payee. */
  private String deleteBillkey;

  /** Bill type posted when deleting the payee. */
  private String deleteBillType;

  /** Token posted when selecting the payee. */
  private String selectToken;

  /** Bill key of a payee that was deleted. */
  private String deletedBillkey;

  /**
   * Stores the visible fields and reads amend, delete, and select tokens.
   *
   * @param payeeName display name
   * @param kind payment type
   * @param reference reference number
   * @param sortCode sort code
   * @param account account number
   * @param options HTML fragment that holds the option forms
   */
  public Payee(
      final String payeeName,
      final String kind,
      final String reference,
      final String sortCode,
      final String account,
      final String options) {
    this.name = payeeName;
    this.paymentType = kind;
    this.referenceNumber = reference;
    this.nsc = sortCode;
    this.accountNumber = account;

    int count = 0;
    for (String form : WebHelper.htmlElements(options, "form")) {
      for (String input : WebHelper.htmlOpenTags(form, "input")) {
        if (count == 0) {
          readAmend(input);
        }
        if (count == 1) {
          readDelete(input);
        }
        if (count == 2) {
          readSelect(input);
        }
      }
      count++;
    }
  }

  /**
   * Payee display name.
   *
   * @return the name
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the display name.
   *
   * @param value new name
   */
  public void setName(final String value) {
    this.name = value;
  }

  /**
   * Payment type label.
   *
   * @return the payment type
   */
  public String getPaymentType() {
    return paymentType;
  }

  /**
   * Replaces the payment type.
   *
   * @param value new payment type
   */
  public void setPaymentType(final String value) {
    this.paymentType = value;
  }

  /**
   * Payee reference.
   *
   * @return the reference
   */
  public String getReferenceNumber() {
    return referenceNumber;
  }

  /**
   * Replaces the reference.
   *
   * @param value new reference
   */
  public void setReferenceNumber(final String value) {
    this.referenceNumber = value;
  }

  /**
   * Sort code.
   *
   * @return the sort code
   */
  public String getNSC() {
    return nsc;
  }

  /**
   * Replaces the sort code.
   *
   * @param value new sort code
   */
  public void setNSC(final String value) {
    this.nsc = value;
  }

  /**
   * Account number.
   *
   * @return the account number
   */
  public String getAccountNumber() {
    return accountNumber;
  }

  /**
   * Replaces the account number.
   *
   * @param value new account number
   */
  public void setAccountNumber(final String value) {
    this.accountNumber = value;
  }

  /**
   * Token posted when amending the payee.
   *
   * @return the amend token
   */
  public String getAmmendToken() {
    return ammendToken;
  }

  /**
   * Replaces the amend token.
   *
   * @param value new amend token
   */
  public void setAmmendToken(final String value) {
    this.ammendToken = value;
  }

  /**
   * Bill key posted when amending the payee.
   *
   * @return the amend bill key
   */
  public String getAmmendBillkey() {
    return ammendBillkey;
  }

  /**
   * Replaces the amend bill key.
   *
   * @param value new amend bill key
   */
  public void setAmmendBillkey(final String value) {
    this.ammendBillkey = value;
  }

  /**
   * Bill type posted when amending the payee.
   *
   * @return the amend bill type
   */
  public String getAmmendBillType() {
    return ammendBillType;
  }

  /**
   * Replaces the amend bill type.
   *
   * @param value new amend bill type
   */
  public void setAmmendBillType(final String value) {
    this.ammendBillType = value;
  }

  /**
   * Token posted when deleting the payee.
   *
   * @return the delete token
   */
  public String getDeleteToken() {
    return deleteToken;
  }

  /**
   * Replaces the delete token.
   *
   * @param value new delete token
   */
  public void setDeleteToken(final String value) {
    this.deleteToken = value;
  }

  /**
   * Bill key posted when deleting the payee.
   *
   * @return the delete bill key
   */
  public String getDeleteBillkey() {
    return deleteBillkey;
  }

  /**
   * Replaces the delete bill key.
   *
   * @param value new delete bill key
   */
  public void setDeleteBillkey(final String value) {
    this.deleteBillkey = value;
  }

  /**
   * Bill type posted when deleting the payee.
   *
   * @return the delete bill type
   */
  public String getDeleteBillType() {
    return deleteBillType;
  }

  /**
   * Replaces the delete bill type.
   *
   * @param value new delete bill type
   */
  public void setDeleteBillType(final String value) {
    this.deleteBillType = value;
  }

  /**
   * Token posted when selecting the payee.
   *
   * @return the select token
   */
  public String getSelectToken() {
    return selectToken;
  }

  /**
   * Replaces the select token.
   *
   * @param value new select token
   */
  public void setSelectToken(final String value) {
    this.selectToken = value;
  }

  /**
   * Bill key of a payee that was deleted.
   *
   * @return the deleted bill key
   */
  public String getDeletedBillkey() {
    return deletedBillkey;
  }

  /**
   * Replaces the deleted bill key.
   *
   * @param value new deleted bill key
   */
  public void setDeletedBillkey(final String value) {
    this.deletedBillkey = value;
  }

  private void readAmend(final String input) {
    if (input.contains("Token")) {
      this.ammendToken = quoted(input);
    } else if (input.contains("billkey")) {
      this.ammendBillkey = quoted(input);
    } else if (input.contains("billtype")) {
      this.ammendBillkey = quoted(input);
    }
  }

  private void readDelete(final String input) {
    if (input.contains("Token")) {
      this.deleteToken = quoted(input);
    } else if (input.contains("billkey")) {
      this.deleteBillkey = quoted(input);
    } else if (input.contains("billtype")) {
      this.deleteBillType = quoted(input);
    }
  }

  private void readSelect(final String input) {
    if (input.contains("Token")) {
      this.deleteToken = quoted(input);
    } else if (input.contains("selectedBill")) {
      this.deleteBillkey = quoted(input);
    }
  }

  private static String quoted(final String input) {
    return input.split("\"")[QUOTED_VALUE];
  }
}
