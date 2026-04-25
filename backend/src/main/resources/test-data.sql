-- 简化版测试数据插入脚本

-- 设置事务，确保所有数据要么全部插入，要么全部回滚
START TRANSACTION;

-- 设置SQL模式，允许插入空值和处理外键约束
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO';

-- 1. 插入角色数据
INSERT IGNORE INTO role (name) VALUES 
('admin'),
('user');

-- 2. 插入用户数据
-- 密码使用BCrypt加密，原始密码为'123456'
INSERT IGNORE INTO user (username, password, email, nickname, avatar, bio) VALUES 
('admin', '$2a$10$e0JzKQ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5', 'admin@example.com', '管理员', 'https://example.com/admin.jpg', '系统管理员'),
('user1', '$2a$10$e0JzKQ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5vJZ5', 'user1@example.com', '历史爱好者', 'https://example.com/user1.jpg', '喜欢阅读历史书籍和讨论历史问题');

-- 3. 插入用户角色关联数据
INSERT IGNORE INTO user_role (user_id, role_id) VALUES 
(1, 1), -- admin用户拥有admin角色
(2, 2); -- user1用户拥有user角色;

-- 4. 插入史料数据
INSERT IGNORE INTO literature (title, author, content, category, period, file_url, views, uploader_id) VALUES 
('史记', '司马迁', '中国第一部纪传体通史，记载了上至上古传说中的黄帝时代，下至汉武帝太初四年间共3000多年的历史。', 'history', '汉朝', 'https://example.com/shiji.pdf', 100, 2),
('资治通鉴', '司马光', '由北宋司马光主编的一部多卷本编年体史书，共294卷，历时19年完成。', 'history', '北宋', 'https://example.com/zizhitongjian.pdf', 80, 2),
('二十四史', '多人', '中国古代各朝撰写的二十四部史书的总称。', 'history', '清朝', 'https://example.com/ershisishi.pdf', 120, 2);

-- 5. 插入媒体资源数据
INSERT IGNORE INTO media_resource (title, description, media_type, category, period, file_url, cover_url, duration, views, uploader_id) VALUES 
('中国通史', '大型历史纪录片，全面讲述中国历史发展进程。', 'video', 'history', '现代', 'https://example.com/zhongguotongshi.mp4', 'https://example.com/zhongguotongshi.jpg', 3600, 200, 2),
('世界历史', 'BBC制作的大型历史纪录片，讲述世界历史发展。', 'video', 'history', '现代', 'https://example.com/shijielishi.mp4', 'https://example.com/shijielishi.jpg', 4800, 150, 2),
('历史大讲堂', '北京大学历史系教授主讲的历史系列讲座。', 'audio', 'history', '现代', 'https://example.com/lishidajiangtang.mp3', 'https://example.com/lishidajiangtang.jpg', 1800, 90, 2);

-- 6. 插入题库数据
INSERT IGNORE INTO question_bank (name, description) VALUES 
('中国古代史', '中国古代历史相关题目'),
('世界近代史', '世界近代历史相关题目'),
('历史人物', '历史人物相关题目');

-- 7. 插入题目数据
-- 中国古代史题库题目
INSERT IGNORE INTO question (content, question_type, options, answer, explanation, score, question_bank_id) VALUES 
('中国历史上第一个统一的中央集权国家是？', 1, '["秦朝", "汉朝", "唐朝", "宋朝"]', '秦朝', '公元前221年，秦始皇统一六国，建立了中国历史上第一个统一的中央集权国家。', 5, 1),
('下列属于中国古代四大发明的是？', 2, '["造纸术", "火药", "指南针", "印刷术"]', '造纸术,火药,指南针,印刷术', '中国古代四大发明包括造纸术、火药、指南针和印刷术。', 10, 1),
('唐太宗李世民是唐朝的第一位皇帝。', 3, '["正确", "错误"]', '错误', '唐朝的第一位皇帝是唐高祖李渊，唐太宗李世民是第二位皇帝。', 3, 1);

-- 世界近代史题库题目
INSERT IGNORE INTO question (content, question_type, options, answer, explanation, score, question_bank_id) VALUES 
('第一次世界大战开始于哪一年？', 1, '["1914年", "1915年", "1916年", "1917年"]', '1914年', '第一次世界大战开始于1914年，结束于1918年。', 5, 2),
('第二次世界大战的转折点是？', 1, '["诺曼底登陆", "斯大林格勒战役", "中途岛战役", "阿拉曼战役"]', '斯大林格勒战役', '斯大林格勒战役是第二次世界大战的转折点，德国从此由战略进攻转为战略防御。', 5, 2);

-- 历史人物题库题目
INSERT IGNORE INTO question (content, question_type, options, answer, explanation, score, question_bank_id) VALUES 
('下列哪位是中国古代的军事家？', 1, '["孔子", "孙武", "老子", "孟子"]', '孙武', '孙武是中国古代著名的军事家，著有《孙子兵法》。', 5, 3),
('美国第一任总统是谁？', 1, '["乔治·华盛顿", "托马斯·杰斐逊", "亚伯拉罕·林肯", "富兰克林·罗斯福"]', '乔治·华盛顿', '乔治·华盛顿是美国第一任总统，被称为"美国国父"。', 5, 3);

-- 恢复外键约束
SET FOREIGN_KEY_CHECKS = 1;

-- 提交事务
COMMIT;
