/**
 * 高并发点赞压力测试
 *
 * 用法: node load_test.js
 *
 * 测试 1：20个用户同时点赞同一帖子（无重复用户）
 * 测试 2：20个用户各发2次并发请求（测试悲观锁）
 * 测试 3：全部取消点赞
 */

const http = require('http');

const POST_ID = 2;
const USER_COUNT = 20;

const GREEN = '\x1b[32m';
const RED = '\x1b[31m';
const YELLOW = '\x1b[33m';
const CYAN = '\x1b[36m';
const BLUE = '\x1b[34m';
const RESET = '\x1b[0m';

function log(msg, color = '') {
  console.log(`${color}[${new Date().toLocaleTimeString()}] ${msg}${RESET}`);
}

function request(method, apiPath, body = null, token = null) {
  return new Promise((resolve, reject) => {
    const options = {
      hostname: 'localhost',
      port: 8080,
      path: '/api' + apiPath,
      method,
      headers: { 'Content-Type': 'application/json' },
      timeout: 5000,
    };
    if (token) options.headers['Authorization'] = `Bearer ${token}`;

    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => (data += chunk));
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, data: JSON.parse(data) });
        } catch {
          resolve({ status: res.statusCode, data: null, raw: data.substring(0, 200) });
        }
      });
    });
    req.on('error', (err) => resolve({ status: 0, data: null, error: err.message }));
    req.on('timeout', () => { req.destroy(); resolve({ status: 0, data: null, error: 'timeout' }); });
    if (body) req.write(JSON.stringify(body));
    req.end();
  });
}

async function registerUser(i) {
  const username = `loadtest_${i}`;
  const res = await request('POST', '/auth/register', {
    username, password: '123456', nickname: `负载测试${i}`,
  });
  if (res.data && res.data.code === 200) {
    return { username, token: res.data.data.token, id: res.data.data.user.id };
  }
  const loginRes = await request('POST', '/auth/login', { username, password: '123456' });
  if (loginRes.data && loginRes.data.code === 200) {
    return { username, token: loginRes.data.data.token, id: loginRes.data.data.user.id };
  }
  return null;
}

async function setupUsers() {
  log(`正在创建/登录 ${USER_COUNT} 个测试用户...`, CYAN);
  const users = [];
  for (let i = 1; i <= USER_COUNT; i++) {
    const u = await registerUser(i);
    if (u) users.push(u);
  }
  log(`共获取 ${users.length} 个有效用户`, CYAN);
  return users;
}

async function singleLike(token) {
  const start = Date.now();
  const res = await request('POST', `/posts/${POST_ID}/like`, null, token);
  const elapsed = Date.now() - start;
  return {
    ok: res.status === 200 && res.data && res.data.code === 200,
    elapsed,
    liked: res.data?.data?.liked,
    likeCount: res.data?.data?.likeCount,
    status: res.status,
    error: res.error || null,
    raw: res.raw || null,
  };
}

