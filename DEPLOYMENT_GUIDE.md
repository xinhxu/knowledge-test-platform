# 知识测试平台 - 部署指南

## 📋 概述

本指南提供了知识测试平台的完整部署流程，包括后端服务、管理后台和用户答题界面的部署配置。

## 🏗️ 系统架构

### 组件概览
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   管理后台       │    │   后端服务       │    │  用户答题界面    │
│   (Vue 3)       │◄──►│ (Spring Boot)   │◄──►│   (Vue 3)       │
│   Port: 5173    │    │   Port: 8080    │    │   Port: 5174    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                        │                        │
         └────────────────────────┼────────────────────────┘
                                  │
                          ┌─────────────────┐
                          │    MySQL        │
                          │   Database      │
                          └─────────────────┘
```

## 🚀 部署环境要求

### 服务器要求
- **操作系统**: Linux (推荐Ubuntu 20.04+ 或 CentOS 7+)
- **内存**: 最低2GB，推荐4GB+
- **CPU**: 最低1核，推荐2核+
- **磁盘空间**: 最低10GB可用空间
- **网络**: 公网IP或域名，开放必要端口

### 软件依赖
- **Java**: OpenJDK 17
- **MySQL**: 8.0+
- **Node.js**: 18.x+
- **Nginx**: 1.18+ (推荐)
- **Maven**: 3.8+

## 📦 后端服务部署

### 1. 环境准备
```bash
# 安装Java 17
sudo apt update
sudo apt install openjdk-17-jdk

# 验证Java安装
java -version

# 安装Maven
sudo apt install maven
mvn -version

# 安装MySQL
sudo apt install mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql
```

### 2. 数据库配置
```bash
# 登录MySQL
sudo mysql -u root -p

# 创建数据库
CREATE DATABASE knowledge_test_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建用户并授权
CREATE USER 'ktp_user'@'%' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON knowledge_test_platform.* TO 'ktp_user'@'%';
FLUSH PRIVILEGES;

# 退出MySQL
EXIT;

# 导入表结构
mysql -u ktp_user -p knowledge_test_platform < database/init.sql
```

### 3. 应用配置

创建配置文件 `src/main/resources/application-prod.yml`:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/knowledge_test_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC
    username: ktp_user
    password: your_secure_password
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

  # 文件上传配置
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 20MB

# MyBatis Plus配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

# 应用配置
app:
  jwt-secret: your_jwt_secret_key_here_min_32_chars
  jwt-expiration: 86400000 # 24小时
  frontend-url: http://your-domain.com
  admin-frontend-url: http://admin.your-domain.com

# CORS配置
cors:
  allowed-origins:
    - http://your-domain.com
    - http://admin.your-domain.com
  allowed-methods: GET,POST,PUT,DELETE,OPTIONS
  allowed-headers: '*'
  allow-credentials: true
```

### 4. 构建和部署
```bash
# 进入后端目录
cd backend

# 构建应用
mvn clean package -DskipTests

# 创建部署目录
sudo mkdir -p /opt/knowledge-test-platform
sudo cp target/knowledge-test-platform-1.0.0.jar /opt/knowledge-test-platform/
sudo cp src/main/resources/application-prod.yml /opt/knowledge-test-platform/

# 创建系统用户
sudo useradd -r -s /bin/false ktp
sudo chown -R ktp:ktp /opt/knowledge-test-platform
```

### 5. 创建系统服务

创建 `/etc/systemd/system/knowledge-test-platform.service`:

```ini
[Unit]
Description=Knowledge Test Platform Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=ktp
WorkingDirectory=/opt/knowledge-test-platform
ExecStart=/usr/bin/java -jar knowledge-test-platform-1.0.0.jar --spring.config.location=application-prod.yml
SuccessExitStatus=143
Restart=always
RestartSec=10

# 安全配置
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=full
ProtectHome=true

[Install]
WantedBy=multi-user.target
```

### 6. 启动服务
```bash
# 重新加载systemd配置
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start knowledge-test-platform

# 设置开机启动
sudo systemctl enable knowledge-test-platform

# 检查服务状态
sudo systemctl status knowledge-test-platform

# 查看日志
sudo journalctl -u knowledge-test-platform -f
```

## 🖥️ 前端应用部署

### 管理后台部署

#### 1. 环境准备
```bash
# 安装Node.js 18
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs

# 验证安装
node --version
npm --version
```

