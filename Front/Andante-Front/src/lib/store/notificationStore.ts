import { create } from 'zustand';
import { BadgeDetailAPIResponse } from '@/types/Badge';
import { LevelUp } from '@/types/User';

type NotificationType = 'badge' | 'level_up' | 'combined';

interface Notification {
    type: NotificationType;
    data: BadgeDetailAPIResponse | LevelUp | {
        levelProgress?: LevelUp;
        badges?: BadgeDetailAPIResponse[];
    };
}

interface NotificationStore {
    queue: Notification[];
    currentNotification: Notification | null;
    isShowing: boolean;

    addNotification: (notification: Notification) => void;
    addMultipleNotifications: (items: Notification[]) => void;
    showNext: () => void;
    hideNotification: () => void;
    clearAll: () => void;
}

const useNotificationStore = create<NotificationStore>((set) => ({
    queue: [],
    currentNotification: null,
    isShowing: false,

    addNotification: (notification: Notification) => {
        set((state) => {
            const newQueue = [...state.queue, notification];

            return {
                queue: newQueue,
                currentNotification: state.currentNotification || notification,
                isShowing: true
            };
        });
    },

    addMultipleNotifications: (items: Notification[]) => {
        // console.log('Adding notifications to store:', items);
        set((state) => {
            const newQueue = [...state.queue, ...items];
            const newState = {
                queue: newQueue,
                currentNotification: state.currentNotification || newQueue[0],
                isShowing: true
            };
            // console.log('New store state:', newState);
            return newState;
        });
    },

    showNext: () => {
        set((state) => {
            const newQueue = state.queue.slice(1);
            return {
                queue: newQueue,
                currentNotification: newQueue.length > 0 ? newQueue[0] : null,
                isShowing: newQueue.length > 0
            };
        });
    },

    hideNotification: () => {
        set({ isShowing: false });
    },

    clearAll: () => {
        set({
            queue: [],
            currentNotification: null,
            isShowing: false
        });
    }
}));

export default useNotificationStore;