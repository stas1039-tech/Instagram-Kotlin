<?php
declare(strict_types=1);

require_once __DIR__ . '/config.php';

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit;
}

function out($data, int $code = 200): void {
    http_response_code($code);
    echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}
function fail(string $msg, int $code = 400): void {
    out(['error' => $msg], $code);
}
function body(): array {
    $raw = file_get_contents('php://input');
    $d = json_decode((string) $raw, true);
    return is_array($d) ? $d : [];
}
/** Приводит 0/1 из MySQL к true/false для указанных ключей. */
function bools(array $row, array $keys): array {
    foreach ($keys as $k) {
        if (array_key_exists($k, $row)) {
            $row[$k] = (bool) $row[$k];
        }
    }
    return $row;
}
function uid(): string {
    return bin2hex(random_bytes(16));
}

/**
 * Защита от наплыва запросов: скользящее окно по IP (файловый счётчик).
 * При превышении лимита возвращает 429, чтобы сервер не падал под нагрузкой.
 */
function rate_limit(int $limit = 120, int $windowSec = 60): void {
    $ip = $_SERVER['REMOTE_ADDR'] ?? 'unknown';
    $dir = __DIR__ . '/data';
    if (!is_dir($dir)) {
        @mkdir($dir, 0775, true);
    }
    $file = $dir . '/' . md5($ip) . '.json';
    $fp = @fopen($file, 'c+');
    if ($fp === false) {
        return;
    }
    $times = [];
    if (flock($fp, LOCK_EX)) {
        $raw = (string) stream_get_contents($fp);
        $dec = json_decode($raw, true);
        $times = is_array($dec) ? $dec : [];
        $now = time();
        $times = array_values(array_filter($times, fn($t) => $t > $now - $windowSec));
        $times[] = $now;
        ftruncate($fp, 0);
        rewind($fp);
        fwrite($fp, json_encode($times));
        flock($fp, LOCK_UN);
    }
    fclose($fp);
    if (count($times) > $limit) {
        header('Retry-After: ' . $windowSec);
        out(['error' => 'Слишком много запросов. Попробуйте позже.'], 429);
    }
}

/**
 * Глобальный лимит: суммарный поток запросов со всех IP.
 * Защищает сервер от массового наплыва (когда много разных пользователей
 * одновременно). При превышении — 503.
 */
function global_rate_limit(int $limit = 600, int $windowSec = 60): void {
    $file = __DIR__ . '/data/_global.json';
    $fp = @fopen($file, 'c+');
    if ($fp === false) {
        return;
    }
    $window = intdiv(time(), $windowSec);
    $count = 0;
    if (flock($fp, LOCK_EX)) {
        $raw = (string) stream_get_contents($fp);
        $dec = json_decode($raw, true);
        $w = is_array($dec) && isset($dec['w']) ? (int) $dec['w'] : 0;
        $c = is_array($dec) && isset($dec['c']) ? (int) $dec['c'] : 0;
        if ($w !== $window) {
            $w = $window;
            $c = 0;
        }
        $c++;
        ftruncate($fp, 0);
        rewind($fp);
        fwrite($fp, json_encode(['w' => $w, 'c' => $c]));
        flock($fp, LOCK_UN);
        $count = $c;
    }
    fclose($fp);
    if ($count > $limit) {
        header('Retry-After: ' . $windowSec);
        out(['error' => 'Сервер перегружен. Попробуйте позже.'], 503);
    }
}

$action = $_GET['action'] ?? '';
$b = body();

global_rate_limit();
rate_limit();

try {
    $pdo = db();
} catch (Throwable $e) {
    fail('DB: ' . $e->getMessage(), 500);
}

