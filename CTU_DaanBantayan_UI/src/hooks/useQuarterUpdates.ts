import { useEffect, useState, useCallback } from 'react';
import { useWebSocket, WebSocketMessage } from './useWebSocket';
import { Quarter } from '@/types/api';

export interface QuarterUpdateMessage extends WebSocketMessage {
  type: 'QUARTER_UPDATE' | 'SUBSCRIPTION_CONFIRMED';
  quarter?: string;
  status?: string;
  customMonths?: number[];
  startDate?: string;
  endDate?: string;
  message?: string;
}

export interface QuarterData {
  quarter: Quarter;
  status: string;
  customMonths: number[];
  startDate: string;
  endDate: string;
  id: number;
  schoolYear?: {
    id: number;
    startDate: string;
    endDate: string;
    termType: string;
    isActive: boolean;
    isArchived: boolean;
  };
}

export interface QuarterUpdatesHook {
  quarters: Map<string, QuarterData>;
  isConnected: boolean;
  lastUpdate: Date | null;
  subscribeToUpdates: () => void;
  unsubscribeFromUpdates: () => void;
}

export const useQuarterUpdates = (): QuarterUpdatesHook => {
  const { subscribe, unsubscribe, isConnected } = useWebSocket();
  const [quarters, setQuarters] = useState<Map<string, QuarterData>>(new Map());
  const [lastUpdate, setLastUpdate] = useState<Date | null>(null);
  const [subscription, setSubscription] = useState<any>(null);

  const handleQuarterUpdate = useCallback((message: WebSocketMessage) => {
    console.log('Received quarter update:', message);

    // Type guard to ensure it's a quarter update message
    if (message.type === 'QUARTER_UPDATE' || message.type === 'SUBSCRIPTION_CONFIRMED') {
      const quarterMessage = message as QuarterUpdateMessage;

      if (quarterMessage.type === 'QUARTER_UPDATE') {
        setQuarters(prev => {
          const newQuarters = new Map(prev);
          const quarterKey = quarterMessage.quarter || 'unknown';

          newQuarters.set(quarterKey, {
            quarter: quarterKey,
            status: quarterMessage.status || 'UNKNOWN',
            customMonths: quarterMessage.customMonths || [],
            startDate: quarterMessage.startDate || '',
            endDate: quarterMessage.endDate || '',
            id: (quarterMessage as any).id || 0,
            schoolYear: (quarterMessage as any).schoolYear,
          });

          return newQuarters;
        });
        setLastUpdate(new Date());
      } else if (quarterMessage.type === 'SUBSCRIPTION_CONFIRMED') {
        console.log('Quarter updates subscription confirmed:', quarterMessage.message);
      }
    }
  }, []);

  const subscribeToUpdates = useCallback(() => {
    if (subscription) {
      console.warn('Already subscribed to quarter updates');
      return;
    }

    const newSubscription = subscribe('/topic/quarter-updates', handleQuarterUpdate);
    if (newSubscription) {
      setSubscription(newSubscription);
      console.log('Subscribed to quarter updates');
    } else {
      console.error('Failed to subscribe to quarter updates');
    }
  }, [subscribe, handleQuarterUpdate, subscription]);

  const unsubscribeFromUpdates = useCallback(() => {
    if (subscription) {
      unsubscribe(subscription);
      setSubscription(null);
      console.log('Unsubscribed from quarter updates');
    }
  }, [unsubscribe, subscription]);

  useEffect(() => {
    // Auto-subscribe when WebSocket connects
    if (isConnected && !subscription) {
      subscribeToUpdates();
    }

    // Cleanup on disconnect
    if (!isConnected && subscription) {
      unsubscribeFromUpdates();
    }
  }, [isConnected, subscription, subscribeToUpdates, unsubscribeFromUpdates]);

  useEffect(() => {
    // Cleanup subscription on unmount
    return () => {
      if (subscription) {
        unsubscribeFromUpdates();
      }
    };
  }, [subscription, unsubscribeFromUpdates]);

  return {
    quarters,
    isConnected,
    lastUpdate,
    subscribeToUpdates,
    unsubscribeFromUpdates,
  };
};
