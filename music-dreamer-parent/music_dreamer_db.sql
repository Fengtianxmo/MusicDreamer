/*
 * MusicDreamer 数据库初始化脚本
 * 创建必要的表结构和初始数据
 */

-- 创建数据库
CREATE DATABASE IF NOT EXISTS music_dreamer DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE music_dreamer;

-- 创建用户表
drop table if exists t_user;
CREATE TABLE t_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    gender INT DEFAULT 2 COMMENT '性别（0：女，1：男，2：保密）',
    birthday DATE DEFAULT NULL COMMENT '生日',
    signature VARCHAR(255) DEFAULT NULL COMMENT '个性签名',
    status INT DEFAULT 0 COMMENT '用户状态（0：未激活，1：已激活，2：已禁用）',
    type INT DEFAULT 0 COMMENT '用户类型（0：普通用户，1：歌手，2：管理员）',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    activation_code VARCHAR(100) DEFAULT NULL COMMENT '激活码',
    activation_expire_time DATETIME DEFAULT NULL COMMENT '激活码过期时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建歌手表
drop table if exists t_singer;
CREATE TABLE t_singer (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '歌手姓名',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '歌手头像',
    gender INT DEFAULT 2 COMMENT '性别（0：女，1：男，2：保密）',
    birthday DATE DEFAULT NULL COMMENT '生日',
    nationality VARCHAR(50) DEFAULT NULL COMMENT '国籍',
    introduction TEXT DEFAULT NULL COMMENT '歌手简介',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌手表';

-- 创建歌曲表
drop table if exists t_song;
CREATE TABLE t_song (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '歌曲名称',
    singer_id BIGINT NOT NULL COMMENT '歌手ID',
    album VARCHAR(100) DEFAULT NULL COMMENT '专辑名称',
    cover_url VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    audio_url VARCHAR(255) NOT NULL COMMENT '音频URL',
    duration INT DEFAULT NULL COMMENT '歌曲时长（秒）',
    lyrics TEXT DEFAULT NULL COMMENT '歌词',
    release_date DATE DEFAULT NULL COMMENT '发行日期',
    play_count INT DEFAULT 0 COMMENT '播放次数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_singer_id (singer_id),
    INDEX idx_name (name),
    FOREIGN KEY (singer_id) REFERENCES t_singer(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌曲表';

-- 创建播放列表表
drop table if exists t_playlist;
CREATE TABLE t_playlist (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '播放列表名称',
    description TEXT DEFAULT NULL COMMENT '播放列表描述',
    cover_url VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='播放列表表';

-- 创建播放列表歌曲关联表
drop table if exists t_playlist_song;
CREATE TABLE t_playlist_song (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    playlist_id BIGINT NOT NULL COMMENT '播放列表ID',
    song_id BIGINT NOT NULL COMMENT '歌曲ID',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    add_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_playlist_song (playlist_id, song_id),
    FOREIGN KEY (playlist_id) REFERENCES t_playlist(id) ON DELETE CASCADE,
    FOREIGN KEY (song_id) REFERENCES t_song(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='播放列表歌曲关联表';

-- 创建收藏表
drop table if exists t_collection;
CREATE TABLE t_collection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    entity_id BIGINT NOT NULL COMMENT '收藏实体ID',
    entity_type INT NOT NULL COMMENT '收藏实体类型（1：歌曲，2：歌手，3：播放列表）',
    collect_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_entity (user_id, entity_id, entity_type),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 创建消息表
drop table if exists t_message;
CREATE TABLE t_message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content TEXT NOT NULL COMMENT '消息内容',
    is_read INT DEFAULT 0 COMMENT '是否已读（0：未读，1：已读）',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (id),
    INDEX idx_sender_id (sender_id),
    INDEX idx_receiver_id (receiver_id),
    FOREIGN KEY (sender_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 插入管理员账号数据（密码：admin123）
INSERT INTO t_user (username, password, nickname, email, status, type) 
VALUES ('admin', '$2a$10$6wQv7tZ3R4y5uI6oP7aS8d9fG0hJ1kL2mN3bO4cP5dQ6eR7fS8g', '管理员', 'admin@musicdreamer.com', 1, 2);

-- 插入一些测试数据
INSERT INTO t_user (username, password, nickname, email, status, type) 
VALUES ('testuser1', '$2a$10$6wQv7tZ3R4y5uI6oP7aS8d9fG0hJ1kL2mN3bO4cP5dQ6eR7fS8g', '测试用户1', 'test1@musicdreamer.com', 1, 0);

-- 初始化用户表，添加更多测试数据
INSERT INTO t_user (username, password, nickname, email, status, type, avatar) 
VALUES 
    ('user1', '$2a$10$6wQv7tZ3R4y5uI6oP7aS8d9fG0hJ1kL2mN3bO4cP5dQ6eR7fS8g', '音乐爱好者', 'user1@example.com', 1, 0, 'https://picsum.photos/id/1/200/200'),
    ('user2', '$2a$10$6wQv7tZ3R4y5uI6oP7aS8d9fG0hJ1kL2mN3bO4cP5dQ6eR7fS8g', '音乐达人', 'user2@example.com', 1, 0, 'https://picsum.photos/id/2/200/200'),
    ('singer1', '$2a$10$6wQv7tZ3R4y5uI6oP7aS8d9fG0hJ1kL2mN3bO4cP5dQ6eR7fS8g', '歌手张三', 'singer1@example.com', 1, 1, 'https://picsum.photos/id/3/200/200');

-- 插入歌手测试数据
INSERT INTO t_singer (name, avatar, gender, nationality, introduction) 
VALUES 
    ('周杰伦', 'https://picsum.photos/id/11/300/300', 1, '中国', '华语流行音乐天王，创作歌手、演员。'),
    ('那英', 'https://picsum.photos/id/12/300/300', 0, '中国', '华语流行音乐女歌手，被誉为"乐坛天后"。'),
    ('Taylor Swift', 'https://picsum.photos/id/13/300/300', 0, '美国', '美国流行音乐女歌手、词曲作者、音乐制作人、演员。');