switch ($action) {
    case 'install': action_install($pdo); break;
    case 'health': out(['ok' => true]); break;
    case 'users': action_users($pdo); break;
    case 'posts': action_posts($pdo); break;
    case 'stories': action_stories($pdo); break;
    case 'notifications': action_notifications($pdo); break;
    case 'comments': action_comments($pdo); break;
    case 'messages': action_messages($pdo); break;
    case 'login': action_login($pdo, $b); break;
    case 'signup': action_signup($pdo, $b); break;
    case 'like': action_like($pdo, $b); break;
    case 'save': action_save($pdo, $b); break;
    case 'follow': action_follow($pdo, $b); break;
    case 'comment': action_comment($pdo, $b); break;
    case 'send_message': action_send_message($pdo, $b); break;
    case 'create_post': action_create_post($pdo, $b); break;
    case 'mark_read': action_mark_read($pdo); break;
    default: fail('unknown action');
}

// ---------------------------------------------------------------- actions

function action_users(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, username, display_name AS displayName, bio, gradient_index AS gradientIndex,
                is_verified AS isVerified, is_following AS isFollowing, is_self AS isSelf,
                followers_count AS followersCount, following_count AS followingCount,
                posts_count AS postsCount
         FROM users ORDER BY username"
    )->fetchAll();
    $rows = array_map(fn($r) => bools($r, ['isVerified', 'isFollowing', 'isSelf']), $rows);
    out($rows);
}

function action_posts(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, user_id AS userId, type, gradient_index AS gradientIndex, caption, location,
                like_count AS likeCount, comment_count AS commentCount, created_at AS createdAt,
                is_liked AS isLiked, is_saved AS isSaved
         FROM posts ORDER BY created_at DESC"
    )->fetchAll();
    $rows = array_map(fn($r) => bools($r, ['isLiked', 'isSaved']), $rows);
    out($rows);
}

function action_stories(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, user_id AS userId, gradient_index AS gradientIndex, caption, created_at AS createdAt
         FROM stories ORDER BY created_at DESC"
    )->fetchAll();
    out($rows);
}

function action_notifications(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, type, actor_user_id AS actorUserId, post_id AS postId, text,
                created_at AS createdAt, is_read AS isRead
         FROM notifications ORDER BY created_at DESC"
    )->fetchAll();
    $rows = array_map(fn($r) => bools($r, ['isRead']), $rows);
    out($rows);
}

function action_comments(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, post_id AS postId, user_id AS userId, text, like_count AS likeCount,
                created_at AS createdAt
         FROM comments ORDER BY created_at DESC"
    )->fetchAll();
    out($rows);
}

function action_messages(PDO $pdo): void {
    $rows = $pdo->query(
        "SELECT id, thread_user_id AS threadUserId, from_me AS fromMe, text, created_at AS createdAt
         FROM messages ORDER BY created_at ASC"
    )->fetchAll();
    $rows = array_map(fn($r) => bools($r, ['fromMe']), $rows);
    out($rows);
}

function action_login(PDO $pdo, array $b): void {
    $username = trim((string) ($b['username'] ?? ''));
    if ($username === '') fail('username required');
    $st = $pdo->prepare(
        "SELECT id, username, display_name AS displayName, bio, gradient_index AS gradientIndex,
                is_verified AS isVerified, is_following AS isFollowing, is_self AS isSelf,
                followers_count AS followersCount, following_count AS followingCount,
                posts_count AS postsCount
         FROM users WHERE username = ? LIMIT 1"
    );
    $st->execute([$username]);
    $row = $st->fetch();
    if (!$row) fail('not found', 404);
    out(bools($row, ['isVerified', 'isFollowing', 'isSelf']));
}

function action_signup(PDO $pdo, array $b): void {
    $username = trim((string) ($b['username'] ?? ''));
    $display = trim((string) ($b['display_name'] ?? ''));
    if ($username === '') fail('username required');
    if ($display === '') $display = $username;
    $id = uid();
    $st = $pdo->prepare(
        "INSERT INTO users (id, username, display_name, gradient_index, is_self)
         VALUES (?, ?, ?, ?, 1)"
    );
    $st->execute([$id, $username, $display, mt_rand(0, 11)]);
    action_login($pdo, ['username' => $username]);
}