function printStats(label, results, globalElapsed, totalRequests) {
  const success = results.filter((r) => r.ok);
  const errors = results.filter((r => !r.ok));
  const times = success.map((r) => r.elapsed).sort((a, b) => a - b);

  const avgTime = times.length ? (times.reduce((a, b) => a + b, 0) / times.length).toFixed(2) : 'N/A';
  const minTime = times.length ? times[0] : 'N/A';
  const maxTime = times.length ? times[times.length - 1] : 'N/A';
  const p50 = times.length ? times[Math.floor(times.length * 0.5)] : 'N/A';
  const p95 = times.length ? times[Math.floor(times.length * 0.95)] : 'N/A';
  const p99 = times.length ? times[Math.floor(times.length * 0.99)] : 'N/A';
  const qps = globalElapsed > 0 ? ((totalRequests / globalElapsed) * 1000).toFixed(2) : 'N/A';

  log(`\n${label} 结果:`, YELLOW);
  console.log(`  总请求数:    ${totalRequests}`);
  console.log(`  成功:         ${GREEN}${success.length}${RESET}`);
  console.log(`  失败:         ${errors.length > 0 ? RED : ''}${errors.length}${errors.length > 0 ? RESET : ''}`);
  console.log(`  总耗时:       ${globalElapsed}ms`);
  console.log(`  QPS:          ${qps}/s`);
  console.log(`  平均耗时:     ${avgTime}ms`);
  console.log(`  最小耗时:     ${minTime}ms`);
  console.log(`  最大耗时:     ${maxTime}ms`);
  console.log(`  P50:          ${p50}ms`);
  console.log(`  P95:          ${p95}ms`);
  console.log(`  P99:          ${p99}ms`);

  if (errors.length > 0) {
    errors.slice(0, 3).forEach((e) => {
      if (e.error) console.log(`  ${RED}连接错误: ${e.error}${RESET}`);
      else console.log(`  ${RED}解析失败: status=${e.status}, raw=${e.raw}${RESET}`);
    });
    if (errors.length > 3) console.log(`  ${RED}... 还有 ${errors.length - 3} 个失败${RESET}`);
  }

  return { success: success.length, errors: errors.length, qps, avgTime, p50, p95 };
}

async function runTest(users, label, concurrentCount) {
  const tokens = [];
  for (let i = 0; i < concurrentCount; i++) {
    tokens.push(users[i % users.length].token);
  }

  log(`\n========== ${label} ==========`, BLUE);
  log(`发送 ${concurrentCount} 个并发请求...`, CYAN);

  const globalStart = Date.now();
  const settled = await Promise.allSettled(
    tokens.map((token) => singleLike(token))
  );
  const globalElapsed = Date.now() - globalStart;

  const results = [];
  let rejectedCount = 0;
  for (const s of settled) {
    if (s.status === 'fulfilled') results.push(s.value);
    else rejectedCount++;
  }

  const stats = printStats(label, results, globalElapsed, concurrentCount - rejectedCount);
  if (rejectedCount > 0) log(`Promise rejected: ${rejectedCount}`, RED);

  // 查看最终 likeCount
  const detailRes = await request('GET', `/posts/${POST_ID}`);
  const finalLikeCount = (detailRes.data?.data?.likeCount) ?? 'N/A';
  console.log(`  最终 likeCount: ${finalLikeCount}`);

  // 恢复现场：取消所有测试用户的点赞
  log('清理：取消所有测试用户的点赞...', CYAN);
  await Promise.allSettled(users.map((u) => request('POST', `/posts/${POST_ID}/like`, null, u.token)));
  const resetRes = await request('GET', `/posts/${POST_ID}`);
  const resetCount = (resetRes.data?.data?.likeCount) ?? 'N/A';
  console.log(`  清理后 likeCount: ${resetCount}`);

  return { ...stats, finalLikeCount };
}

async function main() {
  log('=== Vibe Forum 高并发点赞压力测试 ===', GREEN);
  log(`目标帖子: POST_ID=${POST_ID}`, CYAN);
  log(`测试用户数: ${USER_COUNT}`, CYAN);

  const users = await setupUsers();
  if (users.length < 2) { log('测试用户不足', RED); return; }

  // 测试 1：20个用户各点1次（无重复）
  await runTest(users, `测试1: ${Math.min(20, users.length)}个用户并发点赞`, Math.min(20, users.length));

  // 测试 2：40次请求（20个用户各发2次，测试同一用户并发）
  await runTest(users, `测试2: ${Math.min(20, users.length)}个用户各2次请求`, Math.min(40, users.length * 2));

  // 测试 3：全量请求
  await runTest(users, `测试3: ${Math.min(50, users.length * 3)}个并发请求`, Math.min(50, users.length * 3));

  log(`\n========== 全部测试完成 ==========`, GREEN);
}

main().catch(console.error);