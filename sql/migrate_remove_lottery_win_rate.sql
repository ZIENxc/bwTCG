-- 已部署数据库执行一次；新环境直接使用 init.sql。
DELETE ap FROM `activity_prize` ap
INNER JOIN `lottery_prize` p ON p.id = ap.prize_id
WHERE p.name = '谢谢参与' AND p.description = '下次再来哦';
DELETE FROM `lottery_prize`
WHERE name = '谢谢参与' AND description = '下次再来哦';
ALTER TABLE `lottery_prize` DROP COLUMN `win_rate`;
