-- Nacos 2.4.x 官方 schema 不内置默认用户；预置开发环境管理员 nacos/nacos
USE nacos_config;
INSERT IGNORE INTO users (username, password, enabled) VALUES ('nacos', '$2a$10$cuhc35jl4X2RhY22Doz/1.Bj1osvRcBOoMKxSY0NgXQ5H6kSuiZ2m', 1);
INSERT IGNORE INTO roles (username, role) VALUES ('nacos', 'ROLE_ADMIN');
