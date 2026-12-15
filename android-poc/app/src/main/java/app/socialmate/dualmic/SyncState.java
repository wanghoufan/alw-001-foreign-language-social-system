package app.socialmate.dualmic;

/**
 * 上传同步的状态分类：把「未配对 / 令牌预热 / 网络不可达 / 401 / 403 / 配置缺失 / 可用」分开。
 *
 * 现象背景：现场 state.json 只有 configMissing=true、lastErrorCode=CONFIG，
 * 页面对用户只说「未同步」，分不清是没配对、令牌还没热、网断了，还是服务端拒绝。
 * 这里给出单一分类入口，发请求之前就能拿到结论（CONFIG/UNPAIRED/WARMING 不需要真的发请求）。
 */
public final class SyncState {

    public enum State { UNPAIRED, WARMING, OFFLINE, UNAUTHORIZED, FORBIDDEN, CONFIG, READY }

    private SyncState() {}

    /**
     * @param endpointConfigured 归档地址与令牌来源是否都有值
     * @param paired             本机是否已完成设备配对（设备 ID + 密钥）
     * @param tokenReady         是否有可用的短期访问令牌
     * @param networkReachable   最近一次探测网络是否可达（无探测时传 true）
     * @param lastHttpStatus     最近一次请求的 HTTP 状态；0 表示还没发过请求
     */
    public static State classify(boolean endpointConfigured, boolean paired, boolean tokenReady,
                                 boolean networkReachable, int lastHttpStatus) {
        if (lastHttpStatus == 401) return State.UNAUTHORIZED;
        if (lastHttpStatus == 403) return State.FORBIDDEN;
        if (!endpointConfigured) return State.CONFIG;
        if (!paired && !tokenReady) return State.UNPAIRED;
        if (!tokenReady) return State.WARMING;
        if (!networkReachable) return State.OFFLINE;
        if (lastHttpStatus >= 500) return State.OFFLINE;
        return State.READY;
    }

    /** 发请求前的判定：只有 READY 才发；其余状态先把原因说出来。 */
    public static boolean shouldSend(State s) {
        return s == State.READY;
    }

    /** 是否值得稍后自动重试（不需要用户操作）。 */
    public static boolean retryable(State s) {
        return s == State.WARMING || s == State.OFFLINE;
    }

    public static String code(State s) {
        switch (s) {
            case UNPAIRED: return "UNPAIRED";
            case WARMING: return "TOKEN_WARMING";
            case OFFLINE: return "OFFLINE";
            case UNAUTHORIZED: return "HTTP_401";
            case FORBIDDEN: return "HTTP_403";
            case CONFIG: return "CONFIG";
            default: return "READY";
        }
    }

    public static String message(State s) {
        switch (s) {
            case UNPAIRED: return "本机未配对，不会上传（不影响继续录音）";
            case WARMING: return "令牌预热中，稍后自动上传";
            case OFFLINE: return "网络不可达，已存本机，恢复后上传";
            case UNAUTHORIZED: return "401 未授权，需要重新配对";
            case FORBIDDEN: return "403 被拒绝，不再自动重试";
            case CONFIG: return "上传配置缺失，已在发请求前阻断";
            default: return "已连接，可上传";
        }
    }
}