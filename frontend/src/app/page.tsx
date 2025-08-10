'use client';

import React, { useState } from 'react';
import ChatLayout from '../components/ChatLayout';
import EvaluationLayout from '../components/EvaluationLayout';
import AgentSelector from '../components/AgentSelector';

// 现在这只是一个测试的例子
export default function Home() {
  const [activeTab, setActiveTab] = useState<'chat' | 'evaluation'>('chat');

  return (
    <div className="w-full h-screen flex flex-col">
      {/* 顶栏 */}
      <div className="flex justify-between items-center px-4 py-2 border-b border-base-300 bg-base-100">
        {/* Tab 切换 */}
        <div className="tabs tabs-boxed">
          <button 
            className={`tab ${activeTab === 'chat' ? 'tab-active' : ''}`}
            onClick={() => setActiveTab('chat')}
          >
            聊天
          </button>
          <button 
            className={`tab ${activeTab === 'evaluation' ? 'tab-active' : ''}`}
            onClick={() => setActiveTab('evaluation')}
          >
            评测
          </button>
        </div>
        
        {/* Agent 选择器 */}
        <AgentSelector />
      </div>
      
      {/* 主内容区 */}
      <div className="flex-1 min-h-0">
        {activeTab === 'chat' ? <ChatLayout /> : <EvaluationLayout />}
      </div>
    </div>
  );
}