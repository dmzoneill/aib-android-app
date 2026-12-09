package android.os;

/** Stand-in countdown so unit tests can compile without the Android SDK. */
public abstract class CountDownTimer {
  /**
   * Records the durations and does not schedule work.
   *
   * @param millisInFuture unused duration
   * @param countDownInterval unused interval
   */
  public CountDownTimer(
      final long millisInFuture, // .
      final long countDownInterval) {
    super();
  }

  /**
   * Unused tick callback.
   *
   * @param millisUntilFinished remaining time
   */
  public abstract void onTick(long millisUntilFinished);

  /** Unused finish callback. */
  public abstract void onFinish();

  /**
   * Returns this timer without starting it.
   *
   * @return this timer
   */
  public final CountDownTimer start() {
    return this;
  }

  /** Does nothing. */
  public final void cancel() {
    return;
  }
}
