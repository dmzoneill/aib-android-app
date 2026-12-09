package android.os;

/** Stand-in looper so unit tests can compile without the Android SDK. */
public final class Looper {
  private Looper() {
    super();
  }

  /** Does nothing. */
  public static void prepare() {
    return;
  }
}