#### 2. 构建管理后台
```bash
cd admin-frontend

# 安装依赖
npm install

# 创建生产环境配置 .env.production
echo "VITE_API_BASE_URL=http://your-domain.com:8080/api/v1" > .env.production
echo "VITE_APP_TITLE=知识测试平台管理后台" >> .env.production
echo "VITE_APP_VERSION=1.0.0" >> .env.production

# 构建应用
npm run build
```

#### 3. 用户答题界面部署
```bash
cd user-frontend

# 安装依赖
npm install

# 创建生产环境配置 .env.production
echo "VITE_API_BASE_URL=http://your-domain.com:8080/api/v1" > .env.production
echo "VITE_APP_TITLE=知识测试平台" >> .env.production
echo "VITE_APP_VERSION=1.0.0" >> .env.production

# 构建应用
npm run build
```

## 🌐 Nginx配置

### 1. 安装Nginx
```bash
sudo apt install nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```

### 2. 配置管理后台
创建 `/etc/nginx/sites-available/admin-ktp`:

```nginx
server {
    listen 80;
    server_name admin.your-domain.com;
    
    # 重定向到HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name admin.your-domain.com;
    
    # SSL配置
    ssl_certificate /etc/ssl/certs/admin-ktp.crt;
    ssl_certificate_key /etc/ssl/private/admin-ktp.key;
    
    # 根目录指向管理后台构建结果
    root /var/www/admin-ktp/dist;
    index index.html;
    
    # 前端路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # 静态文件缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
    
    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/javascript application/xml+rss application/json;
    
    # 安全头
    add_header X-Frame-Options "DENY" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;
    add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; frame-ancestors 'none';";
}
```

### 3. 配置用户答题界面
创建 `/etc/nginx/sites-available/user-ktp`:

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 重定向到HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;
    
    # SSL配置
    ssl_certificate /etc/ssl/certs/user-ktp.crt;
    ssl_certificate_key /etc/ssl/private/user-ktp.key;
    
    # 根目录指向用户前端构建结果
    root /var/www/user-ktp/dist;
    index index.html;
    
    # 前端路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # 静态文件缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
    
    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/javascript application/xml+rss application/json;
    
    # 安全头
    add_header X-Frame-Options "DENY" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;
    add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; frame-ancestors 'none';";
}
```

### 4. 配置API反向代理
创建 `/etc/nginx/sites-available/api-ktp`:

```nginx
server {
    listen 80;
    server_name api.your-domain.com;
    
    # 重定向到HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.your-domain.com;
    
    # SSL配置
    ssl_certificate /etc/ssl/certs/api-ktp.crt;
    ssl_certificate_key /etc/ssl/private/api-ktp.key;
    
    # 后端API反向代理
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超时设置
        proxy_connect_timeout 300;
        proxy_send_timeout 300;
        proxy_read_timeout 300;
        
        # 请求大小限制
        client_max_body_size 20m;
    }
    
    # 健康检查
    location /health {
        access_log off;
        proxy_pass http://localhost:8080/actuator/health;
        proxy_set_header Host $host;
    }
    
    # 安全头
    add_header X-Frame-Options "DENY" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;
}
```

### 5. 启用配置
```bash
# 创建符号链接
sudo ln -s /etc/nginx/sites-available/admin-ktp /etc/nginx/sites-enabled/
sudo ln -s /etc/nginx/sites-available/user-ktp /etc/nginx/sites-enabled/
sudo ln -s /etc/nginx/sites-available/api-ktp /etc/nginx/sites-enabled/

