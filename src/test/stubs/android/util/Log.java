package android.util;

/** Stand-in logger so unit tests can compile without the Android SDK. */
public final class Log {
  private Log() {
    super();
  }

  /**
   * Ignores an error line.
   *
   * @param tag unused log tag
   * @param message unused message
   * @return zero
   */
  public static int e(final String tag, final String message) {
    return 0;
  }
}