function action_like(PDO $pdo, array $b): void {
    $id = (string) ($b['post_id'] ?? '');
    if ($id === '') fail('post_id required');
    $pdo->prepare(
        "UPDATE posts SET is_liked = 1 - is_liked,
                like_count = like_count + CASE WHEN is_liked = 0 THEN 1 ELSE -1 END
         WHERE id = ?"
    )->execute([$id]);
    out(['ok' => true]);
}

function action_save(PDO $pdo, array $b): void {
    $id = (string) ($b['post_id'] ?? '');
    if ($id === '') fail('post_id required');
    $pdo->prepare("UPDATE posts SET is_saved = 1 - is_saved WHERE id = ?")->execute([$id]);
    out(['ok' => true]);
}

function action_follow(PDO $pdo, array $b): void {
    $id = (string) ($b['user_id'] ?? '');
    if ($id === '') fail('user_id required');
    $pdo->prepare(
        "UPDATE users SET is_following = 1 - is_following,
                followers_count = followers_count + CASE WHEN is_following = 0 THEN 1 ELSE -1 END
         WHERE id = ?"
    )->execute([$id]);
    out(['ok' => true]);
}

function action_comment(PDO $pdo, array $b): void {
    $postId = (string) ($b['post_id'] ?? '');
    $userId = (string) ($b['user_id'] ?? '');
    $text = trim((string) ($b['text'] ?? ''));
    if ($postId === '' || $userId === '' || $text === '') fail('post_id, user_id and text required');
    $st = $pdo->prepare(
        "INSERT INTO comments (id, post_id, user_id, text, created_at) VALUES (?, ?, ?, ?, ?)"
    );
    $st->execute([uid(), $postId, $userId, $text, (int) round(microtime(true) * 1000)]);
    $pdo->prepare("UPDATE posts SET comment_count = comment_count + 1 WHERE id = ?")->execute([$postId]);
    out(['ok' => true]);
}

function action_send_message(PDO $pdo, array $b): void {
    $thread = (string) ($b['thread_user_id'] ?? '');
    $text = trim((string) ($b['text'] ?? ''));
    if ($thread === '' || $text === '') fail('thread_user_id and text required');
    $st = $pdo->prepare(
        "INSERT INTO messages (id, thread_user_id, from_me, text, created_at) VALUES (?, ?, 1, ?, ?)"
    );
    $st->execute([uid(), $thread, $text, (int) round(microtime(true) * 1000)]);
    out(['ok' => true]);
}

function action_create_post(PDO $pdo, array $b): void {
    $userId = (string) ($b['user_id'] ?? '');
    $caption = trim((string) ($b['caption'] ?? ''));
    $gradient = (int) ($b['gradient_index'] ?? 0);
    $type = ($b['type'] ?? 'POST') === 'REEL' ? 'REEL' : 'POST';
    if ($userId === '') fail('user_id required');
    $id = uid();
    $pdo->prepare(
        "INSERT INTO posts (id, user_id, type, gradient_index, caption, created_at)
         VALUES (?, ?, ?, ?, ?, ?)"
    )->execute([$id, $userId, $type, $gradient, $caption, (int) round(microtime(true) * 1000)]);
    $pdo->prepare("UPDATE users SET posts_count = posts_count + 1 WHERE id = ?")->execute([$userId]);
    out(['ok' => true, 'id' => $id]);
}

function action_mark_read(PDO $pdo): void {
    $pdo->exec("UPDATE notifications SET is_read = 1 WHERE is_read = 0");
    out(['ok' => true]);
}

// ---------------------------------------------------------------- install

function action_install(PDO $pdo): void {
    $schema = (string) @file_get_contents(__DIR__ . '/schema.sql');
    foreach (array_filter(array_map('trim', explode(';', $schema))) as $stmt) {
        $pdo->exec($stmt);
    }
    $count = (int) $pdo->query("SELECT COUNT(*) FROM users")->fetchColumn();
    if ($count > 0) {
        out(['ok' => true, 'seeded' => false]);
    }
    seed($pdo);
    out(['ok' => true, 'seeded' => true]);
}

