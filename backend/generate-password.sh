#!/bin/bash
# 生成 BCrypt 密码哈希的脚本
# 用法: ./generate-password.sh <password>

if [ -z "$1" ]; then
    echo "用法: ./generate-password.sh <password>"
    echo "示例: ./generate-password.sh admin123"
    exit 1
fi

# 使用 htpasswd 生成 BCrypt 哈希（需要安装 apache2-utils）
# 或者使用 Python
python3 -c "
import bcrypt
password = '$1'.encode('utf-8')
hashed = bcrypt.hashpw(password, bcrypt.gensalt(rounds=10))
print('BCrypt Hash:', hashed.decode('utf-8'))
"
