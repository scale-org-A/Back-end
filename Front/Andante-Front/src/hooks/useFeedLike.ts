import { AxiosError } from "axios";
import { useMutation } from "@tanstack/react-query";
import { postFeedLikeAPI } from "@/api/feed";
import { useToast } from "@/hooks/use-toast";
import useNotificationStore from "@/lib/store/notificationStore";

export default function useFeedLike(feedId: string | undefined) {
	const { toast } = useToast();
	const { addMultipleNotifications } = useNotificationStore();

	return useMutation({
		mutationFn: () => postFeedLikeAPI(feedId!),
		onSuccess: (response) => {
			// 뱃지 획득 시 알림 추가
			if (response.badges && response.badges.length > 0) {
				const notifications = response.badges.map(badge => ({
					type: 'badge' as const,
					data: badge
				}));
				addMultipleNotifications(notifications);
			}
		},
		onError: (error: AxiosError) => {
			const errorMessage =
				error.status === 429
					? "너무 많이 시도하고 있어요. 2초 후에 시도해주세요!"
					: "피드 좋아요 추가에 실패했습니다. 다시 시도해주세요.";
			toast({
				title: "좋아요 실패",
				description: errorMessage,
				variant: "destructive",
			});
		},
	});
}
