import { AxiosError } from "axios";
import { useMutation } from "@tanstack/react-query";
import { postChallengeLikeAPI } from "@/api/challenge";
import { useToast } from "@/hooks/use-toast";

export default function useChallengeLike(challengeId: number | undefined) {
	const { toast } = useToast();

	return useMutation({
		mutationFn: () => postChallengeLikeAPI(challengeId!),
		onError: (error: AxiosError) => {
			const errorMessage =
				error.status === 429
					? "너무 많이 시도하고 있어요. 2초 후에 시도해주세요!"
					: "챌린지 좋아요 추가에 실패했습니다. 다시 시도해주세요.";
			toast({
				title: "좋아요 실패",
				description: errorMessage,
				variant: "destructive",
			});
		},
	});
}