function seed(PDO $pdo): void {
    $now = (int) round(microtime(true) * 1000);
    $h = 3600000; // час в мс

    $users = [
        ['u_self', 'you', 'Ты', 'Мой клон Instagram • Триколор 🇷🇺', 0, 1, 0, 1, 1254, 482, 6],
        ['u1', 'moscow_life', 'Москва', 'Город, который не спит 🏙', 1, 1, 1, 0, 84300, 512, 2],
        ['u2', 'nevsky_photo', 'Невский Фотограф', 'Питер в объективе 📷', 2, 0, 1, 0, 12700, 890, 2],
        ['u3', 'taiga_travel', 'Тайга Трэвел', 'Дикая природа России 🌲', 3, 0, 1, 0, 45100, 130, 1],
        ['u4', 'kremlin_food', 'Кремлёвская Кухня', 'Рецепты со всей страны 🥘', 4, 0, 0, 0, 19800, 760, 1],
        ['u5', 'spb_art', 'Питерский Арт', 'Стрит-арт и галереи 🎨', 5, 1, 0, 0, 90200, 240, 1],
        ['u6', 'ural_rocks', 'Уральские Скалы', 'Горы и походы ⛰', 6, 0, 0, 0, 7600, 390, 1],
        ['u7', 'sochi_sun', 'Сочи Солнце', 'Море, пальмы, закаты 🌅', 7, 0, 1, 0, 33100, 610, 1],
    ];
    $insU = $pdo->prepare(
        "INSERT INTO users (id, username, display_name, bio, gradient_index, is_verified, is_following, is_self, followers_count, following_count, posts_count)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
    );
    foreach ($users as $u) $insU->execute($u);

    $posts = [
        ['p1', 'u_self', 'POST', 0, 'Мой первый пост в новом клоне! Триколор в сердце 🇷🇺 #триколор', 'Москва', 128, 2, $now - 2 * $h, 0, 0],
        ['p2', 'u_self', 'POST', 1, 'Вечерний город. Красота в деталях ✨', 'Москва-Сити', 96, 1, $now - 5 * $h, 0, 0],
        ['p3', 'u_self', 'REEL', 3, 'Минутка релакса под шум дождя 🌧 #reels', null, 340, 0, $now - 13 * $h, 0, 0],
        ['p4', 'u1', 'POST', 1, 'Красная площадь на рассвете 🌅 #москва', 'Москва', 12400, 2, $now - 3 * $h, 0, 0],
        ['p5', 'u1', 'REEL', 7, 'Ночная Москва за 30 секунд 🏙 #reels', null, 8900, 1, $now - 16 * $h, 0, 0],
        ['p6', 'u2', 'POST', 2, 'Дворы Петербурга — отдельная вселенная 📷', 'Санкт-Петербург', 4300, 1, $now - 4 * $h, 0, 0],
        ['p7', 'u3', 'POST', 3, 'Байкал. Тишина, которую слышно 🌲', 'Байкал', 7600, 1, $now - 6 * $h, 0, 0],
        ['p8', 'u4', 'POST', 4, 'Борщ по семейному рецепту 🥘 #еда', null, 2800, 1, $now - 8 * $h, 0, 0],
        ['p9', 'u5', 'POST', 6, 'Новый мурал на Лиговском 🎨', 'Санкт-Петербург', 6700, 1, $now - 11 * $h, 0, 0],
        ['p10', 'u6', 'REEL', 6, 'Восхождение на Маньпупунёр ⛰ #reels', null, 3900, 0, $now - 14 * $h, 0, 0],
        ['p11', 'u7', 'POST', 7, 'Закат на набережной 🌅', 'Сочи', 2100, 1, $now - 18 * $h, 0, 0],
        ['p12', 'u_self', 'POST', 5, 'Настроение — лето ☀️', 'Сочи', 87, 0, $now - 30 * $h, 0, 0],
    ];
    $insP = $pdo->prepare(
        "INSERT INTO posts (id, user_id, type, gradient_index, caption, location, like_count, comment_count, created_at, is_liked, is_saved)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
    );
    foreach ($posts as $p) $insP->execute($p);

    $stories = [
        ['s1', 'u1', 1, 'Рассвет', $now - $h],
        ['s2', 'u2', 2, 'Питер', $now - $h],
        ['s3', 'u3', 3, 'Тайга', $now - 2 * $h],
        ['s4', 'u4', 4, 'Обед', $now - 2 * $h],
        ['s5', 'u5', 5, 'Арт', $now - 3 * $h],
        ['s6', 'u7', 7, 'Море', $now - 3 * $h],
    ];
    $insS = $pdo->prepare("INSERT INTO stories (id, user_id, gradient_index, caption, created_at) VALUES (?, ?, ?, ?, ?)");
    foreach ($stories as $s) $insS->execute($s);

    $comments = [
        ['c1', 'p1', 'u1', 'Красиво! 🔥', 12, $now - $h],
        ['c2', 'p1', 'u4', 'Поддерживаю! 🇷🇺', 5, $now - $h],
        ['c3', 'p4', 'u5', 'Москва прекрасна!', 40, $now - 2 * $h],
        ['c4', 'p6', 'u1', 'Питер всегда в сердце', 9, $now - 3 * $h],
        ['c5', 'p7', 'u6', 'Байкал — сила!', 30, $now - 5 * $h],
        ['c6', 'p8', 'u7', 'Срочно хочу борщ 😋', 11, $now - 7 * $h],
    ];
    $insC = $pdo->prepare("INSERT INTO comments (id, post_id, user_id, text, like_count, created_at) VALUES (?, ?, ?, ?, ?, ?)");
    foreach ($comments as $c) $insC->execute($c);

    $messages = [
        ['m1', 'u1', 0, 'Привет! Как дела?', $now - 3 * $h],
        ['m2', 'u1', 1, 'Привет! Всё отлично 😊', $now - 2 * $h],
        ['m3', 'u1', 0, 'Видел твой новый пост — огонь 🔥', $now - 2 * $h],
        ['m4', 'u2', 1, 'Скинь тот кадр с набережной', $now - 5 * $h],
        ['m5', 'u2', 0, 'Конечно, сейчас скину 📷', $now - 4 * $h],
        ['m6', 'u3', 0, 'Собираемся в поход, ты с нами?', $now - 10 * $h],
    ];
    $insM = $pdo->prepare("INSERT INTO messages (id, thread_user_id, from_me, text, created_at) VALUES (?, ?, ?, ?, ?)");
    foreach ($messages as $m) $insM->execute($m);

    $notifs = [
        ['n1', 'LIKE', 'u1', 'p1', 'понравилось ваше фото.', $now - $h, 0],
        ['n2', 'COMMENT', 'u4', 'p1', 'оставил(а) комментарий: «Поддерживаю! 🇷🇺»', $now - $h, 0],
        ['n3', 'FOLLOW', 'u5', null, 'подписался(лась) на вас.', $now - 2 * $h, 0],
        ['n4', 'LIKE', 'u2', 'p2', 'понравилось ваше фото.', $now - 4 * $h, 1],
        ['n5', 'COMMENT', 'u1', 'p1', 'оставил(а) комментарий: «Красиво! 🔥»', $now - 5 * $h, 1],
        ['n6', 'FOLLOW', 'u7', null, 'подписался(лась) на вас.', $now - 6 * $h, 1],
    ];
    $insN = $pdo->prepare("INSERT INTO notifications (id, type, actor_user_id, post_id, text, created_at, is_read) VALUES (?, ?, ?, ?, ?, ?, ?)");
    foreach ($notifs as $n) $insN->execute($n);
}
