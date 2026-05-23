import axios from 'axios';

// 适配后端 /api/xiaoyun/chat 接口，参数为 memoryId 和 message
export default async function ddlApi(memoryId, message) {
    const res = await axios.post('/api/xiaoyun/chat', {
        memoryId,
        message,
    });
    // 假设后端返回 { result: 'xxx' }
    return res.data ;
}
