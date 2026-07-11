/*
SQLyog Ultimate v12.08 (64 bit)
MySQL - 8.0.28 : Database - beef_sales_platform
*********************************************************************
*/


/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`beef_sales_platform` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `beef_sales_platform`;

/*Table structure for table `address` */

DROP TABLE IF EXISTS `address`;

CREATE TABLE `address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `consignee` varchar(50) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `province` varchar(50) NOT NULL,
  `city` varchar(50) NOT NULL,
  `district` varchar(50) NOT NULL,
  `detail_address` varchar(255) NOT NULL,
  `is_default` tinyint DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_address_user_id` (`user_id`),
  KEY `idx_address_is_default` (`is_default`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `address` */

insert  into `address`(`id`,`user_id`,`consignee`,`phone`,`province`,`city`,`district`,`detail_address`,`is_default`,`create_time`,`update_time`) values (5,4,'王五','18438339621','广州市','广州市','天河区','珠江新城冼村路28号',1,'2026-01-21 18:42:33','2026-01-21 18:42:33'),(6,4,'王五','18438339621','广州市','广州市','越秀区','北京路328号',0,'2026-01-21 18:42:33','2026-01-21 18:42:33'),(11,3,'huitaiyang777','18438339688','河南省','商丘市','宁陵县','111111111',1,'2026-01-22 14:06:00','2026-01-22 19:52:16'),(12,5,'huitaiyang2134','18438339688','河南省','商丘市','宁陵县','123213',1,'2026-01-24 17:40:06','2026-01-24 17:40:08'),(13,3,'huitaiyang2134','18438339688','河南省','商丘市','宁陵县','111111111',0,'2026-01-25 10:31:28','2026-01-25 10:31:28'),(14,2,'huitaiyang2134','18438339688','河南省','商丘市','宁陵县','11111',1,'2026-01-25 19:58:04','2026-01-25 19:58:05'),(17,2,'123','1232131231','123123','13123','1313131','3131',0,'2026-01-27 15:48:23','2026-01-27 15:48:23'),(18,11,'213231111','609244','123123','123123','123123','111111111',1,'2026-01-27 19:08:49','2026-01-27 19:08:55'),(20,21,'yhr','1111111111','111','111','1111','1111',1,'2026-01-28 15:29:53','2026-01-28 15:29:54'),(21,21,'12312231213312','213213','213231','213123','123123','123132123',0,'2026-01-28 15:30:30','2026-01-28 15:30:30'),(22,24,'yhr','1111111111','111','111','1111','11111',1,'2026-01-28 15:59:50','2026-01-28 15:59:51'),(23,24,'111','111','111','111','11','111',0,'2026-01-28 16:00:21','2026-01-28 16:00:21'),(24,26,'yhr','11111111','111','111','1111','1111',1,'2026-01-28 16:35:34','2026-01-28 16:35:38'),(25,27,'yhr','11111112312312','111','111','1111','1111',1,'2026-01-28 17:13:15','2026-01-28 17:13:20'),(26,27,'123123','21321321','3213213','213213','12312','12321',0,'2026-01-28 17:15:40','2026-01-28 17:15:40'),(27,29,'huitaiyang HUITAIYANG','609244','111','123','123123','111111111',1,'2026-01-28 19:00:42','2026-01-28 19:00:44'),(28,30,'huitaiyang HUITAIYANG','609244','111','123','123123','12312',1,'2026-01-30 16:10:17','2026-01-30 16:10:19');

/*Table structure for table `browse_history` */

DROP TABLE IF EXISTS `browse_history`;

CREATE TABLE `browse_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `view_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=66 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `browse_history` */

insert  into `browse_history`(`id`,`user_id`,`product_id`,`view_time`,`create_time`,`update_time`) values (2,3,1,'2026-01-25 10:51:29','2026-01-24 10:15:52','2026-01-24 10:15:52'),(3,3,6,'2026-01-25 19:45:22','2026-01-24 10:49:43','2026-01-24 10:49:43'),(5,3,7,'2026-01-25 12:37:58','2026-01-24 17:32:52','2026-01-24 17:32:52'),(9,5,1,'2026-01-24 18:03:06','2026-01-24 17:49:46','2026-01-24 17:49:46'),(10,5,5,'2026-01-24 18:04:31','2026-01-24 18:04:30','2026-01-24 18:04:30'),(11,5,3,'2026-01-24 18:11:50','2026-01-24 18:07:53','2026-01-24 18:07:53'),(12,3,5,'2026-01-25 19:36:37','2026-01-24 21:15:52','2026-01-24 21:15:52'),(13,3,3,'2026-01-25 19:36:50','2026-01-24 21:24:14','2026-01-24 21:24:14'),(14,3,4,'2026-01-25 12:42:57','2026-01-25 10:31:59','2026-01-25 10:31:59'),(15,3,9,'2026-01-25 12:42:50','2026-01-25 10:43:40','2026-01-25 10:43:40'),(16,3,12,'2026-01-25 13:25:25','2026-01-25 12:39:32','2026-01-25 12:39:32'),(17,5,7,'2026-01-25 18:09:05','2026-01-25 18:09:04','2026-01-25 18:09:04'),(18,5,6,'2026-01-25 18:12:16','2026-01-25 18:12:04','2026-01-25 18:12:04'),(19,5,9,'2026-01-25 18:12:12','2026-01-25 18:12:12','2026-01-25 18:12:12'),(20,3,17,'2026-01-25 19:36:25','2026-01-25 18:17:43','2026-01-25 18:17:43'),(36,11,4,'2026-01-27 19:09:06','2026-01-27 19:09:05','2026-01-27 19:09:05'),(37,11,2,'2026-01-27 19:09:51','2026-01-27 19:09:51','2026-01-27 19:09:51'),(38,11,14,'2026-01-27 19:10:13','2026-01-27 19:10:13','2026-01-27 19:10:13'),(39,11,5,'2026-01-27 21:23:01','2026-01-27 19:10:24','2026-01-27 19:10:24'),(40,11,10,'2026-01-27 21:04:31','2026-01-27 19:51:01','2026-01-27 19:51:01'),(41,11,7,'2026-01-27 20:18:17','2026-01-27 20:18:16','2026-01-27 20:18:16'),(42,11,6,'2026-01-27 21:46:03','2026-01-27 21:46:02','2026-01-27 21:46:02'),(46,2,7,'2026-01-28 14:47:09','2026-01-28 14:35:45','2026-01-28 14:35:45'),(47,2,6,'2026-01-28 14:35:49','2026-01-28 14:35:49','2026-01-28 14:35:49'),(48,2,29,'2026-01-28 15:19:00','2026-01-28 14:46:59','2026-01-28 14:46:59'),(49,2,5,'2026-01-28 16:12:08','2026-01-28 14:47:30','2026-01-28 14:47:30'),(50,21,6,'2026-01-28 15:29:14','2026-01-28 15:29:14','2026-01-28 15:29:14'),(51,21,5,'2026-01-28 15:29:33','2026-01-28 15:29:21','2026-01-28 15:29:21'),(52,24,7,'2026-01-28 15:59:12','2026-01-28 15:59:11','2026-01-28 15:59:11'),(53,24,6,'2026-01-28 15:59:42','2026-01-28 15:59:41','2026-01-28 15:59:41'),(54,24,5,'2026-01-28 16:02:53','2026-01-28 16:02:52','2026-01-28 16:02:52'),(55,24,29,'2026-01-28 16:06:10','2026-01-28 16:05:01','2026-01-28 16:05:01'),(56,26,5,'2026-01-28 16:35:05','2026-01-28 16:35:04','2026-01-28 16:35:04'),(57,26,7,'2026-01-28 16:35:45','2026-01-28 16:35:45','2026-01-28 16:35:45'),(58,27,6,'2026-01-28 17:22:10','2026-01-28 17:12:45','2026-01-28 17:12:45'),(59,27,14,'2026-01-28 18:12:09','2026-01-28 17:12:53','2026-01-28 17:12:53'),(60,27,5,'2026-01-28 17:16:28','2026-01-28 17:16:27','2026-01-28 17:16:27'),(61,27,30,'2026-01-28 18:12:13','2026-01-28 18:12:12','2026-01-28 18:12:12'),(62,29,6,'2026-01-28 19:01:05','2026-01-28 19:01:04','2026-01-28 19:01:04'),(63,29,30,'2026-01-28 19:03:04','2026-01-28 19:03:03','2026-01-28 19:03:03'),(64,30,5,'2026-01-30 16:10:10','2026-01-30 16:10:09','2026-01-30 16:10:09'),(65,30,3,'2026-01-30 16:10:23','2026-01-30 16:10:22','2026-01-30 16:10:22');

/*Table structure for table `cart_item` */

DROP TABLE IF EXISTS `cart_item`;

CREATE TABLE `cart_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_sku_id` bigint DEFAULT NULL,
  `product_name` varchar(100) NOT NULL,
  `sku_name` varchar(100) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `quantity` int DEFAULT '1',
  `image` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_cart_item_user_product` (`user_id`,`product_id`),
  KEY `idx_cart_item_user_id` (`user_id`),
  KEY `idx_cart_item_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=87 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `cart_item` */

insert  into `cart_item`(`id`,`user_id`,`product_id`,`product_sku_id`,`product_name`,`sku_name`,`price`,`quantity`,`image`,`create_time`,`update_time`) values (5,4,1,2,'澳洲和牛西冷','澳洲和牛西冷 300g','188.00',1,'https://picsum.photos/300/300?random=1','2026-01-21 18:42:33','2026-01-21 18:42:33'),(6,4,3,6,'澳洲和牛菲力','澳洲和牛菲力 300g','288.00',1,'https://picsum.photos/300/300?random=3','2026-01-21 18:42:33','2026-01-21 18:42:33'),(23,5,9,17,'美国安格斯肉眼',NULL,'168.00',2,'/api/images/美国安格斯肉眼.jpg','2026-01-25 18:12:12','2026-01-25 18:12:12'),(40,11,5,10,'澳洲和牛牛腱',NULL,'168.00',1,'/api/images/澳洲和牛牛腱.jpg','2026-01-27 19:19:21','2026-01-27 19:19:21'),(85,27,30,45,'牛',NULL,'10.00',2,'https://yuanhaoran.oss-cn-beijing.aliyuncs.com/2026/01/20dee820-4378-4e29-a01a-44aa6621ba99.png','2026-01-28 18:12:16','2026-01-28 18:12:16'),(86,29,6,11,'澳洲和牛牛腩',NULL,'78.00',1,'/api/images/澳洲和牛牛腩.jpg','2026-01-28 19:01:07','2026-01-28 19:01:07');

/*Table structure for table `category` */

DROP TABLE IF EXISTS `category`;

CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `parent_id` bigint DEFAULT '0',
  `level` tinyint DEFAULT '1',
  `sort` int DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `category` */

insert  into `category`(`id`,`name`,`parent_id`,`level`,`sort`,`create_time`,`update_time`) values (4,'眼肉',0,1,1,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(5,'西冷',0,1,2,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(6,'菲力',0,1,3,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(7,'上脑',0,1,4,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(8,'牛腱',0,1,5,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(9,'牛腩',0,1,6,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(10,'牛尾',0,1,7,'2026-01-19 18:30:46','2026-01-19 18:30:46');

/*Table structure for table `coupon` */

DROP TABLE IF EXISTS `coupon`;

CREATE TABLE `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券模板ID',
  `name` varchar(100) NOT NULL COMMENT '优惠券名称',
  `type` tinyint NOT NULL COMMENT '类型(1:满减,2:折扣)',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '满减金额(type=1)',
  `discount` decimal(10,2) DEFAULT NULL COMMENT '折扣(0-1,type=2,如0.9)',
  `min_spend` decimal(10,2) DEFAULT '0.00' COMMENT '最低消费金额(门槛)',
  `total_count` int DEFAULT '999999' COMMENT '发行量',
  `received_count` int DEFAULT '0' COMMENT '已领取数量',
  `start_time` datetime NOT NULL COMMENT '活动开始时间',
  `end_time` datetime NOT NULL COMMENT '活动结束时间(模板截止)',
  `valid_days` int DEFAULT NULL COMMENT '领取后有效天数(最大时长),为空表示截至end_time',
  `scope_type` tinyint DEFAULT '0' COMMENT '适用范围(0全场,1指定商品)',
  `product_id` bigint DEFAULT NULL COMMENT '指定商品ID(scope_type=1)',
  `status` tinyint DEFAULT '1' COMMENT '状态(0停用,1启用)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_coupon_status` (`status`),
  KEY `idx_coupon_time` (`start_time`,`end_time`),
  KEY `idx_coupon_scope` (`scope_type`,`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='优惠券模板表';

/*Data for the table `coupon` */

insert  into `coupon`(`id`,`name`,`type`,`amount`,`discount`,`min_spend`,`total_count`,`received_count`,`start_time`,`end_time`,`valid_days`,`scope_type`,`product_id`,`status`,`create_time`,`update_time`) values (1,'满100减20',1,'20.00',NULL,'100.00',999999,5,'2026-01-01 00:00:00','2026-12-31 23:59:59',30,0,NULL,1,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(2,'满200减50',1,'50.00',NULL,'200.00',999999,0,'2026-01-01 00:00:00','2026-12-31 23:59:59',30,0,NULL,1,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(3,'全场9折券',2,NULL,'0.90','0.00',999999,4,'2026-01-01 00:00:00','2026-12-31 23:59:59',7,0,NULL,1,'2026-01-19 18:30:46','2026-01-19 18:30:46'),(4,'牛腩专享满50减5',1,'5.00',NULL,'50.00',999999,3,'2026-01-01 00:00:00','2026-12-31 23:59:59',15,1,6,1,'2026-01-19 18:30:46','2026-01-28 15:12:55'),(6,'满50件20',1,'20.00',NULL,'50.00',999999,5,'2026-01-26 00:00:00','2026-01-31 00:00:00',3,0,NULL,1,'2026-01-26 13:31:53','2026-01-26 13:31:53'),(12,'满20减5',1,'5.00',NULL,'20.00',999999,0,'2026-01-25 00:00:00','2026-01-31 00:00:00',1,0,NULL,0,'2026-01-28 17:19:37','2026-01-28 19:08:52');

/*Table structure for table `favorite` */

DROP TABLE IF EXISTS `favorite`;

CREATE TABLE `favorite` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `favorite` */

insert  into `favorite`(`id`,`user_id`,`product_id`,`create_time`,`update_time`) values (6,3,5,'2026-01-24 10:32:18','2026-01-24 10:32:18'),(8,5,6,'2026-01-24 17:40:45','2026-01-24 17:40:45'),(9,5,1,'2026-01-24 18:03:09','2026-01-24 18:03:09'),(10,3,6,'2026-01-25 12:37:51','2026-01-25 12:37:51'),(11,3,3,'2026-01-25 18:21:16','2026-01-25 18:21:16'),(17,11,4,'2026-01-27 19:09:12','2026-01-27 19:09:12'),(18,2,7,'2026-01-28 14:35:46','2026-01-28 14:35:46'),(19,2,6,'2026-01-28 14:35:49','2026-01-28 14:35:49'),(21,21,5,'2026-01-28 15:29:33','2026-01-28 15:29:33');

/*Table structure for table `notification` */

DROP TABLE IF EXISTS `notification`;

CREATE TABLE `notification` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `title` varchar(100) NOT NULL,
  `content` text NOT NULL,
  `link_type` varchar(20) DEFAULT NULL COMMENT '跳转类型: order-订单详情, notice-公共/公告详情',
  `link_id` bigint DEFAULT NULL COMMENT '关联ID: 订单ID或通知自身ID',
  `type` tinyint DEFAULT '0',
  `is_read` tinyint DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_notification_user_id` (`user_id`),
  KEY `idx_notification_is_read` (`is_read`),
  KEY `idx_notification_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=180 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `notification` */

insert  into `notification`(`id`,`user_id`,`title`,`content`,`link_type`,`link_id`,`type`,`is_read`,`create_time`,`update_time`) values (20,3,'订单待支付','您的订单 1769341396161226330 待支付，请在30分钟内完成支付，否则订单将自动取消。',NULL,NULL,1,1,'2026-01-25 19:43:16','2026-01-25 19:46:49'),(24,3,'订单超时已取消','您的订单 1769341396161226330 超过支付时限已自动取消。',NULL,NULL,1,0,'2026-01-25 20:13:30','2026-01-25 20:13:30'),(38,4,'首页公告','123456','notice',38,2,0,'2026-01-26 12:56:13','2026-01-26 12:56:13'),(39,6,'首页公告','123456','notice',39,2,0,'2026-01-26 12:56:13','2026-01-26 12:56:13'),(40,7,'首页公告','123456','notice',40,2,0,'2026-01-26 12:56:13','2026-01-26 12:56:13'),(41,8,'首页公告','123456','notice',41,2,0,'2026-01-26 12:56:13','2026-01-26 12:56:13'),(63,6,'首页公告','123456','notice',63,2,0,'2026-01-27 14:34:39','2026-01-27 14:34:39'),(64,7,'首页公告','123456','notice',64,2,0,'2026-01-27 14:34:39','2026-01-27 14:34:39'),(74,11,'订单待支付','您的订单 1769512232943758444 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',68,1,0,'2026-01-27 19:10:33','2026-01-27 19:10:33'),(75,11,'订单超时已取消','您的订单 1769512232943758444 超过支付时限已自动取消。','order',68,1,0,'2026-01-27 19:40:43','2026-01-27 19:40:43'),(76,11,'订单待支付','您的订单 1769514685551732343 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',69,1,0,'2026-01-27 19:51:26','2026-01-27 19:51:26'),(77,11,'订单已取消','您的订单 1769514685551732343 已取消。','order',69,1,0,'2026-01-27 20:18:10','2026-01-27 20:18:10'),(78,11,'订单待支付','您的订单 1769516299058852670 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',70,1,0,'2026-01-27 20:18:19','2026-01-27 20:18:19'),(79,11,'订单超时已取消','您的订单 1769516299058852670 超过支付时限已自动取消。','order',70,1,0,'2026-01-27 20:48:52','2026-01-27 20:48:52'),(80,11,'订单待支付','您的订单 176951907169186465 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',71,1,0,'2026-01-27 21:04:32','2026-01-27 21:04:32'),(81,11,'支付成功','您的订单 176951907169186465 已支付成功，等待商家发货。','order',71,1,0,'2026-01-27 21:22:38','2026-01-27 21:22:38'),(82,11,'订单待支付','您的订单 1769520184137258173 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',72,1,0,'2026-01-27 21:23:04','2026-01-27 21:23:04'),(83,11,'订单已发货','您的订单 176951907169186465 已发货，快递公司：韵达快递，运单号：WD202601272145013070，快递站：123，发货人：231231 231231。','order',71,1,0,'2026-01-27 21:45:02','2026-01-27 21:45:02'),(84,11,'订单待支付','您的订单 1769521597383409295 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',73,1,0,'2026-01-27 21:46:37','2026-01-27 21:46:37'),(85,11,'订单超时已取消','您的订单 1769520184137258173 超过支付时限已自动取消。','order',72,1,0,'2026-01-27 23:58:21','2026-01-27 23:58:21'),(86,11,'订单超时已取消','您的订单 1769521597383409295 超过支付时限已自动取消。','order',73,1,0,'2026-01-27 23:58:21','2026-01-27 23:58:21'),(88,6,'首页公告','123456','notice',88,2,0,'2026-01-28 00:02:01','2026-01-28 00:02:01'),(89,7,'首页公告','123456','notice',89,2,0,'2026-01-28 00:02:01','2026-01-28 00:02:01'),(90,11,'首页公告','123456','notice',90,2,0,'2026-01-28 00:02:01','2026-01-28 00:02:01'),(127,6,'新优惠券通知','优惠券名称：满100减20，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',127,2,0,'2026-01-28 14:39:12','2026-01-28 14:39:12'),(128,7,'新优惠券通知','优惠券名称：满100减20，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',128,2,0,'2026-01-28 14:39:12','2026-01-28 14:39:12'),(129,11,'新优惠券通知','优惠券名称：满100减20，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',129,2,0,'2026-01-28 14:39:12','2026-01-28 14:39:12'),(131,6,'新优惠券通知','优惠券名称：11，开始时间：2026-01-04 00:00，截止时间：2026-01-31 00:00','notice',131,2,0,'2026-01-28 14:54:57','2026-01-28 14:54:57'),(132,7,'新优惠券通知','优惠券名称：11，开始时间：2026-01-04 00:00，截止时间：2026-01-31 00:00','notice',132,2,0,'2026-01-28 14:54:57','2026-01-28 14:54:57'),(133,11,'新优惠券通知','优惠券名称：11，开始时间：2026-01-04 00:00，截止时间：2026-01-31 00:00','notice',133,2,0,'2026-01-28 14:54:57','2026-01-28 14:54:57'),(135,6,'新优惠券通知','优惠券名称：1111，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',135,2,0,'2026-01-28 15:13:17','2026-01-28 15:13:17'),(136,7,'新优惠券通知','优惠券名称：1111，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',136,2,0,'2026-01-28 15:13:17','2026-01-28 15:13:17'),(137,11,'新优惠券通知','优惠券名称：1111，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',137,2,0,'2026-01-28 15:13:17','2026-01-28 15:13:17'),(139,2,'订单已取消','您的订单 1769584746031311922 已取消。','order',92,1,1,'2026-01-28 15:19:14','2026-01-28 16:12:05'),(140,21,'订单待支付','您的订单 1769585417657452424 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',93,1,0,'2026-01-28 15:30:18','2026-01-28 15:30:18'),(141,21,'支付成功','您的订单 1769585417657452424 已支付成功，等待商家发货。','order',93,1,0,'2026-01-28 15:31:07','2026-01-28 15:31:07'),(150,2,'订单待支付','您的订单 1769587888400103430 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',98,1,1,'2026-01-28 16:11:28','2026-01-28 16:12:05'),(151,2,'订单已取消','您的订单 1769587888400103430 已取消。','order',98,1,1,'2026-01-28 16:12:01','2026-01-28 16:12:05'),(152,2,'订单待支付','您的订单 1769587928718237555 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',99,1,0,'2026-01-28 16:12:09','2026-01-28 16:12:09'),(153,2,'支付成功','您的订单 1769587928718237555 已支付成功，等待商家发货。','order',99,1,0,'2026-01-28 16:12:34','2026-01-28 16:12:34'),(154,26,'订单待支付','您的订单 1769591366009773907 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',100,1,0,'2026-01-28 17:09:26','2026-01-28 17:09:26'),(155,26,'订单已取消','您的订单 1769591366009773907 已取消。','order',100,1,0,'2026-01-28 17:10:46','2026-01-28 17:10:46'),(156,27,'订单待支付','您的订单 1769591734492685831 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',101,1,1,'2026-01-28 17:15:35','2026-01-28 17:16:42'),(157,27,'支付成功','您的订单 1769591734492685831 已支付成功，等待商家发货。','order',101,1,1,'2026-01-28 17:16:21','2026-01-28 17:16:42'),(158,27,'订单待支付','您的订单 1769591791043800772 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',102,1,1,'2026-01-28 17:16:31','2026-01-28 17:16:40'),(159,2,'首页公告','欢迎yhr','notice',159,2,0,'2026-01-28 17:19:04','2026-01-28 17:19:04'),(160,6,'首页公告','欢迎yhr','notice',160,2,0,'2026-01-28 17:19:04','2026-01-28 17:19:04'),(161,7,'首页公告','欢迎yhr','notice',161,2,0,'2026-01-28 17:19:04','2026-01-28 17:19:04'),(162,27,'首页公告','欢迎yhr','notice',162,2,1,'2026-01-28 17:19:04','2026-01-28 17:21:20'),(163,2,'新优惠券通知','优惠券名称：满20减5，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',163,2,0,'2026-01-28 17:19:37','2026-01-28 17:19:37'),(164,6,'新优惠券通知','优惠券名称：满20减5，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',164,2,0,'2026-01-28 17:19:37','2026-01-28 17:19:37'),(165,7,'新优惠券通知','优惠券名称：满20减5，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',165,2,0,'2026-01-28 17:19:37','2026-01-28 17:19:37'),(166,27,'新优惠券通知','优惠券名称：满20减5，开始时间：2026-01-25 00:00，截止时间：2026-01-31 00:00','notice',166,2,1,'2026-01-28 17:19:37','2026-01-28 17:21:22'),(167,27,'订单已发货','您的订单 1769591734492685831 已发货，快递公司：韵达快递，运单号：WD202601281721035802，快递站：21321，发货人：21321 123123。','order',101,1,1,'2026-01-28 17:21:03','2026-01-28 17:21:25'),(168,27,'确认收货成功','您的订单 1769591734492685831 已确认收货，请及时评价。','order',101,1,0,'2026-01-28 17:21:34','2026-01-28 17:21:34'),(169,27,'订单超时已取消','您的订单 1769591791043800772 超过支付时限已自动取消。','order',102,1,0,'2026-01-28 18:11:46','2026-01-28 18:11:46'),(170,27,'订单待支付','您的订单 1769595140966287917 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',103,1,0,'2026-01-28 18:12:21','2026-01-28 18:12:21'),(171,27,'支付成功','您的订单 1769595140966287917 已支付成功，等待商家发货。','order',103,1,0,'2026-01-28 18:13:00','2026-01-28 18:13:00'),(172,29,'订单待支付','您的订单 1769598067956289191 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',104,1,1,'2026-01-28 19:01:08','2026-01-28 19:04:56'),(173,29,'订单已取消','您的订单 1769598067956289191 已取消。','order',104,1,1,'2026-01-28 19:02:50','2026-01-28 19:04:56'),(174,29,'订单待支付','您的订单 1769598190330115959 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',105,1,1,'2026-01-28 19:03:10','2026-01-28 19:04:56'),(175,29,'支付成功','您的订单 1769598190330115959 已支付成功，等待商家发货。','order',105,1,1,'2026-01-28 19:04:02','2026-01-28 19:04:56'),(176,29,'订单已发货','您的订单 1769598190330115959 已发货，快递公司：顺丰速运，运单号：13231，快递站：13213，发货人：21312312 3123123。','order',105,1,0,'2026-01-28 19:10:33','2026-01-28 19:10:33'),(177,29,'确认收货成功','您的订单 1769598190330115959 已确认收货，请及时评价。','order',105,1,0,'2026-01-28 19:10:51','2026-01-28 19:10:51'),(178,30,'订单待支付','您的订单 1769760624009782277 待支付，请在30分钟内完成支付，否则订单将自动取消。','order',106,1,1,'2026-01-30 16:10:24','2026-01-30 16:10:28'),(179,30,'订单已取消','您的订单 1769760624009782277 已取消。','order',106,1,0,'2026-01-30 16:11:21','2026-01-30 16:11:21');

/*Table structure for table `order` */

DROP TABLE IF EXISTS `order`;

CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) NOT NULL,
  `user_id` bigint NOT NULL,
  `total_amount` decimal(10,2) DEFAULT '0.00',
  `actual_amount` decimal(10,2) DEFAULT '0.00',
  `status` tinyint DEFAULT '0',
  `payment_method` varchar(20) DEFAULT NULL,
  `payment_time` datetime DEFAULT NULL,
  `shipping_address_id` bigint DEFAULT NULL,
  `logistics_company` varchar(50) DEFAULT NULL,
  `logistics_no` varchar(50) DEFAULT NULL,
  `express_station` varchar(100) DEFAULT NULL COMMENT '快递站/网点',
  `shipper_name` varchar(50) DEFAULT NULL COMMENT '发货人姓名',
  `shipper_phone` varchar(20) DEFAULT NULL COMMENT '发货人电话',
  `shipper_address` varchar(255) DEFAULT NULL COMMENT '发货人地址',
  `consignee` varchar(50) DEFAULT NULL,
  `consignee_phone` varchar(20) DEFAULT NULL,
  `consignee_address` varchar(255) DEFAULT NULL,
  `coupon_id` bigint DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `user_deleted` tinyint DEFAULT '0' COMMENT '用户侧删除：1=已删除，用户列表不展示，管理员仍可见',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_order_order_no` (`order_no`),
  KEY `idx_order_user_id` (`user_id`),
  KEY `idx_order_status` (`status`),
  KEY `idx_order_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=107 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `order` */

insert  into `order`(`id`,`order_no`,`user_id`,`total_amount`,`actual_amount`,`status`,`payment_method`,`payment_time`,`shipping_address_id`,`logistics_company`,`logistics_no`,`express_station`,`shipper_name`,`shipper_phone`,`shipper_address`,`consignee`,`consignee_phone`,`consignee_address`,`coupon_id`,`remark`,`create_time`,`update_time`,`user_deleted`) values (106,'1769760624009782277',30,'288.00','288.00',5,'alipay',NULL,28,NULL,NULL,NULL,NULL,NULL,NULL,'huitaiyang HUITAIYANG','609244','11112312312312312',NULL,NULL,'2026-01-30 16:10:24','2026-01-30 16:11:21',0);

/*Table structure for table `order_coupon` */

DROP TABLE IF EXISTS `order_coupon`;

CREATE TABLE `order_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单优惠券记录ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券模板ID',
  `coupon_name` varchar(100) NOT NULL COMMENT '优惠券名称(快照)',
  `type` tinyint NOT NULL COMMENT '类型(1:满减,2:折扣)',
  `scope_type` tinyint DEFAULT '0' COMMENT '适用范围(0全场,1指定商品)',
  `product_id` bigint DEFAULT NULL COMMENT '指定商品ID',
  `discount_amount` decimal(10,2) DEFAULT '0.00' COMMENT '本券贡献优惠金额',
  `status` tinyint DEFAULT '0' COMMENT '状态(0锁定,1已使用,2已释放)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_coupon_order_id` (`order_id`),
  KEY `idx_order_coupon_user_id` (`user_id`),
  KEY `idx_order_coupon_coupon_id` (`coupon_id`),
  KEY `idx_order_coupon_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单使用的优惠券记录表';

/*Data for the table `order_coupon` */

/*Table structure for table `order_item` */

DROP TABLE IF EXISTS `order_item`;

CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_sku_id` bigint DEFAULT NULL,
  `product_name` varchar(100) NOT NULL,
  `sku_name` varchar(100) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `quantity` int DEFAULT '1',
  `image` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_item_order_id` (`order_id`),
  KEY `idx_order_item_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=122 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `order_item` */

insert  into `order_item`(`id`,`order_id`,`product_id`,`product_sku_id`,`product_name`,`sku_name`,`price`,`quantity`,`image`) values (121,106,3,6,'澳洲和牛菲力','澳洲和牛菲力 300g','288.00',1,'/api/images/澳洲和牛菲力.jpg');

/*Table structure for table `payment_record` */

DROP TABLE IF EXISTS `payment_record`;

CREATE TABLE `payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `payment_no` varchar(50) DEFAULT NULL,
  `amount` decimal(10,2) DEFAULT '0.00',
  `status` tinyint DEFAULT '0',
  `payment_method` varchar(20) NOT NULL,
  `transaction_id` varchar(100) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_payment_record_payment_no` (`payment_no`),
  KEY `idx_payment_record_order_id` (`order_id`),
  KEY `idx_payment_record_user_id` (`user_id`),
  KEY `idx_payment_record_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=111 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `payment_record` */

insert  into `payment_record`(`id`,`order_id`,`user_id`,`payment_no`,`amount`,`status`,`payment_method`,`transaction_id`,`create_time`,`update_time`) values (72,47,3,'PAY176934139863553722','188.00',0,'alipay',NULL,'2026-01-25 19:43:19','2026-01-25 19:43:19'),(73,49,2,'PAY1769342363612468597','10.00',0,'alipay',NULL,'2026-01-25 19:59:24','2026-01-25 19:59:24'),(74,49,2,'PAY1769342412001425762','10.00',0,'alipay',NULL,'2026-01-25 20:00:12','2026-01-25 20:00:12'),(75,49,2,'PAY1769342512425459505','10.00',0,'alipay',NULL,'2026-01-25 20:01:52','2026-01-25 20:01:52'),(76,50,2,'PAY1769393831849731590','98.00',0,'alipay',NULL,'2026-01-26 10:17:12','2026-01-26 10:17:12'),(77,51,2,'PAY1769393915448936898','78.00',0,'alipay',NULL,'2026-01-26 10:18:35','2026-01-26 10:18:35'),(78,52,2,'PAY1769393993808241266','138.00',1,'alipay','2026012622001471940508346476','2026-01-26 10:19:54','2026-01-26 10:20:39'),(79,53,2,'PAY1769394556562171983','118.00',1,'alipay','2026012622001471940508352476','2026-01-26 10:29:17','2026-01-26 10:29:52'),(80,54,2,'PAY176939566981585037','118.00',1,'alipay','2026012622001471940508355519','2026-01-26 10:47:50','2026-01-26 10:48:23'),(81,55,2,'PAY1769395716638997299','118.00',0,'alipay',NULL,'2026-01-26 10:48:37','2026-01-26 10:48:37'),(82,56,2,'PAY1769404028454139991','10.00',0,'alipay',NULL,'2026-01-26 13:07:08','2026-01-26 13:07:08'),(83,56,2,'PAY1769404118135936121','10.00',0,'alipay',NULL,'2026-01-26 13:08:38','2026-01-26 13:08:38'),(84,58,2,'PAY1769406692843605817','10.00',1,'alipay','2026012622001471940508347951','2026-01-26 13:51:33','2026-01-26 13:52:26'),(85,59,2,'PAY1769430788374830544','376.00',1,'alipay','2026012622001471940508361911','2026-01-26 20:33:08','2026-01-26 20:33:53'),(86,60,2,'PAY1769430886206386965','78.00',0,'alipay',NULL,'2026-01-26 20:34:46','2026-01-26 20:34:46'),(87,60,2,'PAY1769430895280754964','58.00',0,'alipay',NULL,'2026-01-26 20:34:55','2026-01-26 20:34:55'),(88,61,2,'PAY1769430985765349630','58.00',1,'alipay','2026012622001471940508364637','2026-01-26 20:36:26','2026-01-26 20:36:56'),(89,64,2,'PAY1769498911950122261','20.00',1,'alipay','2026012722001471940508364642','2026-01-27 15:28:32','2026-01-27 15:29:28'),(90,65,2,'PAY1769500109075514604','70.40',1,'alipay','2026012722001471940508358497','2026-01-27 15:48:29','2026-01-27 15:48:58'),(91,66,2,'PAY176950019887679073','88.00',1,'alipay','2026012722001471940508364644','2026-01-27 15:49:59','2026-01-27 15:50:27'),(92,71,11,'PAY176952012893565934','124.20',1,'alipay','2026012722001471940508372684','2026-01-27 21:22:09','2026-01-27 21:22:38'),(93,87,2,'PAY176958173271894782','435.60',0,'alipay',NULL,'2026-01-28 14:28:53','2026-01-28 14:28:53'),(94,88,2,'PAY17695818729059695','388.80',0,'alipay',NULL,'2026-01-28 14:31:13','2026-01-28 14:31:13'),(95,89,2,'PAY1769581927786702016','88.20',0,'alipay',NULL,'2026-01-28 14:32:08','2026-01-28 14:32:08'),(96,91,2,'PAY1769582092741592697','79.20',1,'alipay','2026012822001471940508375563','2026-01-28 14:34:53','2026-01-28 14:35:27'),(97,93,21,'PAY1769585438210143979','304.00',1,'alipay','2026012822001471940508380464','2026-01-28 15:30:38','2026-01-28 15:31:07'),(98,94,24,'PAY1769587229481187499','176.00',0,'alipay',NULL,'2026-01-28 16:00:29','2026-01-28 16:00:29'),(99,94,24,'PAY1769587296182220899','176.00',0,'alipay',NULL,'2026-01-28 16:01:36','2026-01-28 16:01:36'),(100,95,24,'PAY1769587377723662155','168.00',0,'alipay',NULL,'2026-01-28 16:02:58','2026-01-28 16:02:58'),(101,95,24,'PAY1769587447344754227','168.00',0,'alipay',NULL,'2026-01-28 16:04:07','2026-01-28 16:04:07'),(102,96,24,'PAY1769587510899428188','202.00',0,'alipay',NULL,'2026-01-28 16:05:11','2026-01-28 16:05:11'),(103,97,24,'PAY1769587578072352232','91.00',1,'alipay','2026012822001471940508376825','2026-01-28 16:06:18','2026-01-28 16:06:57'),(104,98,2,'PAY1769587892629837749','87.00',0,'alipay',NULL,'2026-01-28 16:11:33','2026-01-28 16:11:33'),(105,99,2,'PAY1769587931112875883','87.00',1,'alipay','2026012822001471940508377853','2026-01-28 16:12:11','2026-01-28 16:12:34'),(106,101,27,'PAY1769591752373357938','236.00',1,'alipay','2026012822001471940508375567','2026-01-28 17:15:52','2026-01-28 17:16:21'),(107,103,27,'PAY1769595146086963506','151.20',1,'alipay','2026012822001471940508372691','2026-01-28 18:12:26','2026-01-28 18:13:00'),(108,104,29,'PAY1769598070737660475','58.00',0,'alipay',NULL,'2026-01-28 19:01:11','2026-01-28 19:01:11'),(109,105,29,'PAY1769598193984442256','80.00',1,'alipay','2026012822001471940508379046','2026-01-28 19:03:14','2026-01-28 19:04:02'),(110,106,30,'PAY17697606307791259','288.00',0,'alipay',NULL,'2026-01-30 16:10:31','2026-01-30 16:10:31');

/*Table structure for table `product` */

DROP TABLE IF EXISTS `product`;

CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `category_id` bigint DEFAULT NULL COMMENT '分类ID，可选',
  `price` decimal(10,2) DEFAULT '0.00',
  `stock` int DEFAULT '0',
  `description` text,
  `image` varchar(255) DEFAULT NULL,
  `images` text,
  `part` varchar(50) DEFAULT NULL,
  `grade` varchar(20) DEFAULT NULL,
  `traceability_info` text,
  `status` tinyint DEFAULT '1',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_category_id` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `product` */

insert  into `product`(`id`,`name`,`category_id`,`price`,`stock`,`description`,`image`,`images`,`part`,`grade`,`traceability_info`,`status`,`create_time`,`update_time`) values (1,'澳洲和牛西冷',5,'128.00',99,'澳洲进口和牛西冷牛排，大理石花纹丰富，肉质鲜嫩多汁，口感极佳。精选谷饲450天以上的优质和牛，严格按照MBS评级标准，确保每一块牛排都达到A5等级。','/api/images/澳洲和牛西冷.jpg',NULL,'西冷','A5','{\"breedingEnvironment\":{\"farmName\":\"澳洲昆士兰有机牧场\",\"location\":\"澳大利亚昆士兰州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":450,\"food\":\"天然谷物、牧草\",\"waterSource\":\"深层地下水\",\"temperature\":\"15-25℃\",\"humidity\":\"60-80%\",\"space\":\"每头牛100平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-12345\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-12-15\",\"validUntil\":\"2026-12-14\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Smith\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲墨尔本现代化屠宰场\",\"slaughterDate\":\"2026-01-05\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2026-01-06\",\"arrivalDate\":\"2026-01-15\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2026-01-12345\",\"route\":[\"墨尔本\",\"悉尼\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2026-01-20\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-20 15:12:16','2026-01-25 18:05:49'),(2,'澳洲和牛眼肉',4,'158.00',79,'澳洲进口和牛眼肉牛排，大理石花纹均匀分布，肉质细嫩多汁，入口即化。谷饲450天以上，A5等级，适合煎、烤等多种烹饪方式。','/api/images/澳洲和牛眼肉.jpg',NULL,'眼肉','A5','{\"breedingEnvironment\":{\"farmName\":\"澳洲维多利亚有机牧场\",\"location\":\"澳大利亚维多利亚州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":480,\"food\":\"天然谷物、优质牧草\",\"waterSource\":\"山泉水\",\"temperature\":\"18-22℃\",\"humidity\":\"55-75%\",\"space\":\"每头牛120平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-67890\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-12-20\",\"validUntil\":\"2026-12-19\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Johnson\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲悉尼现代化屠宰场\",\"slaughterDate\":\"2026-01-08\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2026-01-09\",\"arrivalDate\":\"2026-01-18\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2026-01-67890\",\"route\":[\"悉尼\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2026-01-22\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-20 15:12:16','2026-01-25 18:05:52'),(3,'澳洲和牛菲力',6,'188.00',56,'澳洲进口和牛菲力牛排，取自牛的里脊肉部分，肉质最嫩，几乎不含脂肪。A5等级，谷饲450天以上，适合煎、炒等多种烹饪方式。','/api/images/澳洲和牛菲力.jpg',NULL,'菲力','A5','{\"breedingEnvironment\":{\"farmName\":\"澳洲新南威尔士有机牧场\",\"location\":\"澳大利亚新南威尔士州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":500,\"food\":\"天然谷物、顶级牧草\",\"waterSource\":\"天然湖泊水\",\"temperature\":\"16-24℃\",\"humidity\":\"50-70%\",\"space\":\"每头牛150平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-54321\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-12-25\",\"validUntil\":\"2026-12-24\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Williams\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲布里斯班现代化屠宰场\",\"slaughterDate\":\"2026-01-10\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2026-01-11\",\"arrivalDate\":\"2026-01-20\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2026-01-54321\",\"route\":[\"布里斯班\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2026-01-24\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-20 15:12:16','2026-01-26 14:00:30'),(4,'澳洲和牛上脑',7,'118.00',87,'澳洲进口和牛上脑牛排，取自牛的肩颈部上方，大理石花纹丰富，肉质鲜嫩，口感软嫩多汁。A5等级，谷饲450天以上，适合煎、烤等多种烹饪方式。','/api/images/澳洲和牛上脑.jpg',NULL,'上脑','A5','{\"breedingEnvironment\":{\"farmName\":\"澳洲昆士兰顶级牧场\",\"location\":\"澳大利亚昆士兰州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":450,\"food\":\"天然谷物、优质牧草\",\"waterSource\":\"深层地下水\",\"temperature\":\"15-25℃\",\"humidity\":\"60-80%\",\"space\":\"每头牛100平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-87654\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-12-20\",\"validUntil\":\"2026-12-19\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Thompson\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲布里斯班现代化屠宰场\",\"slaughterDate\":\"2026-01-08\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2026-01-09\",\"arrivalDate\":\"2026-01-18\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2026-01-87654\",\"route\":[\"布里斯班\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2026-01-22\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-20 15:12:16','2026-01-26 10:48:35'),(5,'澳洲和牛牛腱',8,'88.00',111,'澳洲进口和牛牛腱，取自牛的腿部肌肉，肉质紧实，富含胶原蛋白，适合卤制、炖煮、酱制等烹饪方式。A4等级，谷饲300天以上，口感醇厚，营养丰富。','/api/images/澳洲和牛牛腱.jpg',NULL,'牛腱','A4','{\"breedingEnvironment\":{\"farmName\":\"澳洲南澳有机牧场\",\"location\":\"澳大利亚南澳大利亚州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":300,\"food\":\"天然谷物、牧草\",\"waterSource\":\"深层地下水\",\"temperature\":\"18-28℃\",\"humidity\":\"40-60%\",\"space\":\"每头牛80平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-98765\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-11-30\",\"validUntil\":\"2026-11-29\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Brown\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲阿德莱德现代化屠宰场\",\"slaughterDate\":\"2025-12-15\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2025-12-16\",\"arrivalDate\":\"2025-12-25\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2025-12-98765\",\"route\":[\"阿德莱德\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-28\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:05:57'),(6,'澳洲和牛牛腩',9,'78.00',145,'澳洲进口和牛牛腩，取自牛的腹部，肥瘦相间，富含脂肪，适合红烧、炖煮、煲汤等烹饪方式。A4等级，谷饲300天以上，口感软糯，香气浓郁。','/api/images/澳洲和牛牛腩.jpg',NULL,'牛腩','A4','{\"breedingEnvironment\":{\"farmName\":\"澳洲西澳有机牧场\",\"location\":\"澳大利亚西澳大利亚州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":320,\"food\":\"天然谷物、牧草\",\"waterSource\":\"河流水\",\"temperature\":\"20-30℃\",\"humidity\":\"35-55%\",\"space\":\"每头牛90平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-24680\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-11-25\",\"validUntil\":\"2026-11-24\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Davis\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲珀斯现代化屠宰场\",\"slaughterDate\":\"2025-12-10\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2025-12-11\",\"arrivalDate\":\"2025-12-20\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2025-12-24680\",\"route\":[\"珀斯\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-23\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:05:59'),(7,'澳洲和牛牛尾',10,'98.00',67,'澳洲进口和牛牛尾，富含胶原蛋白和营养物质，适合煲汤、炖煮等烹饪方式。A4等级，谷饲300天以上，口感鲜美，营养丰富。','/api/images/澳洲和牛牛尾.jpg',NULL,'牛尾','A4','{\"breedingEnvironment\":{\"farmName\":\"澳洲塔斯马尼亚有机牧场\",\"location\":\"澳大利亚塔斯马尼亚州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":350,\"food\":\"天然谷物、优质牧草\",\"waterSource\":\"山泉水\",\"temperature\":\"10-20℃\",\"humidity\":\"65-85%\",\"space\":\"每头牛110平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-13579\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-11-20\",\"validUntil\":\"2026-11-19\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Miller\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲霍巴特现代化屠宰场\",\"slaughterDate\":\"2025-12-05\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2025-12-06\",\"arrivalDate\":\"2025-12-15\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2025-12-13579\",\"route\":[\"霍巴特\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-18\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:02'),(8,'日本和牛西冷',5,'298.00',40,'日本进口和牛西冷牛排，选自日本兵库县神户牛肉，大理石花纹极其丰富，肉质鲜嫩多汁，入口即化。A5等级，严格按照日本和牛评级标准，品质卓越。','/api/images/日本和牛西冷.jpg',NULL,'西冷','A5','{\"breedingEnvironment\":{\"farmName\":\"日本兵库县神户牧场\",\"location\":\"日本兵库县\",\"breedingMode\":\"传统谷饲\",\"feedingDays\":600,\"food\":\"特制谷物饲料\",\"waterSource\":\"天然山泉水\",\"temperature\":\"10-20℃\",\"humidity\":\"70-80%\",\"space\":\"每头牛80平方米活动空间\",\"welfare\":\"严格的动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"JPN-QC-2025-12345\",\"issuingAuthority\":\"日本农林水产省\",\"issueDate\":\"2025-11-30\",\"validUntil\":\"2026-11-29\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Tanaka\"},\"slaughterProcessing\":{\"slaughterhouse\":\"日本神户现代化屠宰场\",\"slaughterDate\":\"2025-12-15\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"JAS食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"日本冷链物流株式会社\",\"departureDate\":\"2025-12-16\",\"arrivalDate\":\"2025-12-25\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"JPN-2025-12-12345\",\"route\":[\"神户\",\"大阪\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-28\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:04'),(9,'美国安格斯肉眼',4,'168.00',80,'美国进口安格斯肉眼牛排，选自美国Prime等级安格斯牛，大理石花纹均匀分布，肉质鲜嫩多汁，口感醇厚。谷饲180天以上，适合煎、烤等多种烹饪方式。','/api/images/美国安格斯肉眼.jpg',NULL,'眼肉','Prime','{\"breedingEnvironment\":{\"farmName\":\"美国德克萨斯州安格斯牧场\",\"location\":\"美国德克萨斯州\",\"breedingMode\":\"谷饲\",\"feedingDays\":180,\"food\":\"玉米、小麦、豆粕\",\"waterSource\":\"深层地下水\",\"temperature\":\"15-30℃\",\"humidity\":\"40-60%\",\"space\":\"每头牛120平方米活动空间\",\"welfare\":\"美国农业部动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"USA-QC-2025-54321\",\"issuingAuthority\":\"美国农业部\",\"issueDate\":\"2025-12-05\",\"validUntil\":\"2026-12-04\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Johnson\"},\"slaughterProcessing\":{\"slaughterhouse\":\"美国堪萨斯州现代化屠宰场\",\"slaughterDate\":\"2025-12-10\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"USDA食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"美国冷链物流有限公司\",\"departureDate\":\"2025-12-11\",\"arrivalDate\":\"2025-12-20\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"USA-2025-12-54321\",\"route\":[\"休斯顿\",\"洛杉矶\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-23\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:06'),(10,'国产黑牛菲力',6,'138.00',90,'国产黑牛菲力牛排，选自中国东北地区优质黑牛，肉质细腻，口感鲜嫩，性价比高。A3等级，谷饲150天以上，适合煎、炒等多种烹饪方式。','/api/images/国产黑牛菲力.jpg',NULL,'菲力','A3','{\"breedingEnvironment\":{\"farmName\":\"中国黑龙江黑牛牧场\",\"location\":\"中国黑龙江省\",\"breedingMode\":\"谷饲\",\"feedingDays\":150,\"food\":\"玉米、豆粕、青贮饲料\",\"waterSource\":\"天然湖泊水\",\"temperature\":\"-10-20℃\",\"humidity\":\"50-70%\",\"space\":\"每头牛100平方米活动空间\",\"welfare\":\"中国动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"CHN-QC-2025-98765\",\"issuingAuthority\":\"中国海关总署\",\"issueDate\":\"2025-12-15\",\"validUntil\":\"2026-12-14\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"张医生\"},\"slaughterProcessing\":{\"slaughterhouse\":\"中国哈尔滨现代化屠宰场\",\"slaughterDate\":\"2025-12-20\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"HACCP食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"中国冷链物流有限公司\",\"departureDate\":\"2025-12-21\",\"arrivalDate\":\"2025-12-25\",\"transportMode\":\"冷藏运输\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"CHN-2025-12-98765\",\"route\":[\"哈尔滨\",\"北京\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州冷冻库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-28\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:08'),(11,'新西兰草饲西冷',5,'98.00',120,'新西兰进口草饲西冷牛排，选自新西兰天然牧场，草饲喂养，肉质紧实，口感富有弹性，带有淡淡的青草香气。适合煎、烤等多种烹饪方式。','/api/images/新西兰草饲西冷.jpg',NULL,'西冷','Select','{\"breedingEnvironment\":{\"farmName\":\"新西兰南岛草饲牧场\",\"location\":\"新西兰南岛\",\"breedingMode\":\"草饲\",\"feedingDays\":365,\"food\":\"天然牧草\",\"waterSource\":\"山泉水\",\"temperature\":\"10-20℃\",\"humidity\":\"60-80%\",\"space\":\"每头牛150平方米活动空间\",\"welfare\":\"新西兰动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"NZL-QC-2025-24680\",\"issuingAuthority\":\"新西兰初级产业部\",\"issueDate\":\"2025-11-20\",\"validUntil\":\"2026-11-19\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Wilson\"},\"slaughterProcessing\":{\"slaughterhouse\":\"新西兰基督城现代化屠宰场\",\"slaughterDate\":\"2025-12-05\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"NZFSA食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"新西兰冷链物流有限公司\",\"departureDate\":\"2025-12-06\",\"arrivalDate\":\"2025-12-15\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"NZL-2025-12-24680\",\"route\":[\"基督城\",\"奥克兰\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-18\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:09'),(12,'加拿大AAA肉眼',4,'158.00',70,'加拿大进口AAA级肉眼牛排，选自加拿大优质肉牛，大理石花纹丰富，肉质鲜嫩多汁，口感醇厚。谷饲120天以上，适合煎、烤等多种烹饪方式。','/api/images/加拿大AAA肉眼.jpg',NULL,'眼肉','AAA','{\"breedingEnvironment\":{\"farmName\":\"加拿大阿尔伯塔省牧场\",\"location\":\"加拿大阿尔伯塔省\",\"breedingMode\":\"谷饲\",\"feedingDays\":120,\"food\":\"大麦、小麦、玉米\",\"waterSource\":\"冰川融水\",\"temperature\":\"5-25℃\",\"humidity\":\"50-70%\",\"space\":\"每头牛120平方米活动空间\",\"welfare\":\"加拿大动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"CAN-QC-2025-13579\",\"issuingAuthority\":\"加拿大食品检验局\",\"issueDate\":\"2025-12-10\",\"validUntil\":\"2026-12-09\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Brown\"},\"slaughterProcessing\":{\"slaughterhouse\":\"加拿大卡尔加里现代化屠宰场\",\"slaughterDate\":\"2025-12-15\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"CFIA食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"加拿大冷链物流有限公司\",\"departureDate\":\"2025-12-16\",\"arrivalDate\":\"2025-12-25\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"CAN-2025-12-13579\",\"route\":[\"卡尔加里\",\"温哥华\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-28\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:11'),(13,'澳洲和牛战斧牛排',5,'398.00',30,'澳洲进口和牛战斧牛排，取自牛的肋骨部位，带有完整的肋骨，造型独特，肉质鲜嫩多汁，大理石花纹丰富。A5等级，谷饲450天以上，适合多人分享。','/api/images/澳洲和牛战斧牛排.jpg',NULL,'战斧','A5','{\"breedingEnvironment\":{\"farmName\":\"澳洲昆士兰顶级和牛牧场\",\"location\":\"澳大利亚昆士兰州\",\"breedingMode\":\"有机谷饲\",\"feedingDays\":450,\"food\":\"天然谷物、优质牧草\",\"waterSource\":\"深层地下水\",\"temperature\":\"15-25℃\",\"humidity\":\"60-80%\",\"space\":\"每头牛150平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-67890\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-12-25\",\"validUntil\":\"2026-12-24\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Smith\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲布里斯班现代化屠宰场\",\"slaughterDate\":\"2026-01-05\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2026-01-06\",\"arrivalDate\":\"2026-01-15\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2026-01-67890\",\"route\":[\"布里斯班\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2026-01-20\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:12'),(14,'国产鲁西黄牛肉',9,'68.00',150,'国产鲁西黄牛肉，选自山东鲁西地区优质黄牛，肉质紧实，口感鲜美，适合炖、煮、炒等多种烹饪方式。绿色养殖，品质可靠，性价比高。','/api/images/国产鲁西黄牛肉.jpg',NULL,'牛腩','A2','{\"breedingEnvironment\":{\"farmName\":\"中国山东鲁西黄牛牧场\",\"location\":\"中国山东省\",\"breedingMode\":\"散养\",\"feedingDays\":500,\"food\":\"青草、农作物秸秆、玉米\",\"waterSource\":\"地下水\",\"temperature\":\"5-35℃\",\"humidity\":\"50-70%\",\"space\":\"每头牛200平方米活动空间\",\"welfare\":\"中国动物福利标准\"},\"quarantineCertificate\":{\"certificateNo\":\"CHN-QC-2025-75310\",\"issuingAuthority\":\"中国海关总署\",\"issueDate\":\"2025-12-05\",\"validUntil\":\"2026-12-04\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"李医生\"},\"slaughterProcessing\":{\"slaughterhouse\":\"中国济南现代化屠宰场\",\"slaughterDate\":\"2025-12-10\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"HACCP食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"中国冷链物流有限公司\",\"departureDate\":\"2025-12-11\",\"arrivalDate\":\"2025-12-15\",\"transportMode\":\"冷藏运输\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"CHN-2025-12-75310\",\"route\":[\"济南\",\"北京\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州冷冻库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-18\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:14'),(15,'澳洲和牛板腱',7,'108.00',90,'澳洲进口和牛板腱，取自牛的肩胛部位，带有独特的大理石花纹，肉质鲜嫩多汁，口感富有弹性。A4等级，谷饲300天以上，适合煎、烤等多种烹饪方式。','/api/images/澳洲和牛板腱.jpg',NULL,'板腱','A4','{\"breedingEnvironment\":{\"farmName\":\"澳洲南澳和牛牧场\",\"location\":\"澳大利亚南澳大利亚州\",\"breedingMode\":\"谷饲\",\"feedingDays\":300,\"food\":\"天然谷物、牧草\",\"waterSource\":\"深层地下水\",\"temperature\":\"18-28℃\",\"humidity\":\"40-60%\",\"space\":\"每头牛100平方米活动空间\",\"welfare\":\"无激素、无抗生素养殖\"},\"quarantineCertificate\":{\"certificateNo\":\"AUS-QC-2025-95135\",\"issuingAuthority\":\"澳大利亚动植物检疫局\",\"issueDate\":\"2025-11-15\",\"validUntil\":\"2026-11-14\",\"inspectionItems\":[\"口蹄疫\",\"疯牛病\",\"布鲁氏菌病\",\"结核病\"],\"result\":\"全部合格\",\"inspector\":\"Dr. Wilson\"},\"slaughterProcessing\":{\"slaughterhouse\":\"澳洲阿德莱德现代化屠宰场\",\"slaughterDate\":\"2025-11-30\",\"slaughterMethod\":\"人道屠宰\",\"processingStandard\":\"ISO22000食品安全管理体系\",\"temperatureControl\":\"0-4℃全程冷链\",\"processingSteps\":[\"宰前检疫\",\"人道屠宰\",\"放血去毛\",\"内脏清理\",\"分割包装\",\"品质检验\",\"冷链存储\"],\"inspectionResults\":{\"microbiological\":\"合格\",\"chemical\":\"合格\",\"physical\":\"合格\"}},\"coldChainTransportation\":{\"transportCompany\":\"澳洲冷链物流有限公司\",\"departureDate\":\"2025-12-01\",\"arrivalDate\":\"2025-12-10\",\"transportMode\":\"冷藏集装箱海运\",\"temperatureRange\":\"-18℃\",\"trackingNumber\":\"OCEAN-2025-12-95135\",\"route\":[\"阿德莱德\",\"墨尔本\",\"上海\",\"广州\"],\"temperatureRecords\":\"全程温度稳定，符合要求\"},\"salesTerminal\":{\"warehouse\":\"广州保税区冷库\",\"storageTemperature\":\"-18℃\",\"shelfLife\":\"12个月\",\"saleDate\":\"2025-12-13\",\"qualityCheck\":\"出库前再次检验，品质合格\"}}',1,'2026-01-23 16:00:00','2026-01-25 18:06:19');

/*Table structure for table `product_sku` */

DROP TABLE IF EXISTS `product_sku`;

CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sku_name` varchar(100) NOT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `stock` int DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_sku_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `product_sku` */

insert  into `product_sku`(`id`,`product_id`,`sku_name`,`price`,`stock`,`create_time`,`update_time`) values (1,1,'澳洲和牛西冷 200g','128.00',48,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(2,1,'澳洲和牛西冷 300g','188.00',50,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(3,2,'澳洲和牛眼肉 200g','158.00',39,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(4,2,'澳洲和牛眼肉 300g','238.00',40,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(5,3,'澳洲和牛菲力 200g','188.00',28,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(6,3,'澳洲和牛菲力 300g','288.00',30,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(7,4,'澳洲和牛上脑 200g','118.00',41,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(8,4,'澳洲和牛上脑 300g','178.00',45,'2026-01-20 15:13:35','2026-01-20 15:13:35'),(9,5,'澳洲和牛牛腱 500g','88.00',47,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(10,5,'澳洲和牛牛腱 1kg','168.00',58,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(11,6,'澳洲和牛牛腩 500g','78.00',66,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(12,6,'澳洲和牛牛腩 1kg','148.00',74,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(13,7,'澳洲和牛牛尾 500g','98.00',30,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(14,7,'澳洲和牛牛尾 1kg','188.00',35,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(15,8,'日本和牛西冷 200g','298.00',20,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(16,8,'日本和牛西冷 300g','448.00',20,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(17,9,'美国安格斯肉眼 200g','168.00',37,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(18,9,'美国安格斯肉眼 300g','258.00',40,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(19,10,'国产黑牛菲力 200g','138.00',44,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(20,10,'国产黑牛菲力 300g','208.00',45,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(21,11,'新西兰草饲西冷 200g','98.00',60,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(22,11,'新西兰草饲西冷 300g','148.00',60,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(23,12,'加拿大AAA肉眼 200g','158.00',33,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(24,12,'加拿大AAA肉眼 300g','238.00',35,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(25,13,'澳洲和牛战斧牛排 1.2kg','398.00',30,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(26,14,'国产鲁西黄牛肉 500g','68.00',75,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(27,14,'国产鲁西黄牛肉 1kg','128.00',73,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(28,15,'澳洲和牛板腱 200g','108.00',45,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(29,15,'澳洲和牛板腱 300g','158.00',45,'2026-01-23 16:00:00','2026-01-23 16:00:00'),(32,18,'默认','10.00',0,'2026-01-25 19:47:31','2026-01-25 19:47:31');

/*Table structure for table `review` */

DROP TABLE IF EXISTS `review`;

CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_item_id` bigint NOT NULL COMMENT '订单项ID',
  `rating` tinyint NOT NULL COMMENT '评分（1-5星）',
  `content` text COMMENT '评价内容',
  `image_urls` varchar(500) DEFAULT NULL COMMENT '评价图片（多个图片用逗号分隔）',
  `is_anonymous` tinyint(1) DEFAULT '0' COMMENT '是否匿名评价',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_item_id` (`order_item_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2016469043840475138 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品评价表';

/*Data for the table `review` */

insert  into `review`(`id`,`product_id`,`user_id`,`order_id`,`order_item_id`,`rating`,`content`,`image_urls`,`is_anonymous`,`create_time`,`update_time`) values (1,1,2,1,1,5,'肉质鲜嫩，口感极佳，非常满意的一次购物体验！','https://picsum.photos/300/300?random=10,https://picsum.photos/300/300?random=11',0,'2026-01-20 20:10:23','2026-01-20 20:10:23'),(2,2,2,2,2,4,'口感不错，就是价格稍微有点贵。','https://picsum.photos/300/300?random=12',0,'2026-01-20 20:11:23','2026-01-20 20:11:23'),(3,3,3,3,3,5,'79679687689978',NULL,0,'2026-01-22 12:00:00','2026-01-23 21:27:49'),(4,1,4,1,1,4,'第二次购买，一如既往的好，推荐！',NULL,0,'2026-01-26 10:12:02','2026-01-26 10:12:02'),(5,6,5,2,2,5,'牛腩炖汤很香，家人很喜欢。',NULL,0,'2026-01-26 10:12:02','2026-01-26 10:12:02'),(2015617221470904322,4,2,53,54,5,'11111',NULL,0,'2026-01-26 10:46:09','2026-01-26 10:46:09'),(2015651601346146306,4,2,54,55,5,'213113','https://yuanhaoran.oss-cn-beijing.aliyuncs.com/2026/01/8db415b6-f774-493b-8211-8dbb2ccbb0c7.png',0,'2026-01-26 13:02:45','2026-01-26 13:02:45'),(2015766625469259777,6,2,61,62,5,'12312123',NULL,0,'2026-01-26 20:39:49','2026-01-26 20:39:49'),(2016441550127378434,14,27,101,116,5,'aslihdawkjldqhiwu','https://yuanhaoran.oss-cn-beijing.aliyuncs.com/2026/01/e7040392-ce8e-4dbe-918e-203c56ef7ef2.png',0,'2026-01-28 17:21:44','2026-01-28 17:21:44'),(2016469043840475137,30,29,105,120,5,'21321321',NULL,1,'2026-01-28 19:10:59','2026-01-28 19:10:59');

/*Table structure for table `review_reply` */

DROP TABLE IF EXISTS `review_reply`;

CREATE TABLE `review_reply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '回复ID',
  `review_id` bigint NOT NULL COMMENT '评价ID',
  `user_id` bigint NOT NULL COMMENT '回复用户ID',
  `content` text NOT NULL COMMENT '回复内容',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_review_id` (`review_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价回复表';

/*Data for the table `review_reply` */

insert  into `review_reply`(`id`,`review_id`,`user_id`,`content`,`create_time`) values (1,1,1,'感谢您的好评，我们会继续努力提供优质的牛肉产品！','2026-01-20 21:00:00'),(2,2,1,'感谢您的反馈，我们会考虑调整价格策略，为您提供更具性价比的产品。','2026-01-20 21:01:00');

/*Table structure for table `system_config` */

DROP TABLE IF EXISTS `system_config`;

CREATE TABLE `system_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(50) NOT NULL,
  `config_value` text NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_system_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `system_config` */

insert  into `system_config`(`id`,`config_key`,`config_value`,`description`,`create_time`,`update_time`) values (1,'site_name','牛肉销售平台','网站名称','2026-01-19 18:30:46','2026-01-28 17:19:13'),(2,'site_description','专业的牛肉销售平台','网站描述','2026-01-19 18:30:46','2026-01-28 17:19:13'),(3,'alipay_app_id','2021000000000000','支付宝应用ID','2026-01-19 18:30:46','2026-01-19 18:30:46'),(4,'alipay_gateway','https://openapi.alipaydev.com/gateway.do','支付宝网关','2026-01-19 18:30:46','2026-01-19 18:30:46'),(5,'redis_host','localhost','Redis主机','2026-01-19 18:30:46','2026-01-19 18:30:46'),(6,'redis_port','6379','Redis端口','2026-01-19 18:30:46','2026-01-19 18:30:46'),(7,'jwt_secret','yuanhaoran_jwt_secret_key_2026_dev_secure','JWT密钥','2026-01-19 18:30:46','2026-01-19 18:30:46'),(8,'home_notice','欢迎yhr',NULL,'2026-01-26 10:14:14','2026-01-28 17:19:04'),(9,'home_recommend_ids','1,3,5,8',NULL,'2026-01-26 10:14:14','2026-01-28 17:19:04'),(10,'global_notice','欢迎各位',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13'),(11,'police_no','11111111',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13'),(12,'service_phone','4444444',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13'),(13,'service_wechat','55555555',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13'),(14,'global_notice_enabled','1',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13'),(15,'icp_no','1111',NULL,'2026-01-26 10:14:27','2026-01-28 17:19:13');

/*Table structure for table `user` */

DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `name` varchar(50) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `role` tinyint DEFAULT '0',
  `avatar` varchar(255) DEFAULT NULL,
  `notification_enabled` tinyint DEFAULT '1',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT '0' COMMENT '0正常 1已注销',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_username` (`username`),
  UNIQUE KEY `idx_user_phone` (`phone`),
  UNIQUE KEY `idx_user_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `user` */

insert  into `user`(`id`,`username`,`password`,`name`,`phone`,`email`,`role`,`avatar`,`notification_enabled`,`create_time`,`update_time`,`status`) values (2,'user11','$2a$10$Y40F4uhngtmpvdHMeWvr7.xVG7lG//crDY4tTRwdmjlBFrNoDTJqG','用户1','18438339624','',0,'https://yuanhaoran.oss-cn-beijing.aliyuncs.com/2026/01/a64ae544-678f-4820-b571-7b655227c201.png',1,'2026-01-20 20:05:23','2026-01-28 17:17:45',0),(6,'admin','$2a$10$YOu9aSXl15tJM8YaqLOxNuMOkKdmSApA9tAgNGuNE/sb9zmAO1clm','管理员','13800138000','admin@example.com',1,NULL,1,'2026-01-25 18:03:11','2026-01-25 18:03:11',0),(7,'merchant','$2a$10$8jsD98u5dp/H8RhZpvSJyuf4XV8rg/DfFnPAuvdIdiR6FV0Xbjk6K','商家发货员','13900139000','merchant@example.com',2,NULL,1,'2026-01-26 10:12:02','2026-01-26 10:12:45',0),(27,'yhr','$2a$10$9Ubx8wHC3E1wVFgxkCcBhONbBg1c6Hxluu//x0Ksh6wlTB5yMuZzu','yhr12','18438339611','1839429592@qq.com',0,'https://yuanhaoran.oss-cn-beijing.aliyuncs.com/2026/01/49ddc12d-aeeb-47d0-85de-09bf1202fc18.png',1,'2026-01-28 17:12:14','2026-01-30 16:08:59',1),(30,'123','$2a$10$1XL/vmTTY4fp88XvIR9aJ.B3D8pBbk8i.tTnHVZHakSr22EKWt0gy','huitaiyang HUITAIYANG','18438339623',NULL,0,'',1,'2026-01-30 16:10:03','2026-01-30 16:11:59',1);

/*Table structure for table `user_coupon` */

DROP TABLE IF EXISTS `user_coupon`;

CREATE TABLE `user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券模板ID',
  `coupon_name` varchar(100) NOT NULL COMMENT '优惠券名称(快照)',
  `type` tinyint NOT NULL COMMENT '类型(1:满减,2:折扣)',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '满减金额',
  `discount` decimal(10,2) DEFAULT NULL COMMENT '折扣(0-1)',
  `min_spend` decimal(10,2) DEFAULT '0.00' COMMENT '门槛',
  `start_time` datetime NOT NULL COMMENT '可用开始时间(快照)',
  `end_time` datetime NOT NULL COMMENT '模板结束时间(快照)',
  `expire_time` datetime NOT NULL COMMENT '用户券过期时间(领取后有效期控制)',
  `scope_type` tinyint DEFAULT '0' COMMENT '适用范围(0全场,1指定商品)',
  `product_id` bigint DEFAULT NULL COMMENT '指定商品ID',
  `status` tinyint DEFAULT '0' COMMENT '状态(0未使用,1已使用,2已过期)',
  `receive_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint DEFAULT NULL COMMENT '使用的订单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_coupon_once` (`user_id`,`coupon_id`),
  KEY `idx_user_coupon_user_id` (`user_id`),
  KEY `idx_user_coupon_coupon_id` (`coupon_id`),
  KEY `idx_user_coupon_status` (`status`),
  KEY `idx_user_coupon_expire` (`expire_time`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户已领取优惠券表';

/*Data for the table `user_coupon` */

insert  into `user_coupon`(`id`,`user_id`,`coupon_id`,`coupon_name`,`type`,`amount`,`discount`,`min_spend`,`start_time`,`end_time`,`expire_time`,`scope_type`,`product_id`,`status`,`receive_time`,`use_time`,`order_id`) values (1,2,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-19 00:00:00',0,NULL,1,'2026-01-20 20:05:23','2026-01-26 10:20:39',52),(2,2,2,'满200减50',1,'50.00',NULL,'200.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-19 00:00:00',0,NULL,0,'2026-01-20 20:05:23',NULL,NULL),(3,3,3,'全场9折券',2,NULL,'0.90','0.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-01-28 00:00:00',0,NULL,0,'2026-01-21 18:09:48',NULL,NULL),(4,3,4,'牛腩专享满50减5',1,'5.00',NULL,'50.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-05 00:00:00',1,6,0,'2026-01-21 18:09:48',NULL,NULL),(10,3,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-24 12:36:04',0,NULL,1,'2026-01-25 12:36:04','2026-01-25 12:40:23',40),(11,5,3,'全场9折券',2,NULL,'0.90','0.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-01 18:12:57',0,NULL,0,'2026-01-25 18:12:57',NULL,NULL),(12,5,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-24 18:13:33',0,NULL,3,'2026-01-25 18:13:33',NULL,44),(13,2,3,'全场9折券',2,NULL,'0.90','0.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-01 19:59:40',0,NULL,1,'2026-01-25 19:59:40','2026-01-28 14:35:27',91),(14,2,6,'满50件20',1,'20.00',NULL,'50.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-29 15:51:15',0,NULL,1,'2026-01-26 15:51:15','2026-01-26 20:36:56',61),(15,2,7,'八折券',2,NULL,'0.80','0.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-30 15:27:29',0,NULL,1,'2026-01-27 15:27:29','2026-01-27 15:48:58',65),(16,11,7,'八折券',2,NULL,'0.80','0.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-30 19:09:11',0,NULL,0,'2026-01-27 19:09:11',NULL,NULL),(17,11,4,'牛腩专享满50减5',1,'5.00',NULL,'50.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-11 19:10:04',1,6,0,'2026-01-27 19:10:04',NULL,NULL),(18,11,3,'全场9折券',2,NULL,'0.90','0.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-03 19:23:48',0,NULL,1,'2026-01-27 19:23:48','2026-01-27 21:22:38',71),(19,11,6,'满50件20',1,'20.00',NULL,'50.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-30 19:51:06',0,NULL,0,'2026-01-27 19:51:06',NULL,NULL),(20,11,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-26 21:46:28',0,NULL,0,'2026-01-27 21:46:28',NULL,NULL),(21,2,4,'牛腩专享满50减5',1,'5.00',NULL,'50.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-12 00:56:41',1,6,3,'2026-01-28 00:56:41',NULL,83),(22,2,10,'11',1,'1.00',NULL,'10.00','2026-01-04 00:00:00','2026-01-31 00:00:00','2026-01-29 14:55:27',0,NULL,1,'2026-01-28 14:55:27','2026-01-28 16:12:34',99),(23,21,9,'满100减20',1,'20.00',NULL,'100.00','2026-01-25 00:00:00','2026-01-31 00:00:00','2026-01-29 15:30:00',1,7,0,'2026-01-28 15:30:00',NULL,NULL),(24,21,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-27 15:30:13',0,NULL,1,'2026-01-28 15:30:13','2026-01-28 15:31:07',93),(25,24,1,'满100减20',1,'20.00',NULL,'100.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-27 16:00:01',0,NULL,1,'2026-01-28 16:00:01','2026-01-28 16:06:57',97),(26,26,6,'满50件20',1,'20.00',NULL,'50.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-31 00:00:00',0,NULL,0,'2026-01-28 16:35:27',NULL,NULL),(27,27,6,'满50件20',1,'20.00',NULL,'50.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-31 00:00:00',0,NULL,1,'2026-01-28 17:12:49','2026-01-28 17:16:21',101),(28,27,3,'全场9折券',2,NULL,'0.90','0.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-04 17:12:51',0,NULL,1,'2026-01-28 17:12:51','2026-01-28 18:13:00',103),(29,27,4,'牛腩专享满50减5',1,'5.00',NULL,'50.00','2026-01-01 00:00:00','2026-12-31 23:59:59','2026-02-12 17:12:51',1,6,0,'2026-01-28 17:12:51',NULL,NULL),(30,29,6,'满50件20',1,'20.00',NULL,'50.00','2026-01-26 00:00:00','2026-01-31 00:00:00','2026-01-31 00:00:00',0,NULL,1,'2026-01-28 19:00:55','2026-01-28 19:04:02',105);

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
