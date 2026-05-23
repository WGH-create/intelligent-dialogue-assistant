import React, {useState, useRef, useEffect, useCallback} from 'react';
import Chat, {Bubble} from '@chatui/core';
import ReactMarkdown from 'react-markdown';
import axios from 'axios';

let msgIdCounter = 0;
const nextMsgId = () => `msg-${++msgIdCounter}`;

const BOT_AVATAR = 'https://gw.alicdn.com/imgextra/i2/O1CN01fPEB9P1ylYWgaDuVR_!!6000000006619-0-tps-132-132.jpg';

/** 解析 Spring SSE（text/event-stream）增量数据 */
function parseSseBuffer(buffer, chunk) {
    const combined = buffer + chunk;
    const parts = combined.split('\n\n');
    const remainder = combined.endsWith('\n\n') ? '' : (parts.pop() || '');

    let text = '';
    for (const part of parts) {
        for (const line of part.split('\n')) {
            if (line.startsWith('data:')) {
                text += line.slice(5).replace(/^\s/, '');
            } else if (line && !line.startsWith('event:') && !line.startsWith('id:') && !line.startsWith(':')) {
                text += line;
            }
        }
    }
    return {text, buffer: remainder};
}

/** 带空闲超时的 read，避免连接不关闭时 isStreaming 一直为 true */
async function readWithIdleTimeout(reader, idleMs = 3000) {
    let idleTimer;
    const resetIdle = (resolve, reject) => {
        clearTimeout(idleTimer);
        idleTimer = setTimeout(() => {
            reject(new Error('STREAM_IDLE_TIMEOUT'));
        }, idleMs);
    };
    return new Promise((resolve, reject) => {
        resetIdle(resolve, reject);
        reader.read().then((result) => {
            clearTimeout(idleTimer);
            resolve(result);
        }).catch((err) => {
            clearTimeout(idleTimer);
            reject(err);
        });
    });
}

function ChatInput({fileInputRef, uploading, isStreaming, onSend, onFileUpload}) {
    const [inputValue, setInputValue] = useState('');
    const disabled = uploading || isStreaming;

    const handleKeyPress = (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            if (inputValue.trim() && !disabled) {
                onSend('text', inputValue);
                setInputValue('');
            }
        }
    };

    const handleSendClick = () => {
        if (inputValue.trim() && !disabled) {
            onSend('text', inputValue);
            setInputValue('');
        }
    };

    return (
        <div style={{
            display: 'flex',
            alignItems: 'center',
            padding: '12px 16px',
            background: '#fff',
            borderTop: '1px solid #e8e8e8',
            gap: '8px'
        }}>
            <input
                ref={fileInputRef}
                type="file"
                style={{display: 'none'}}
                onChange={onFileUpload}
                accept=".txt,.pdf,.doc,.docx,.md"
            />
            <button
                onClick={() => fileInputRef.current?.click()}
                disabled={disabled}
                style={{
                    width: '40px',
                    height: '40px',
                    borderRadius: '8px',
                    border: 'none',
                    background: disabled ? '#bdc3c7' : '#ff6b6b',
                    color: '#fff',
                    fontSize: '18px',
                    cursor: disabled ? 'not-allowed' : 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    transition: 'background 0.2s',
                    flexShrink: 0
                }}
                title={uploading ? '上传中...' : isStreaming ? '回复中...' : '上传文件'}
            >
                {uploading ? '⏳' : '📎'}
            </button>
            <input
                type="text"
                value={inputValue}
                onChange={(e) => setInputValue(e.target.value)}
                onKeyPress={handleKeyPress}
                placeholder={isStreaming ? '小云正在回复，请稍候...' : '请输入你的问题'}
                disabled={disabled}
                style={{
                    flex: 1,
                    padding: '10px 14px',
                    borderRadius: '8px',
                    border: '1px solid #d9d9d9',
                    fontSize: '14px',
                    outline: 'none',
                    transition: 'border-color 0.2s',
                    background: disabled ? '#f5f5f5' : '#fff'
                }}
                onFocus={(e) => e.target.style.borderColor = '#40a9ff'}
                onBlur={(e) => e.target.style.borderColor = '#d9d9d9'}
            />
            <button
                onClick={handleSendClick}
                disabled={!inputValue.trim() || disabled}
                style={{
                    padding: '10px 20px',
                    borderRadius: '8px',
                    border: 'none',
                    background: (!inputValue.trim() || disabled) ? '#d9d9d9' : '#1890ff',
                    color: '#fff',
                    fontSize: '14px',
                    fontWeight: 'bold',
                    cursor: (!inputValue.trim() || disabled) ? 'not-allowed' : 'pointer',
                    transition: 'background 0.2s',
                    flexShrink: 0
                }}
            >
                发送
            </button>
        </div>
    );
}

