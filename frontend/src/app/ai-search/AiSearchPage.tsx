import { useCallback, useEffect, useRef, useState } from "react";
import type { ChatMessage } from "./mockAiSearchApi";
import { sendAiSearchMessage } from "./mockAiSearchApi";
import { ChatEmptyState, SuggestedPromptChips } from "./SuggestedPromptChips";
import { MessageBubble } from "./MessageBubble";
import { TypingIndicator } from "./TypingIndicator";
import { ChatInput } from "./ChatInput";

export default function AiSearchPage() {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState("");
  const [isTyping, setIsTyping] = useState(false);
  const [savedJobIds, setSavedJobIds] = useState<Set<string>>(new Set());
  const [appliedJobIds, setAppliedJobIds] = useState<Set<string>>(new Set());
  const scrollAnchorRef = useRef<HTMLDivElement>(null);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  const scrollToLatest = useCallback(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth", block: "end" });
  }, []);

  useEffect(() => {
    scrollToLatest();
  }, [messages, isTyping, scrollToLatest]);

  async function handleSend(textOverride?: string) {
    const text = (textOverride ?? input).trim();
    if (!text || isTyping) return;

    const userMessage: ChatMessage = {
      id: crypto.randomUUID(),
      role: "user",
      content: text,
    };

    setMessages((prev) => [...prev, userMessage]);
    setInput("");
    setIsTyping(true);

    try {
      const response = await sendAiSearchMessage(text);
      const assistantMessage: ChatMessage = {
        id: crypto.randomUUID(),
        role: "assistant",
        content: response.content,
        jobs: response.jobs,
      };
      setMessages((prev) => [...prev, assistantMessage]);
    } catch (err) {
      const errorMessage: ChatMessage = {
        id: crypto.randomUUID(),
        role: "assistant",
        content: err instanceof Error ? err.message : "Failed to get a response. Please try again.",
        isError: true,
      };
      setMessages((prev) => [...prev, errorMessage]);
    } finally {
      setIsTyping(false);
    }
  }

  function toggleSave(jobId: string) {
    setSavedJobIds((prev) => {
      const next = new Set(prev);
      if (next.has(jobId)) next.delete(jobId);
      else next.add(jobId);
      return next;
    });
  }

  function markApplied(jobId: string) {
    setAppliedJobIds((prev) => new Set(prev).add(jobId));
  }

  const isEmpty = messages.length === 0 && !isTyping;

  return (
    <div className="mx-auto flex h-[calc(100dvh-8rem)] max-w-3xl flex-col sm:h-[calc(100dvh-9rem)]">
      <div className="mb-4 shrink-0">
        <h1 className="text-2xl font-semibold tracking-tight text-foreground">AI job search</h1>
        <p className="mt-1 text-sm text-foreground/55">
          Search with natural language and get personalised job recommendations.
        </p>
      </div>

      <div className="flex min-h-0 flex-1 flex-col overflow-hidden rounded-xl border border-border/70 bg-muted/10">
        <div ref={scrollAnchorRef} className="flex-1 overflow-y-auto">
          {isEmpty ? (
            <ChatEmptyState />
          ) : (
            <div className="space-y-4 p-4 sm:p-5">
              {messages.map((message) => (
                <MessageBubble
                  key={message.id}
                  message={message}
                  savedJobIds={savedJobIds}
                  appliedJobIds={appliedJobIds}
                  onSaveJob={toggleSave}
                  onApplyJob={markApplied}
                />
              ))}
              {isTyping && <TypingIndicator />}
              <div ref={messagesEndRef} aria-hidden />
            </div>
          )}
        </div>

        <div className="shrink-0 border-t border-border/60 bg-white/80 backdrop-blur-sm">
          {(isEmpty || messages.length > 0) && (
            <SuggestedPromptChips
              onSelect={(prompt) => void handleSend(prompt)}
              disabled={isTyping}
              className="px-3 pt-3 sm:px-4"
            />
          )}
          <ChatInput
            value={input}
            onChange={setInput}
            onSubmit={() => void handleSend()}
            disabled={isTyping}
          />
        </div>
      </div>
    </div>
  );
}
