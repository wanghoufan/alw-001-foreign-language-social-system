package app.socialmate.dualmic;

/**
 * 录制时间轴：把「单调时钟」映射成「本轮录制偏移」，跨轮换/重连保持累计。
 *
 * 与计费时钟严格分离：计费只用 {@link #settleBilling(long)} 累加，轮换/重连不会改动计费。
 * 之前 rolloverClients 用 roundElapsedMs + (now - sessionStartMs) 并在结尾重设 sessionStartMs，
 * 而 roundElapsedMs 只在结算时前进，导致连续轮换的偏移反复回到 300/300/300；
 * reconnectTrack 直接用 (now - sessionStartMs)，轮换后重连还会把偏移拉回接近 0。
 * 这里把「本轮累计偏移」与「本段起点」分开记账，两处都只做一次累加。
 */
public final class TimelineClock {

    private long baseMs = 0L;        // 当前段起点对应的本轮录制偏移
    private long segStartMono = 0L;  // 当前段起点的单调时钟
    private long billingMs = 0L;     // 计费时钟（只由结算推进）
    private boolean started = false;

    public synchronized void startAt(long monoMs) {
        baseMs = 0L;
        segStartMono = monoMs;
        billingMs = 0L;
        started = true;
    }

    public synchronized boolean started() {
        return started;
    }

    /** 任一时刻对应的本轮录制偏移；单调时钟回退时夹到 0，不产生负偏移。 */
    public synchronized long recordingAt(long monoMs) {
        if (!started) return 0L;
        long delta = monoMs - segStartMono;
        if (delta < 0L) delta = 0L;
        return baseMs + delta;
    }

    /** 轮换：新连接从当前录制偏移继续。 */
    public synchronized long rolloverAt(long monoMs) {
        long now = recordingAt(monoMs);
        baseMs = now;
        segStartMono = monoMs;
        return now;
    }

    /** 重连：与轮换同一语义，但保留累计量（旧实现会忽略 timeOffsetMs）。 */
    public synchronized long reconnectAt(long monoMs) {
        return rolloverAt(monoMs);
    }

    /** 暂停：冻结当前录制偏移，暂停期间不推进。 */
    public synchronized long pauseAt(long monoMs) {
        long now = recordingAt(monoMs);
        baseMs = now;
        segStartMono = monoMs;
        return now;
    }

    /** 恢复：从冻结处继续，暂停时长不计入录制偏移。 */
    public synchronized void resumeAt(long monoMs) {
        segStartMono = monoMs;
    }

    /** 计费结算：只影响 billing，不影响录制偏移。 */
    public synchronized void settleBilling(long elapsedMs) {
        if (elapsedMs > 0L) billingMs += elapsedMs;
    }

    public synchronized long billing() {
        return billingMs;
    }
}