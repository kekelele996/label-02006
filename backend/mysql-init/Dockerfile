FROM mysql:8.0

# 设置环境变量确保 UTF-8 编码
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8

# 复制初始化脚本到镜像中（避免挂载编码问题）
COPY schema.sql /docker-entrypoint-initdb.d/init.sql

# 确保脚本编码正确
RUN chmod 644 /docker-entrypoint-initdb.d/init.sql
