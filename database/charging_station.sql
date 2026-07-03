-- 创建数据库
CREATE DATABASE IF NOT EXISTS charging_station
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE charging_station;

-- 管理员表
CREATE TABLE admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) COMMENT='管理员表';

-- 用户表
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(100) COMMENT '微信openid',
    unionid VARCHAR(100) COMMENT '微信unionid',
    nickname VARCHAR(100) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像',
    phone VARCHAR(20) COMMENT '手机号',
    balance DECIMAL(10, 2) DEFAULT 0.00 COMMENT '余额',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='用户表';

-- 充电站表
CREATE TABLE station (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '站点名称',
    address VARCHAR(500) COMMENT '地址',
    longitude DECIMAL(10, 7) COMMENT '经度',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    image VARCHAR(500) COMMENT '图片',
    charger_count INT DEFAULT 0 COMMENT '充电桩数量',
    status TINYINT DEFAULT 1 COMMENT '状态：0-关闭，1-营业中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='充电站表';

-- 充电桩表
CREATE TABLE charger (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    station_id BIGINT NOT NULL COMMENT '站点ID',
    code VARCHAR(50) NOT NULL COMMENT '充电桩编号',
    name VARCHAR(100) COMMENT '名称',
    type TINYINT DEFAULT 1 COMMENT '类型：1-直流快充，2-交流慢充',
    power DECIMAL(10, 2) COMMENT '额定功率(kW)',
    price DECIMAL(10, 2) COMMENT '充电单价(元/度)',
    status TINYINT DEFAULT 1 COMMENT '状态：0-故障，1-空闲，2-充电中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='充电桩表';

-- 充电枪表
CREATE TABLE charger_gun (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    charger_id BIGINT NOT NULL COMMENT '充电桩ID',
    code VARCHAR(50) NOT NULL COMMENT '充电枪编号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-故障，1-空闲，2-充电中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='充电枪表';

-- 订单表
CREATE TABLE t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    station_id BIGINT COMMENT '站点ID',
    charger_id BIGINT COMMENT '充电桩ID',
    gun_id BIGINT COMMENT '充电枪ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-充电中，2-已完成',
    electricity DECIMAL(10, 2) COMMENT '充电量(度)',
    amount DECIMAL(10, 2) COMMENT '金额(元)',
    duration INT COMMENT '充电时长(分钟)',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='订单表';

-- 充值记录表
CREATE TABLE recharge_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    amount DECIMAL(10, 2) NOT NULL COMMENT '充值金额',
    pay_type VARCHAR(20) COMMENT '支付方式：wxpay-微信支付，alipay-支付宝',
    transaction_id VARCHAR(100) COMMENT '交易流水号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-失败，1-成功',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='充值记录表';

-- 故障反馈表
CREATE TABLE feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type VARCHAR(50) COMMENT '反馈类型',
    content TEXT COMMENT '反馈内容',
    images VARCHAR(1000) COMMENT '图片，逗号分隔',
    contact VARCHAR(100) COMMENT '联系方式',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-已处理',
    reply TEXT COMMENT '回复内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='故障反馈表';

-- 公告表
CREATE TABLE notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type TINYINT DEFAULT 1 COMMENT '类型：1-系统公告，2-活动通知',
    status TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-已发布',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT='公告表';

-- 登录日志表
CREATE TABLE login_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    type VARCHAR(20) COMMENT '类型：admin-管理员，user-用户',
    ip VARCHAR(100) COMMENT 'IP地址',
    device VARCHAR(500) COMMENT '设备信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='登录日志表';

-- AI对话记录表
CREATE TABLE ai_chat_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '用户ID',
    session_id VARCHAR(100) COMMENT '会话ID',
    role VARCHAR(20) COMMENT '角色：user-用户，assistant-AI',
    content TEXT COMMENT '内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='AI对话记录表';

-- 插入初始化数据

-- 管理员数据
INSERT INTO admin (username, password, real_name, phone, status) VALUES
('admin', '$2b$10$wcfiDqgQ3eeDuRFr0n3x1ehg.qc54Eb/foq9vAhnPdKYmZj8w4WZe', '系统管理员', '13800138000', 1);

-- 用户数据
INSERT INTO user (openid, nickname, phone, balance, status) VALUES
('o123456789', '张三', '13800000001', 100.00, 1),
('o987654321', '李四', '13800000002', 50.00, 1),
('', '用户78912', '12345678912', 100.00, 1);

-- 充电站数据
INSERT INTO station (name, address, longitude, latitude, charger_count, status) VALUES
('广州大学城充电站', '广州市番禺区大学城外环西路', 113.380223, 23.047325, 10, 1),
('天河体育中心充电站', '广州市天河区天河路', 113.324553, 23.135336, 15, 1),
('白云机场充电站', '广州市白云区机场路', 113.298748, 23.392436, 20, 1);

-- 充电桩数据
INSERT INTO charger (station_id, code, name, type, power, price, status) VALUES
(1, 'GZ001-DC01', '快充桩1号', 1, 120.00, 1.50, 1),
(1, 'GZ001-DC02', '快充桩2号', 1, 120.00, 1.50, 1),
(1, 'GZ001-AC01', '慢充桩1号', 2, 7.00, 0.80, 1),
(2, 'GZ002-DC01', '快充桩1号', 1, 120.00, 1.50, 1),
(2, 'GZ002-AC01', '慢充桩1号', 2, 7.00, 0.80, 1),
(3, 'GZ003-DC01', '快充桩1号', 1, 120.00, 1.50, 1);

-- 充电枪数据
INSERT INTO charger_gun (charger_id, code, status) VALUES
(1, 'GZ001-DC01-G1', 1),
(1, 'GZ001-DC01-G2', 1),
(2, 'GZ001-DC02-G1', 1),
(3, 'GZ001-AC01-G1', 1),
(4, 'GZ002-DC01-G1', 1),
(5, 'GZ002-AC01-G1', 1),
(6, 'GZ003-DC01-G1', 1);

-- 订单数据
INSERT INTO t_order (order_no, user_id, station_id, charger_id, gun_id, status, electricity, amount, duration, start_time, end_time) VALUES
('ORD202401010001', 1, 1, 1, 1, 2, 25.50, 38.25, 45, '2024-01-01 10:00:00', '2024-01-01 10:45:00'),
('ORD202401020001', 2, 2, 4, 5, 2, 18.00, 27.00, 30, '2024-01-02 14:00:00', '2024-01-02 14:30:00'),
('ORD202401030001', 1, 1, 2, 3, 2, 12.00, 18.00, 20, '2024-01-03 09:00:00', '2024-01-03 09:20:00'),
('ORD202401040001', 2, 3, 6, 7, 2, 30.00, 45.00, 60, '2024-01-04 16:00:00', '2024-01-04 17:00:00'),
('ORD202401050001', 1, 2, 5, 6, 2, 8.50, 12.75, 15, '2024-01-05 11:00:00', '2024-01-05 11:15:00'),
('ORD202401060001', 1, 3, 6, 7, 1, 0.00, 0.00, 0, '2024-01-06 08:00:00', NULL),
('ORD202401070001', 2, 1, 3, 4, 2, 5.00, 4.00, 45, '2024-01-07 19:00:00', '2024-01-07 19:45:00'),
('ORD202401080001', 1, 2, 4, 5, 2, 22.00, 33.00, 40, '2024-01-08 13:00:00', '2024-01-08 13:40:00'),
('ORD202506250001', 3, 1, 1, 1, 2, 30.00, 45.00, 60, '2026-06-20 10:00:00', '2026-06-20 11:00:00'),
('ORD202506250002', 3, 2, 4, 5, 1, 0.00, 0.00, 0, '2026-06-25 08:00:00', NULL),
('ORD202506250003', 3, 3, 6, 7, 2, 15.50, 23.25, 35, '2026-06-22 14:00:00', '2026-06-22 14:35:00');

-- 充值记录数据
INSERT INTO recharge_record (user_id, amount, pay_type, transaction_id, status) VALUES
(1, 100.00, 'wxpay', 'WX202401010001', 1),
(2, 50.00, 'wxpay', 'WX202401020001', 1);

-- 故障反馈数据
INSERT INTO feedback (user_id, type, content, contact, status) VALUES
(1, '设备故障', '充电桩无法启动，显示故障代码E01', '13800000001', 0),
(2, '支付问题', '充值后余额未更新', '13800000002', 1);

-- 公告数据
INSERT INTO notice (title, content, type, status, publish_time) VALUES
('系统维护通知', '系统将于今晚22:00-24:00进行维护，期间暂停服务', 1, 1, '2024-01-01 09:00:00'),
('新用户优惠活动', '新用户注册即送50元充电券', 2, 1, '2024-01-02 10:00:00');