# 部署前端文件
sudo mkdir -p /var/www/admin-ktp /var/www/user-ktp
sudo cp -r admin-frontend/dist/* /var/www/admin-ktp/
sudo cp -r user-frontend/dist/* /var/www/user-ktp/
sudo chown -R www-data:www-data /var/www/admin-ktp /var/www/user-ktp

# 测试Nginx配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

## 🔐 SSL证书配置

### 使用Let's Encrypt (推荐)
```bash
# 安装Certbot
sudo apt install certbot python3-certbot-nginx

# 为域名申请证书
sudo certbot --nginx -d your-domain.com -d admin.your-domain.com -d api.your-domain.com

# 证书自动续期
sudo certbot renew --dry-run
```

### 自签名证书 (开发环境)
```bash
# 创建证书目录
sudo mkdir -p /etc/ssl/certs /etc/ssl/private

# 生成自签名证书
sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout /etc/ssl/private/user-ktp.key \
  -out /etc/ssl/certs/user-ktp.crt \
  -subj "/C=CN/ST=Beijing/L=Beijing/O=KTP/CN=your-domain.com"

# 为其他域名重复此过程
```

## 📊 监控和维护

### 1. 日志监控
```bash
# 后端日志
sudo tail -f /var/log/journal/ktp/journal.log

# Nginx访问日志
sudo tail -f /var/log/nginx/access.log

# Nginx错误日志
sudo tail -f /var/log/nginx/error.log
```

### 2. 性能监控
创建监控脚本 `monitor.sh`:

```bash
#!/bin/bash
echo "=== 系统状态监控 ==="
date
echo "CPU使用率:"
mpstat 1 1 | tail -1 | awk '{print 100-$NF"%"}'
echo "内存使用:"
free -h | grep Mem | awk '{print $3"/"$2" ("$3/$2*100"%)"}'
echo "磁盘使用:"
df -h / | tail -1 | awk '{print $5" used"}'
echo "后端服务状态:"
systemctl is-active knowledge-test-platform
echo "Nginx状态:"
systemctl is-active nginx
```

### 3. 备份策略
创建备份脚本 `backup.sh`:

```bash
#!/bin/bash
BACKUP_DIR="/backup/ktp"
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
mysqldump -u ktp_user -p knowledge_test_platform > $BACKUP_DIR/db_backup_$DATE.sql

# 备份应用配置
cp /opt/knowledge-test-platform/application-prod.yml $BACKUP_DIR/config_$DATE.yml

# 压缩备份
tar -czf $BACKUP_DIR/ktp_backup_$DATE.tar.gz $BACKUP_DIR/db_backup_$DATE.sql $BACKUP_DIR/config_$DATE.yml

# 清理旧备份 (保留7天)
find $BACKUP_DIR -name "*.tar.gz" -mtime +7 -delete

echo "备份完成: $BACKUP_DIR/ktp_backup_$DATE.tar.gz"
```

## 🔧 故障排除

### 常见问题

#### 1. 后端服务无法启动
```bash
# 检查Java进程
ps aux | grep java

# 检查端口占用
netstat -tlnp | grep :8080

# 检查日志
sudo journalctl -u knowledge-test-platform -n 50
```

#### 2. 数据库连接问题
```bash
# 测试数据库连接
mysql -u ktp_user -p -h localhost knowledge_test_platform

# 检查MySQL配置
grep -r "bind-address" /etc/mysql/
```

#### 3. Nginx配置错误
```bash
# 测试配置
sudo nginx -t

# 重新加载配置
sudo nginx -s reload
```

#### 4. 前端页面404错误
```bash
# 检查文件权限
ls -la /var/www/admin-ktp/

# 检查Nginx配置
grep -r "root" /etc/nginx/sites-enabled/
```

## 🚀 Docker部署方案 (可选)

创建 `docker-compose.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: knowledge_test_platform
      MYSQL_USER: ktp_user
      MYSQL_PASSWORD: your_password
      MYSQL_ROOT_PASSWORD: root_password
    volumes:
      - mysql_data:/var/lib/mysql
      - ./database/init.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    restart: unless-stopped

  backend:
    build: ./backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/knowledge_test_platform
      SPRING_DATASOURCE_USERNAME: ktp_user
      SPRING_DATASOURCE_PASSWORD: your_password
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    restart: unless-stopped

  nginx:
    image: nginx:alpine
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
      - ./admin-frontend/dist:/usr/share/nginx/html/admin
      - ./user-frontend/dist:/usr/share/nginx/html/user
    ports:
      - "80:80"
      - "443:443"
    depends_on:
      - backend
    restart: unless-stopped

volumes:
  mysql_data:
```

## 📞 部署后验证

### 1. 服务健康检查
```bash
# API健康检查
curl -f http://api.your-domain.com/api/v1/actuator/health || echo "API健康检查失败"

# 前端页面访问
curl -f http://admin.your-domain.com || echo "管理后台访问失败"
curl -f http://your-domain.com || echo "用户页面访问失败"
```

### 2. 功能验证
- [ ] 管理后台登录功能
- [ ] 测试创建和管理功能
- [ ] 用户答题功能
- [ ] 结果统计功能
- [ ] 数据导出功能

### 3. 性能测试
```bash
# 使用ab进行压力测试
ab -n 1000 -c 100 http://api.your-domain.com/api/v1/public/tests
```

## 📋 维护计划

### 日常维护
- 每日检查服务状态和日志
- 每周备份数据库
- 每月检查系统更新

### 定期更新
- 每季度更新依赖包
- 每半年进行安全审计
- 每年评估性能和容量需求

部署完成！如需帮助，请联系技术支持团队。