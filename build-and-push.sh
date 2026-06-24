#!/bin/bash
# ============================================================
# build-and-push.sh
# 功能：批量构建所有服务的 Docker 镜像，并推送到 Harbor 私有仓库
# 执行位置：必须放在 spzx-parent-1/ 父工程根目录下执行
# 前置条件：已完成 mvn clean package -DskipTests 打包
# ============================================================

# Harbor 配置（根据你的实际环境修改）
HARBOR_IP="192.168.252.132:85"          # Harbor 服务器 IP
HARBOR_PROJECT="spzx"               # Harbor 中的项目名称
VERSION="1.0-SNAPSHOT"              # 镜像版本号（与 pom.xml 中的 version 一致）
HARBOR_USER="admin"                 # Harbor 登录账号
HARBOR_PASS="Harbor12345"           # Harbor 登录密码

# -----------------------------------------------------------
# Step 0: 登录 Harbor（只需执行一次，后续会保持登录状态）
# -----------------------------------------------------------
echo "===== Step 0: 登录 Harbor ====="
docker login ${HARBOR_IP} -u ${HARBOR_USER} -p ${HARBOR_PASS}

if [ $? -ne 0 ]; then
    echo "[错误] Harbor 登录失败，请检查 IP、账号密码是否正确"
    exit 1
fi

# -----------------------------------------------------------
# 定义服务列表
# 格式：目录名:jar前缀:端口（仅用于信息展示，端口不参与实际构建）
# -----------------------------------------------------------
declare -a SERVICES=(
    "spzx-manager:spzx-manager:8501"
    "spzx-server-gateway:spzx-server-gateway:8500"
    "spzx-service/service-product:service-product:8511"
    "spzx-service/service-user:service-user:8512"
    "spzx-service/service-cart:service-cart:8513"
    "spzx-service/service-order:service-order:8514"
    "spzx-service/service-pay:service-pay:8515"
)

TOTAL=${#SERVICES[@]}
CURRENT=0

# -----------------------------------------------------------
# Step 1: 逐个服务构建镜像并推送
# -----------------------------------------------------------
echo ""
echo "===== Step 1: 开始构建并推送 ${TOTAL} 个服务 ====="

for service in "${SERVICES[@]}"; do
    # 用冒号分割字符串：目录名、jar前缀、端口
    IFS=':' read -r dir jar_prefix port <<< "$service"
    
    # 镜像完整名称：IP/项目名/服务名:版本号
    image_name="${HARBOR_IP}/${HARBOR_PROJECT}/${jar_prefix}:${VERSION}"
    
    CURRENT=$((CURRENT + 1))
    echo ""
    echo "===== [${CURRENT}/${TOTAL}] 正在处理: ${jar_prefix} ====="
    echo "目录: ${dir}"
    echo "镜像: ${image_name}"
    
    # 进入服务目录
    cd "${dir}" || {
        echo "[错误] 无法进入目录: ${dir}"
        exit 1
    }
    
    # 构建 Docker 镜像
    echo "--> 构建镜像..."
    docker build -t "${image_name}" .
    
    if [ $? -ne 0 ]; then
        echo "[错误] ${jar_prefix} 镜像构建失败"
        exit 1
    fi
    
    # 推送到 Harbor
    echo "--> 推送镜像到 Harbor..."
    docker push "${image_name}"
    
    if [ $? -ne 0 ]; then
        echo "[错误] ${jar_prefix} 镜像推送失败"
        exit 1
    fi
    
    echo "[成功] ${image_name}"
    
    # 返回父工程根目录
    cd - > /dev/null || exit 1
done

# -----------------------------------------------------------
# 完成
# -----------------------------------------------------------
echo ""
echo "============================================================"
echo "全部 ${TOTAL} 个服务构建并推送完成！"
echo "============================================================"
echo ""
echo "请在浏览器访问 Harbor 查看镜像："
echo "  http://${HARBOR_IP}/harbor/projects/${HARBOR_PROJECT}/repositories"
echo ""