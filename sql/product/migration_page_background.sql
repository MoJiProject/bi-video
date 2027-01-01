ALTER TABLE `user`
    ADD COLUMN `page_background_url` VARCHAR(512) NULL COMMENT 'Page background image URL' AFTER `background_url`;
