import { AxiosError } from "axios";
import { useMutation } from "@tanstack/react-query";
import { useToast } from "@/hooks/use-toast";
import {postUserUnFollowAPI} from "@/api/user.ts";
// import { postUserUnFollowAPI } from "@/api/user";

export default function useUserUnFollow(postUserId: number | undefined) {
	const { toast } = useToast();

	return useMutation({
		mutationFn: () => postUserUnFollowAPI(postUserId!),
		onError: (error: AxiosError) => {
			const errorMessage =
				error.status === 429
					? "너무 많이 시도하고 있어요. 2초 후에 시도해주세요!"
					: "팔로우 추가에 실패했습니다. 다시 시도해주세요.";
			toast({
				title: "팔로우 실패",
				description: errorMessage,
				variant: "destructive",
			});
		},
	});
}
