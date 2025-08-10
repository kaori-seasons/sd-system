#!/bin/bash

echo "启动SD管理系统..."

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java环境，请先安装Java 8或更高版本"
    exit 1
fi

# 检查Maven环境
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven环境，请先安装Maven"
    exit 1
fi

# 检查Node.js环境
if ! command -v node &> /dev/null; then
    echo "错误: 未找到Node.js环境，请先安装Node.js"
    exit 1
fi

# 检查MySQL服务
echo "检查MySQL服务..."
if ! mysqladmin ping -h localhost -u root -p123456 --silent; then
    echo "警告: MySQL服务未启动或连接失败，请确保MySQL服务正在运行"
    echo "请手动启动MySQL服务或检查连接配置"
fi

# 启动后端服务
echo "启动后端服务..."
cd backend
mvn spring-boot:run &
BACKEND_PID=$!

# 等待后端服务启动
echo "等待后端服务启动..."
sleep 10

# 启动前端服务
echo "启动前端服务..."
cd ../frontend
npm install
npm run dev &
FRONTEND_PID=$!

echo "SD管理系统启动完成！"
echo "后端服务: http://localhost:8080"
echo "前端服务: http://localhost:8081"
echo ""
echo "按 Ctrl+C 停止服务"

# 等待用户中断
trap "echo '正在停止服务...'; kill $BACKEND_PID $FRONTEND_PID; exit" INT
wait 