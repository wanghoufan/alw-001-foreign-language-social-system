import test from 'node:test';
import assert from 'node:assert/strict';
import WebSocket from 'ws';
import { createAsrBridgeServer } from '../src/server.js';
import { closeWebSocket, silentLogger } from '../test-support/helpers.js';

function captureLogger() {
  const lines = [];
  const log = (m) => lines.push(String(m));
  return { lines, logger: { info: log, warn: log, error: log, debug: () => {} } };
}

function openSocket(url) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(url);
    ws.once('open', () => resolve(ws));
    ws.once('error', reject);
  });
}

test('中继观测：10 秒汇总行含会话/帧/事件/关闭码，且不含任何文本', async () => {
  const { lines, logger } = captureLogger();
  const server = await createAsrBridgeServer({
    env: { ASR_FORCE_MOCK: '1', ASR_DIAG: '1', ASR_DIAG_INTERVAL_MS: '60' },
    logger,
    host: '127.0.0.1',
    port: 0,
  });
  const ws = await openSocket(`${server.url}?track=mix&rate=16000&channels=1`);
  const pcm = Buffer.alloc(3200);           // 0.1 秒 16k/mono
  for (let i = 0; i < 5; i++) ws.send(pcm);
  await new Promise((r) => setTimeout(r, 250));
  await closeWebSocket(ws);
  await new Promise((r) => setTimeout(r, 120));

  const sums = lines.filter((l) => l.includes('[asr-diag] sum'));
  assert.ok(sums.length >= 1, '未产生汇总行: ' + lines.join(' | '));
  const line = sums[sums.length - 1];
  assert.match(line, /sessions=1\/1/, '会话开/关计数不对: ' + line);
  assert.match(line, /frames=\d+/, '缺入帧计数: ' + line);
  assert.match(line, /close=1005|close=1000|close=\d+:\d+/, '缺关闭码: ' + line);
  assert.ok(!/[\u4e00-\u9fa5]/.test(line), '汇总行出现中文（可能夹带文本）: ' + line);

  await server.close();
});

test('中继观测：ASR_DIAG=0 时不输出汇总行', async () => {
  const { lines, logger } = captureLogger();
  const server = await createAsrBridgeServer({
    env: { ASR_FORCE_MOCK: '1', ASR_DIAG: '0', ASR_DIAG_INTERVAL_MS: '60' },
    logger,
    host: '127.0.0.1',
    port: 0,
  });
  const ws = await openSocket(`${server.url}?track=mix&rate=16000&channels=1`);
  ws.send(Buffer.alloc(3200));
  await new Promise((r) => setTimeout(r, 250));
  await closeWebSocket(ws);
  assert.equal(lines.filter((l) => l.includes('[asr-diag] sum')).length, 0);
  await server.close();
});
