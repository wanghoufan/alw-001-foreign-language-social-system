package app.socialmate.dualmic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 待传队列的投递计划：同一会话 ID 只投一次，已拿到 ack 的直接跳过。
 *
 * 背景：手机 outbox 里同一场会话可能存在多份同名/带副本后缀的文件
 * （重复导出、重命名副本、并发重试各留一份）。补传时若逐份上传，
 * 服务端会收到同 ID 多次，既浪费又让「已同步」计数虚高。
 */
public final class OutboxPlan {

    private OutboxPlan() {}

    /** 文件名 → 去重 ID：去掉 .json，再去掉 " (2)"、"-copy"、"_dup3" 这类副本后缀。 */
    public static String idOf(String fileName) {
        if (fileName == null) return "";
        String name = fileName;
        if (name.toLowerCase(Locale.ROOT).endsWith(".json")) name = name.substring(0, name.length() - 5);
        name = name.replaceAll("[ _-](copy|dup|副本)\\d*$", "");
        name = name.replaceAll("\\s*\\(\\d+\\)$", "");
        return name.trim();
    }

    /**
     * @param fileNames outbox 里的文件名（顺序即投递顺序）
     * @param acked     已经拿到 ack 的会话 ID
     * @return 实际需要上传的文件名，同一 ID 只保留第一个
     */
    public static List<String> plan(List<String> fileNames, Set<String> acked) {
        List<String> out = new ArrayList<>();
        if (fileNames == null) return out;
        Set<String> seen = new HashSet<>();
        for (String f : fileNames) {
            String id = idOf(f);
            if (id.isEmpty()) continue;
            if (acked != null && acked.contains(id)) continue;
            if (!seen.add(id)) continue;
            out.add(f);
        }
        return out;
    }
}
