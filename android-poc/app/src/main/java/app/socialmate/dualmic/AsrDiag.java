package app.socialmate.dualmic;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 现场链路观测（P0-1）：只记计数与时钟，不记原文、不记音频、不记令牌与签名 URL。
 *
 * 串联点：实际路由（direct/gateway）→ 采集帧 → 发送队列 → 补发 → 上游批次与返回码 →
 * 定稿 → 写盘 → 页面接收 → 翻译结果 → 停止原因。
 *
 * 用法：AsrDiag.get().setEnabled(true).setSink(...)；每 10 秒调用一次 summary(mono)，
 * 异常分支调用 anomaly(...)。无额外线程、无队列堆积、字符串只在真正输出时拼接。
 */
public final class AsrDiag {

    public interface Sink { void line(String s); }

    public enum Stop { USER, WS_LOST, RECONNECT_FAILED, ROLLOVER_FAILED, AUTH, CONFIG, APP_EXIT, UNKNOWN }

    private static final class TrackStat {
        long frames;
        long frameBytes;
        int queueDepthMax;
        long resent;
        long finals;
        long chars;
        long lastFinalMono = Long.MIN_VALUE;
        long gapMaxMs;
    }

    private static final int MAX_TRACKS = 16;
    private static final int MAX_GENS = 64;

    private static final AsrDiag INSTANCE = new AsrDiag();

    public static AsrDiag get() { return INSTANCE; }

