ALTER TABLE `activity`
    ADD COLUMN `count_for_lottery` TINYINT NOT NULL DEFAULT 1
    COMMENT '是否计入抽选参赛次数(0-否,1-是)' AFTER `check_in_points`;
