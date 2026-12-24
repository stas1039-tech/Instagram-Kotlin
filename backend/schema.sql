-- Схема MySQL для бэкенда клона Instagram (совпадает с Room-схемой Android-приложения)
-- Кодировка utf8mb4 для русского текста.

CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  display_name VARCHAR(128) NOT NULL,
  bio TEXT,
  gradient_index INT NOT NULL DEFAULT 0,
  is_verified TINYINT(1) NOT NULL DEFAULT 0,
  is_following TINYINT(1) NOT NULL DEFAULT 0,
  is_self TINYINT(1) NOT NULL DEFAULT 0,
  followers_count INT NOT NULL DEFAULT 0,
  following_count INT NOT NULL DEFAULT 0,
  posts_count INT NOT NULL DEFAULT 0,
  UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS posts (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  type VARCHAR(16) NOT NULL DEFAULT 'POST',
  gradient_index INT NOT NULL DEFAULT 0,
  caption TEXT,
  location VARCHAR(255),
  like_count INT NOT NULL DEFAULT 0,
  comment_count INT NOT NULL DEFAULT 0,
  created_at BIGINT NOT NULL,
  is_liked TINYINT(1) NOT NULL DEFAULT 0,
  is_saved TINYINT(1) NOT NULL DEFAULT 0,
  KEY idx_posts_user (user_id),
  KEY idx_posts_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS stories (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  gradient_index INT NOT NULL DEFAULT 0,
  caption VARCHAR(255),
  created_at BIGINT NOT NULL,
  KEY idx_stories_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS comments (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  post_id VARCHAR(64) NOT NULL,
  user_id VARCHAR(64) NOT NULL,
  text TEXT NOT NULL,
  like_count INT NOT NULL DEFAULT 0,
  created_at BIGINT NOT NULL,
  KEY idx_comments_post (post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS messages (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  thread_user_id VARCHAR(64) NOT NULL,
  from_me TINYINT(1) NOT NULL DEFAULT 0,
  text TEXT NOT NULL,
  created_at BIGINT NOT NULL,
  KEY idx_messages_thread (thread_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notifications (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  type VARCHAR(16) NOT NULL,
  actor_user_id VARCHAR(64) NOT NULL,
  post_id VARCHAR(64),
  text VARCHAR(500) NOT NULL,
  created_at BIGINT NOT NULL,
  is_read TINYINT(1) NOT NULL DEFAULT 0,
  KEY idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
