## 将我本地的vue.js (vscode)和SpringBoot（IDEA）上传到阿里云服务器的步骤

1. 前端在Terminal输入npm run build  # 生成dist文件夹
2. 后端在maven插件中点击package或install会生成target文件夹，内含.jar文件
3. 上述两个文件都上传到服务器中， 配置etc/nginx/conf.d/my.conf 确定服务器上dist文件夹的位置
4. 启动nginx：检查 Nginx 是否正常运行：
    - sudo systemctl status nginx
    如果未运行，启动它：
    - sudo systemctl start nginx
    检查 Nginx 配置语法：
    - sudo nginx -t
    如果有错误，修正后重启 Nginx：
    - sudo systemctl restart nginx
    确认 Nginx 监听了 80 端口：
    - sudo netstat -tulnp | grep nginx
    //更改后重启：
    //- nginx -s reload

5. 确保websocket启动：
    * 配置 Nginx 代理 WebSocket
    修改您的 Nginx 配置（/etc/nginx/conf.d/my.conf），添加 WebSocket 支持：

    * 关键配置项
    ```
    nginx
    server {
        listen 80;
        server_name 8.148.213.205;

        # WebSocket 代理配置
        location /ws/ {
            proxy_pass http://localhost:8080;
            proxy_http_version 1.1;
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection "upgrade";
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }

        # 其他配置（API、静态文件等）...
    }
    ```
    * 重载 Nginx
        bash
        sudo nginx -t       # 测试配置
        sudo systemctl reload nginx

6. ==**启动SpringBoot：**==
    * 启动： 
    * 第二行是确定配置文件的目录
    * 查看已经启动的：sudo netstat -tulnp | grep 8080
    * 重启要先删除： sudo kill -9 17445 
    （在Linux/Unix系统中，kill -9 是一个强制终止进程的命令）
    *   nohup java -jar \
            -Dspring.profiles.active=prod \
            -Dserver.port=8080 \
            -Dlogging.file.path=/opt/web01/logs \
            -Dfile.upload-path=/opt/web01/uploads/ \
            -Xms512m \
            -Xmx1024m \
            -XX:+UseG1GC \
            -XX:+UseStringDeduplication \
            /opt/web-server-1.0.0.jar > /opt/web01/logs/app.log 2>&1 &
  
  

7. 启动MySQL: 
    * systemctl status mysqld
    * systemctl start mysqld
    * 找到文件位置：which mysql
    * cd /usr/bin
    * mysql -u root -p
    * 输入密码进入sql
    * source /var/SQL/database.sql

    * show databases;
    * use web01_user_db;


* ==**如果有问题想查看SpringBoot.log在哪里**==:
    正确运行方式:
    6中的--spring.profiles.active=prod > app.log 2>&1 &
     app.log 2>&1 & 是日志重定向
    * app.log ：将标准输出（STDOUT）重定向到 ==**当前目录的app.log文件**==（文件不存在则自动创建, 当前目录就是输入命令的目录）（> /opt/app.log 2>&1 &则是在/opt目录）。
    * 2>&1 ：将标准错误（STDERR）合并到标准输出流，实现所有日志统一写入同一文件
    * & - 后台运行: 将进程置于后台执行，释放当前终端

* ==**重点 新版本.jar文件的启动方法**==：
nohup java -jar \
    -Dspring.profiles.active=prod \
    -Dserver.port=8080 \
    -Dlogging.file.path=/opt/web01/logs \
    -Dfile.upload-path=/opt/web01/uploads/ \
    -Xms512m \
    -Xmx1024m \
    -XX:+UseG1GC \
    -XX:+UseStringDeduplication \
    /opt/web-server-1.0.0.jar > /opt/web01/logs/app.log 2>&1 &

    