    private final Map<String, TrackStat> tracks = new LinkedHashMap<String, TrackStat>(16, 0.75f, false) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, TrackStat> e) { return size() > MAX_TRACKS; }
    };
    private final ArrayDeque<String> gens = new ArrayDeque<>();
    private final ArrayDeque<String> anomalies = new ArrayDeque<>();

    private volatile boolean enabled = false;
    private volatile Sink sink = null;

    private String recId = "";
    private String route = "";
    private int genSeq = 0;
    private int gen = 0;
    private long lastSummaryMono = 0L;
    private Stop stop = null;

    private long winFrames, winUpstreamBatches, winUpstreamEvents, winFinals, winArchiveOk, winArchiveFail,
            winResent, winPagePushed, winTrOk, winTrFail;
    private long trMsSum, trMsMax, trMsCount;
    private int lastUpstreamCode = 0;

    private AsrDiag() {}

    public AsrDiag setEnabled(boolean on) {
        if (!on) {
            synchronized (this) {
                anomalies.clear();
                gens.clear();
                winFrames = winUpstreamBatches = winUpstreamEvents = winFinals = 0;
            }
        }
        enabled = on;
        return this;
    }

    public boolean enabled() { return enabled; }

    public AsrDiag setSink(Sink s) { sink = s; return this; }

    /** 匿名录制 ID：只保留 8 位十六进制指纹，不含设备 ID / 号码 / 路径。 */
    public synchronized String startRecording(String anonymousSeed) {
        String seed = anonymousSeed == null ? "" : anonymousSeed;
        int h = 0x811c9dc5;
        for (int i = 0; i < seed.length(); i++) { h ^= seed.charAt(i); h *= 0x01000193; }
        recId = String.format("%08x", h & 0xffffffffL);
        genSeq = 0;
        gen = ++genSeq;
        tracks.clear();
        gens.clear();
        gens.add("g" + gen);
        stop = null;
        lastSummaryMono = 0L;
        winFrames = winUpstreamBatches = winUpstreamEvents = winFinals = winArchiveOk = winArchiveFail = 0;
        winResent = winPagePushed = winTrOk = winTrFail = 0;
        trMsSum = trMsMax = trMsCount = 0;
        return recId;
    }

    public synchronized String recId() { return recId; }

    public synchronized int gen() { return gen; }

    /** 实际路由：direct-cloud / local-gateway / mac-relay。 */
    public synchronized void route(String r) {
        route = r == null ? "" : r;
        if (enabled) emit("route=" + route);
    }

    /** 新建连接（含轮换与重连），代次自增并保留最近 64 个。 */
    public synchronized int connOpen(String track) {
        gen = ++genSeq;
        gens.add("g" + gen);
        while (gens.size() > MAX_GENS) gens.pollFirst();
        if (enabled) emit("connOpen gen=" + gen + " track=" + nz(track));
        return gen;
    }

    public synchronized void connClose(String track, String reason) {
        if (enabled) emit("connClose gen=" + gen + " track=" + nz(track) + " reason=" + nz(reason));
    }

    public synchronized void captured(String track, int bytes) {
        if (!enabled) return;
        TrackStat t = stat(track);
        t.frames++;
        t.frameBytes += Math.max(0, bytes);
        winFrames++;
    }

    public synchronized void queued(String track, int depth) {
        if (!enabled) return;
        TrackStat t = stat(track);
        if (depth > t.queueDepthMax) t.queueDepthMax = depth;
    }

    public synchronized void resent(String track, int frames) {
        if (!enabled || frames <= 0) return;
        stat(track).resent += frames;
        winResent += frames;
    }

    public synchronized void upstream(int batchEvents, int code) {
        if (!enabled) return;
        if (batchEvents > 0) { winUpstreamBatches++; winUpstreamEvents += batchEvents; }
        lastUpstreamCode = code;
        if (code != 0 && code != 1000 && code != 1011) anomaly("upstream code=" + code + " gen=" + gen);
    }

    public synchronized void finalEvent(String track, long offsetMs, int chars) {
        if (!enabled) return;
        TrackStat t = stat(track);
        long mono = System.nanoTime() / 1000000L;
        if (t.lastFinalMono != Long.MIN_VALUE) {
            long gap = mono - t.lastFinalMono;
            if (gap > t.gapMaxMs) t.gapMaxMs = gap;
            if (gap >= 15000L) anomaly("final gap=" + gap + "ms track=" + nz(track) + " offset=" + offsetMs);
        }
        t.lastFinalMono = mono;
        t.finals++;
        t.chars += Math.max(0, chars);
        winFinals++;
    }

    public synchronized void archived(boolean ok, int bytes) {
        if (!enabled) return;
        if (ok) winArchiveOk++; else winArchiveFail++;
    }

    public synchronized void pagePushed(int n) {
        if (!enabled || n <= 0) return;
        winPagePushed += n;
    }

    /** 翻译结果：dir 只用 zh/en/mixed，不记录任何正文。 */
    public synchronized void translate(String dir, boolean ok, String code, long ms) {
        if (!enabled) return;
        if (ok) winTrOk++;
        else { winTrFail++; anomaly("translate fail dir=" + nz(dir) + " code=" + nz(code)); }
        if (ms >= 0) { trMsSum += ms; trMsCount++; if (ms > trMsMax) trMsMax = ms; }
    }

    public synchronized void stop(Stop s) {
        stop = s;
        if (enabled) emit("stop reason=" + (s == null ? "UNKNOWN" : s.name()));
    }

    /** 每 10 秒最多输出一次；窗口内没有事件返回 null。 */
    public synchronized String summary(long monoMs) {
        if (!enabled) return null;
        if (lastSummaryMono == 0L) { lastSummaryMono = monoMs; return null; }
        if (monoMs - lastSummaryMono < 10000L) return null;
        lastSummaryMono = monoMs;
        long avg = trMsCount == 0 ? -1 : trMsSum / trMsCount;
        StringBuilder sb = new StringBuilder(160);
        sb.append("diag sum rec=").append(recId.isEmpty() ? "-" : recId)
          .append(" route=").append(route.isEmpty() ? "-" : route)
          .append(" gen=").append(gen)
          .append(" frames=").append(winFrames)
          .append(" finals=").append(winFinals)
          .append(" upBatches=").append(winUpstreamBatches)
          .append(" upEvents=").append(winUpstreamEvents)
          .append(" lastCode=").append(lastUpstreamCode)
          .append(" resent=").append(winResent)
          .append(" archOk=").append(winArchiveOk)
          .append(" archFail=").append(winArchiveFail)
          .append(" page=").append(winPagePushed)
          .append(" trOk=").append(winTrOk)
          .append(" trFail=").append(winTrFail)
          .append(" trAvg=").append(avg)
          .append(" trMax=").append(trMsMax);
        winFrames = winUpstreamBatches = winUpstreamEvents = winFinals = winArchiveOk = winArchiveFail = 0;
        winResent = winPagePushed = winTrOk = winTrFail = 0;
        trMsSum = trMsMax = trMsCount = 0;
        while (!anomalies.isEmpty()) sb.append(" | ").append(anomalies.pollFirst());
        emit(sb.toString());
        return sb.toString();
    }

    /** 异常即时输出（受开关与条数上限约束）。 */
    public synchronized void anomaly(String what) {
        if (!enabled) return;
        String line = "diag !! rec=" + (recId.isEmpty() ? "-" : recId) + " gen=" + gen + " " + nz(what);
        if (anomalies.size() < 8) anomalies.add(nz(what));
        emit(line);
    }

    public synchronized String trackStat(String track) {
        TrackStat t = tracks.get(track);
        if (t == null) return "none";
        return "frames=" + t.frames + " bytes=" + t.frameBytes + " qMax=" + t.queueDepthMax
                + " resent=" + t.resent + " finals=" + t.finals + " chars=" + t.chars
                + " gapMax=" + t.gapMaxMs + "ms";
    }

    public synchronized int trackCount() { return tracks.size(); }

    public synchronized int genCount() { return gens.size(); }

    public synchronized String stopReason() { return stop == null ? "" : stop.name(); }

    private TrackStat stat(String track) {
        String k = nz(track);
        TrackStat t = tracks.get(k);
        if (t == null) { t = new TrackStat(); tracks.put(k, t); }
        return t;
    }

    private void emit(String line) {
        Sink s = sink;
        if (s != null) { try { s.line(line); } catch (RuntimeException ignored) { } }
    }

    private static String nz(String s) { return s == null || s.isEmpty() ? "-" : s; }
}
