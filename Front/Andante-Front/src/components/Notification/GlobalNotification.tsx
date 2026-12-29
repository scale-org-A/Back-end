import { useEffect } from 'react';
// eslint-disable-next-line import/no-extraneous-dependencies
import { EventSourcePolyfill, NativeEventSource } from 'event-source-polyfill';
import useNotificationStore from '@/lib/store/notificationStore';
import { BadgeDetailAPIResponse } from '@/types/Badge';
import { BadgeAcquisitionNotification, LevelUpNotification } from '@/components/Notification';
import { LevelUp } from '@/types/User';
import useUserStore from '@/lib/store/userStore';
import useAuthStore from '@/lib/store/authStore';

// 알림 타입 정의
type NotificationTypes = {
    badge: BadgeDetailAPIResponse;
    level_up: LevelUp;
    combined: {
        levelProgress?: LevelUp;
        badges?: BadgeDetailAPIResponse[];
    };
};

export default function GlobalNotification() {
    const { currentNotification, isShowing, showNext, addMultipleNotifications } = useNotificationStore();
    const { user } = useUserStore();
    const { token } = useAuthStore();

    // SSE 연결 설정
    useEffect(() => {
        if (!user || !token) return;

        const TEN_MINUTES = 10 * 60 * 1000; // 10분
        const EventSource = EventSourcePolyfill || NativeEventSource;
        let retryCount = 0;
        const INITIAL_RETRY_INTERVAL = 30 * 1000;  // **30초** (기본 재연결 간격)
        const MAX_RETRY_INTERVAL = 10 * 60 * 1000; // **10분** (최대 재연결 간격)
        let currentRetryInterval = INITIAL_RETRY_INTERVAL;
        let reconnectTimeout: NodeJS.Timeout;

        // 지수 백오프를 적용한 재연결 함수
        const getNextRetryInterval = () => {
            const nextInterval = Math.min(currentRetryInterval * 2, MAX_RETRY_INTERVAL);
            currentRetryInterval = nextInterval;
            return nextInterval;
        };

        const connectSSE = () => {
            const lastEventId = localStorage.getItem('lastEventId') || '';
            const eventSource = new EventSource(
                `${import.meta.env.VITE_API_URI}/api/notifications/subscribe/${user.id}`,
                {
                    headers: {
                        Authorization: `Bearer ${token}`,
                        'Last-Event-ID': lastEventId
                    },
                    withCredentials: true,
                    heartbeatTimeout: TEN_MINUTES, // 10분으로 설정
                }
            );

            // 연결 성공 핸들러
            eventSource.onopen = () => {
                const lastEventId = localStorage.getItem('lastEventId');
                console.log('SSE 연결 성공, Last-Event-ID:', lastEventId);
                retryCount = 0;
                currentRetryInterval = INITIAL_RETRY_INTERVAL; // 재시도 간격 초기화
            };

            // 일반 메시지 핸들러 추가
            eventSource.onmessage = (event) => {
                console.log('Received message:', event);
            };

            // 모든 알림 타입에 대한 이벤트 리스너 등록
            const notificationHandlers: Record<keyof NotificationTypes, (data: any) => void> = {
                badge: (data) => {
                    const badges = Array.isArray(data.badges) ? data.badges : [data.badges];
                    const notifications = badges.map(badge => ({
                        type: 'badge' as const,
                        data: badge
                    }));
                    addMultipleNotifications(notifications);
                },
                level_up: (data) => {
                    const notifications = [{
                        type: 'level_up' as const,
                        data: data.levelProgress
                    }];
                    addMultipleNotifications(notifications);
                },
                combined: (data) => {
                    const notifications = [];

                    // 레벨업 데이터가 있으면 추가
                    if (data.levelProgress) {
                        notifications.push({
                            type: 'level_up' as const,
                            data: data.levelProgress
                        });
                    }

                    // 뱃지 데이터가 있으면 추가
                    if (data.badges && data.badges.length > 0) {
                        const badgeNotifications = data.badges.map((badge: BadgeDetailAPIResponse) => ({
                            type: 'badge' as const,
                            data: badge
                        }));
                        notifications.push(...badgeNotifications);
                    }

                    if (notifications.length > 0) {
                        console.log('Adding notifications:', notifications); // 디버깅용
                        addMultipleNotifications(notifications);
                    }
                }
            };

            // 각 알림 타입별 이벤트 리스너 등록
            Object.entries(notificationHandlers).forEach(([type, handler]) => {
                eventSource.addEventListener(type, (event: MessageEvent) => {
                    try {
                        // 이벤트 ID가 있다면 저장
                        if (event.lastEventId) {
                            localStorage.setItem('lastEventId', event.lastEventId);
                        }
                        
                        const data = JSON.parse(event.data);
                        console.log(`Received ${type} notification:`, data);
                        handler(data);
                    } catch (error) {
                        console.error(`Error parsing ${type} event:`, error);
                    }
                });
            });

            // 에러 핸들러 개선
            eventSource.onerror = (error) => {
                console.error('SSE 연결 에러:', error);
                
                const currentLastEventId = localStorage.getItem('lastEventId');
                console.log('마지막 이벤트 ID:', currentLastEventId);
                
                eventSource.close();

                if (reconnectTimeout) {
                    clearTimeout(reconnectTimeout);
                }

                const nextInterval = getNextRetryInterval();
                console.log(`${retryCount + 1}번째 재연결 시도... ${nextInterval/1000}초 후 시도`);
                reconnectTimeout = setTimeout(connectSSE, nextInterval);
                retryCount += 1;
            };

            // 주기적인 연결 상태 체크 (ping)
            const pingInterval = setInterval(() => {
                if (eventSource.readyState === EventSource.CLOSED) {
                    console.log('연결이 끊김, 재연결 시도...');
                    clearInterval(pingInterval);
                    eventSource.close();
                    const nextInterval = getNextRetryInterval();
                    reconnectTimeout = setTimeout(connectSSE, nextInterval);
                }
            }, TEN_MINUTES/10); // 1분마다 연결 상태 체크

            return eventSource;
        };

        const eventSource = connectSSE();

        return () => {
            // Last-Event-ID는 유지하고 연결만 정리
            eventSource.close();
            if (reconnectTimeout) {
                clearTimeout(reconnectTimeout);
            }
        };
    }, [user, token, addMultipleNotifications]);

    // 알림 컴포넌트 렌더링
    if (!isShowing || !currentNotification) {
        // console.log('No notification to show:', { isShowing, currentNotification });
        return null;
    }

    console.log('Rendering notification:', currentNotification);

    // currentNotification.type 이 'combined' 인 경우, 내부 데이터를 분리하여 각각 렌더링합니다.
    if (currentNotification.type === 'combined') {
        const { levelProgress, badges } = currentNotification.data as NotificationTypes['combined'];
        return (
            <div style={{ position: 'fixed', top: '20px', right: '20px', zIndex: 1000 }}>
                {levelProgress && (
                    <LevelUpNotification
                        {...levelProgress}
                        onClose={() => {
                            // console.log('Closing level up notification');
                            showNext();
                        }}
                    />
                )}
                {badges &&
                    badges.map((badge, index) => (
                        <BadgeAcquisitionNotification
                            key={index}
                            {...badge}
                            onClose={() => {
                                // console.log('Closing badge notification');
                                showNext();
                            }}
                        />
                    ))}
            </div>
        );
    }

    // 'badge'와 'level_up' 타입에 대한 컴포넌트 매핑
    const NotificationComponents = {
        badge: BadgeAcquisitionNotification,
        level_up: LevelUpNotification
    } as const;

    // currentNotification.type 은 'badge' | 'level_up' 이므로 안전하게 매핑됩니다.
    const NotificationComponent = NotificationComponents[currentNotification.type];
    if (!NotificationComponent) {
        console.error('Unknown notification type:', currentNotification.type);
        return null;
    }

    // 타입 체크 추가 (예시로 'badge' 타입 체크)
    if (currentNotification.type === 'badge' && !currentNotification.data) {
        console.error('Badge notification data is missing');
        return null;
    }

    return (
        <div style={{ position: 'fixed', top: '20px', right: '20px', zIndex: 1000 }}>
            <NotificationComponent
                {...currentNotification.data}
                onClose={() => {
                    // console.log('Closing notification');
                    showNext();
                }}
            />
        </div>
    );
}
