import React, { useState, useEffect } from 'react';
import { agentService } from '../api/agentService';
import { useChatStore } from '../store/chatStore';
import { Subscription } from 'rxjs';

// 评测结果类型定义
interface EvaluationResult {
  caseName: string;
  type: string;
  message: string;
  events: Array<{
    user?: { text: string };
    assistant?: {
      text?: string;
      toolCalls?: Array<{
        id: string;
        name: string;
        args: Record<string, unknown>;
      }>;
    };
    tool?: Array<{
      id: string;
      name: string;
      data: unknown;
    }>;
  }>;
}

const EvaluationLayout: React.FC = () => {
  // 从chatStore中读取选中的agent
  const chatStore = useChatStore();
  const selectedAgent = chatStore.selectedAgent;
  
  // YAML输入内容
  const [yamlInput, setYamlInput] = useState<string>('');
  // 评测结果
  const [evaluationResults, setEvaluationResults] = useState<EvaluationResult[]>([]);
  // 是否正在运行评测
  const [isRunning, setIsRunning] = useState<boolean>(false);
  // 错误信息
  const [error, setError] = useState<string | null>(null);
  // 用于存储订阅，方便取消
  const [subscription, setSubscription] = useState<Subscription | null>(null);
  // 记录每个结果的events展开状态
  const [expandedEvents, setExpandedEvents] = useState<Record<number, boolean>>({});

  // 运行评测
  const runEvaluation = async () => {
    if (!yamlInput.trim()) {
      setError('请输入评测用例 YAML 内容');
      return;
    }

    setIsRunning(true);
    setError(null);
    setEvaluationResults([]);

    try {
      const stream = agentService.runEvaluation({
        agentBeanName: selectedAgent || null,
        evaluationYaml: yamlInput
      });

      // 订阅 Observable 流
      const sub = stream.subscribe({
        next: (result: EvaluationResult) => {
          setEvaluationResults(prev => [...prev, result]);
        },
        error: (err) => {
          setError(err instanceof Error ? err.message : '评测运行失败');
          setIsRunning(false);
        },
        complete: () => {
          setIsRunning(false);
        }
      });

      setSubscription(sub);
    } catch (err) {
      setError(err instanceof Error ? err.message : '评测运行失败');
      setIsRunning(false);
    }
  };

  // 根据结果类型获取对应的样式类
  const getResultTypeClass = (type: string) => {
    switch (type) {
      case 'RIGHT':
        return 'badge-success';    // 绿色
      case 'WRONG':
      case 'EXCEPTION':
        return 'badge-error';      // 红色
      default:
        return 'badge-warning';    // 黄色
    }
  };

  // 切换事件详情的展开/折叠状态
  const toggleEvents = (index: number) => {
    setExpandedEvents(prev => ({
      ...prev,
      [index]: !prev[index]
    }));
  };

  // 格式化显示事件内容
  const renderEvents = (events: EvaluationResult['events']) => {
    return (
      <div className="mt-2 border border-base-300 rounded bg-base-200 p-2">
        <h4 className="font-semibold mb-1">Events:</h4>
        <div className="space-y-1">
          {events.map((event, eventIndex) => (
            <div key={eventIndex} className="text-sm">
              {event.user && (
                <div className="flex">
                  <span className="font-medium mr-2">User:</span>
                  <span>{event.user.text}</span>
                </div>
              )}
              {event.assistant && (
                <div>
                  <div className="flex">
                    <span className="font-medium mr-2">Assistant:</span>
                    {event.assistant.text && <span>{event.assistant.text}</span>}
                  </div>
                  {event.assistant.toolCalls && event.assistant.toolCalls.length > 0 && (
                    <div className="ml-4">
                      <span className="font-medium">Tool Calls:</span>
                      {event.assistant.toolCalls.map((toolCall, toolIndex) => (
                        <div key={toolIndex} className="ml-4">
                          <div>ID: {toolCall.id}</div>
                          <div>Name: {toolCall.name}</div>
                          <div>Args: {JSON.stringify(toolCall.args)}</div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
              {event.tool && (
                <div>
                  <span className="font-medium mr-2">Tools:</span>
                  {event.tool.map((tool, toolIndex) => (
                    <div key={toolIndex} className="ml-4">
                      <div>ID: {tool.id}</div>
                      <div>Name: {tool.name}</div>
                      <div>Data: {JSON.stringify(tool.data)}</div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    );
  };

  // 组件卸载时取消订阅
  useEffect(() => {
    return () => {
      if (subscription && !subscription.closed) {
        subscription.unsubscribe();
      }
    };
  }, [subscription]);

  return (
    <div className="h-full flex flex-col bg-base-100 p-6">
      <div className="flex-1 flex flex-col md:flex-row gap-6">
        {/* 左侧输入区域 */}
        <div className="flex-1 flex flex-col">
          <div className="card bg-base-200 shadow-md flex-1 flex flex-col">
            <div className="card-body flex-1 flex flex-col p-4">
              <h2 className="card-title text-lg">评测配置</h2>
              
              {/* YAML输入框 */}
              <div className="form-control flex-1 flex flex-col">
                <textarea
                  className="textarea textarea-bordered flex-1 font-mono text-sm w-full"
                  placeholder="在此输入评测用例的 YAML 内容..."
                  value={yamlInput}
                  onChange={(e) => setYamlInput(e.target.value)}
                  disabled={isRunning}
                />
              </div>
              
              {/* 运行按钮 */}
              <div className="card-actions justify-end mt-4">
                <button
                  className={`btn btn-primary ${isRunning ? 'loading' : ''}`}
                  onClick={runEvaluation}
                  disabled={isRunning}
                >
                  {isRunning ? '运行中...' : '运行评测'}
                </button>
              </div>
            </div>
          </div>
        </div>
        
        {/* 右侧结果展示区域 */}
        <div className="flex-1 flex flex-col">
          <div className="card bg-base-200 shadow-md flex-1 flex flex-col">
            <div className="card-body flex-1 flex flex-col p-4">
              <h2 className="card-title text-lg">评测结果</h2>
              
              {error && (
                <div className="alert alert-error mb-4">
                  <span>{error}</span>
                </div>
              )}
              
              <div className="flex-1 overflow-auto">
                {evaluationResults.length === 0 ? (
                  <div className="flex items-center justify-center h-full text-base-content/50">
                    {isRunning ? '正在运行评测...' : '运行评测后将在此显示结果'}
                  </div>
                ) : (
                  <div className="space-y-2">
                    {evaluationResults.map((result, index) => (
                      <div 
                        key={index} 
                        className="card bg-base-100 border border-base-300"
                      >
                        {/* 可点击的标题行，用于展开/折叠事件 */}
                        <div 
                          className="flex justify-between items-center p-4 cursor-pointer hover:bg-base-200 transition-colors"
                          onClick={() => toggleEvents(index)}
                        >
                          <div className="flex items-center">
                            {/* 展开/折叠图标 */}
                            <span className="mr-2">
                              {expandedEvents[index] ? '▼' : '▶'}
                            </span>
                            <h3 className="font-bold">{result.caseName}</h3>
                          </div>
                          <span className={`badge ${getResultTypeClass(result.type)}`}>
                            {result.type}
                          </span>
                        </div>
                        
                        {/* 结果详情和事件内容 */}
                        <div className="px-4 pb-4">
                          <p className="text-sm whitespace-pre-wrap">{result.message}</p>
                          
                          {/* Events 折叠展示区域 */}
                          {result.events && result.events.length > 0 && expandedEvents[index] && (
                            renderEvents(result.events)
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default EvaluationLayout;