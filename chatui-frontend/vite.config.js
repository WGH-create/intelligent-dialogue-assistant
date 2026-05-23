import {defineConfig} from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
    plugins: [react()],
    server: {
        port: 10010,
        proxy: {
            '/api': {
                target: 'http://localhost:8080', // Spring Boot 后端端口
                changeOrigin: true,
                rewrite: path => path.replace(/^\/api/, ''),
                // 流式 SSE 代理：避免缓冲导致连接长期不关闭
                configure: (proxy) => {
                    proxy.on('proxyRes', (proxyRes) => {
                        if (proxyRes.headers['content-type']?.includes('text/event-stream')) {
                            proxyRes.headers['cache-control'] = 'no-cache';
                            proxyRes.headers['x-accel-buffering'] = 'no';
                        }
                    });
                },
            },
        },
    },
});
