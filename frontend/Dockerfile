# 构建阶段
FROM node:18-alpine AS builder

WORKDIR /app

# 配置npm使用淘宝镜像源加速
RUN npm config set registry https://registry.npmmirror.com

# 复制package.json和package-lock.json并安装依赖
# 使用npm ci替代npm install，速度更快且更可靠
COPY package*.json ./
RUN npm ci

# 复制源代码并构建
COPY . .
RUN npm run build

# 生产阶段
FROM nginx:alpine

# 复制构建产物到nginx
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
