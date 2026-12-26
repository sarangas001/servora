CREATE TABLE `employee` (
  `id` int NOT NULL,
  `status` tinyint DEFAULT NULL,
  `user_id` int DEFAULT NULL,
  `business_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_employee_user` (`user_id`),
  KEY `idx_employee_business` (`business_id`),
  CONSTRAINT `fk_employee_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_employee_business` FOREIGN KEY (`business_id`) REFERENCES `business` (`id`),
  CONSTRAINT `employee_chk_status` CHECK (`status` BETWEEN 0 AND 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `employee_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `employee_seq` VALUES (1);