export default function ChatMain({ sessionId }) {
    const [messages, setMessages] = useState([]);
    const memoryIdRef = useRef(sessionId);
    const [uploading, setUploading] = useState(false);
    const [isStreaming, setIsStreaming] = useState(false);
    const isStreamingRef = useRef(false);
    const fileInputRef = useRef(null);
    const messagesRef = useRef(null);

    const endStreaming = useCallback(() => {
        isStreamingRef.current = false;
        setIsStreaming(false);
    }, []);

    useEffect(() => {
        if (sessionId) {
            memoryIdRef.current = sessionId;
            setMessages([
                {
                    id: nextMsgId(),
                    type: 'text',
                    content: {text: '你好，我是小云，有什么可以帮你？'},
                    position: 'left',
                    user: {avatar: BOT_AVATAR},
                },
            ]);
            endStreaming();
        }
    }, [sessionId, endStreaming]);

    // 消息更新时滚动到底部，输入框保持在底部固定区域
    useEffect(() => {
        messagesRef.current?.scrollToEnd({animated: true});
    }, [messages]);

    const appendBotError = useCallback((text) => {
        setMessages((msgs) => [
            ...msgs,
            {
                id: nextMsgId(),
                type: 'text',
                content: {text},
                position: 'left',
                user: {avatar: BOT_AVATAR},
            },
        ]);
    }, []);

    if (!sessionId) {
        return (
            <div style={{
                flex: 1,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                background: '#f8f9fa',
                color: '#6c757d',
                fontSize: 16
            }}>
                请选择或创建一个会话开始对话
            </div>
        );
    }

    const renderMessageContent = (msg) => (
        <Bubble
            style={{
                borderRadius: 16,
                boxShadow: '0 2px 8px rgba(0,0,0,0.04)',
                background: msg.position === 'right' ? '#e6f7ff' : '#fff',
                color: '#222',
                fontSize: 16,
                maxWidth: '80%',
                padding: 0,
            }}
        >
            <div style={{padding: 12}}>
                <ReactMarkdown>{msg.content.text}</ReactMarkdown>
            </div>
        </Bubble>
    );

    const handleFileUpload = async (e) => {
        const file = e.target.files[0];
        if (!file) return;

        setUploading(true);
        const token = localStorage.getItem('token');
        const formData = new FormData();
        formData.append('file', file);
        formData.append('memoryId', memoryIdRef.current);

        try {
            const response = await axios.post('/api/doc/upload', formData, {
                headers: {
                    'Authorization': token ? `Bearer ${token}` : '',
                    'Content-Type': 'multipart/form-data'
                }
            });

            setMessages((msgs) => [...msgs, {
                id: nextMsgId(),
                type: 'text',
                content: {text: `📄 文件上传成功：${file.name}\n${response.data}`},
                position: 'left',
                user: {avatar: BOT_AVATAR},
            }]);
        } catch (error) {
            setMessages((msgs) => [...msgs, {
                id: nextMsgId(),
                type: 'text',
                content: {text: `❌ 文件上传失败：${error.response?.data || error.message}`},
                position: 'left',
                user: {avatar: BOT_AVATAR},
            }]);
        } finally {
            setUploading(false);
            if (fileInputRef.current) {
                fileInputRef.current.value = '';
            }
        }
    };

    const handleSend = useCallback(async (type, val) => {
        if (type !== 'text' || !val.trim() || isStreamingRef.current) return;

        const userMsg = {
            id: nextMsgId(),
            type: 'text',
            content: {text: val},
            position: 'right',
            user: {avatar: BOT_AVATAR},
        };
        setMessages((msgs) => [...msgs, userMsg]);

        const token = localStorage.getItem('token');
        const headers = {'Content-Type': 'application/json'};
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const botMsgId = nextMsgId();
        isStreamingRef.current = true;
        setIsStreaming(true);

        let reader = null;

        try {
            const response = await fetch('/api/xiaoyun/chat', {
                method: 'POST',
                headers,
                body: JSON.stringify({memoryId: memoryIdRef.current, message: val}),
            });

            if (!response.ok) {
                if (response.status === 401 || response.status === 403) {
                    localStorage.removeItem('token');
                    localStorage.removeItem('userInfo');
                    window.location.reload();
                    return;
                }
                appendBotError('请求失败，请稍后重试。');
                return;
            }

            setMessages((msgs) => [...msgs, {
                id: botMsgId,
                type: 'text',
                content: {text: ''},
                position: 'left',
                user: {avatar: BOT_AVATAR},
            }]);

            if (!response.body) {
                appendBotError('未收到回复内容。');
                return;
            }

            reader = response.body.getReader();
            const decoder = new TextDecoder('utf-8');
            let fullMessage = '';
            let sseBuffer = '';
            let hasContent = false;

            const updateBotMessage = (text) => {
                setMessages((msgs) =>
                    msgs.map((m) =>
                        m.id === botMsgId
                            ? {...m, content: {text}}
                            : m
                    )
                );
            };

            while (true) {
                let done;
                let value;
                try {
                    ({done, value} = await readWithIdleTimeout(reader, hasContent ? 3000 : 120000));
                } catch (err) {
                    if (err.message === 'STREAM_IDLE_TIMEOUT' && hasContent) {
                        break;
                    }
                    throw err;
                }

                if (done) break;

                const chunk = decoder.decode(value, {stream: true});
                if (!chunk) continue;

                hasContent = true;
                const parsed = parseSseBuffer(sseBuffer, chunk);
                sseBuffer = parsed.buffer;
                if (parsed.text) {
                    fullMessage += parsed.text;
                    updateBotMessage(fullMessage);
                }
            }

            if (sseBuffer.trim()) {
                const parsed = parseSseBuffer(sseBuffer, '\n\n');
                if (parsed.text) {
                    fullMessage += parsed.text;
                    updateBotMessage(fullMessage);
                }
            }

            if (fullMessage.includes('[对话异常]') || fullMessage.includes('[错误]')) {
                console.warn('Chat stream error:', fullMessage);
            }
        } catch (err) {
            console.error('Chat request error:', err);
            if (err.message !== 'STREAM_IDLE_TIMEOUT') {
                appendBotError('网络异常，请稍后重试。');
            }
        } finally {
            if (reader) {
                try {
                    await reader.cancel();
                } catch (_) {
                    // ignore
                }
            }
            endStreaming();
        }
    }, [appendBotError, endStreaming]);

    return (
        <div style={{
            flex: 1,
            minWidth: 0,
            minHeight: 0,
            height: '100%',
            display: 'flex',
            flexDirection: 'column',
            overflow: 'hidden',
        }}>
            <div style={{flex: 1, minHeight: 0, overflow: 'hidden'}}>
                <Chat
                    navbar={{title: '小莜智能助手'}}
                    messages={messages}
                    messagesRef={messagesRef}
                    renderMessageContent={renderMessageContent}
                    Composer={() => null}
                    onSend={() => {}}
                    placeholder=""
                    style={{height: '100%'}}
                />
            </div>
            <div style={{flexShrink: 0}}>
                <ChatInput
                    fileInputRef={fileInputRef}
                    uploading={uploading}
                    isStreaming={isStreaming}
                    onSend={handleSend}
                    onFileUpload={handleFileUpload}
                />
            </div>
        </div>
    );
}
