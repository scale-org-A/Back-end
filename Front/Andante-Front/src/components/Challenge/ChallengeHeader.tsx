import { useState } from "react";
import { FaHeart, FaRegHeart } from "react-icons/fa6";
import { ChallengeHeaderProps } from "@/types/Challenge.ts";
import useAuthStore from "@/lib/store/authStore";
import { useToast } from "@/hooks/use-toast";
import useChallengeLike from "@/hooks/useChallengeLike";
import { Button } from "../ui/button";
import useGoLoginPage from "@/hooks/useGoLoginPage";
import convertRuntime from "@/lib/utils/runtimeUtils";

const getDifficultyLevel = (level: number): string => {
	const levels: { [key: number]: string } = {
		1: "초급",
		2: "중급",
		3: "고급",
	};
	return levels[level] || "초급";
};

const getDifficultyColor = (level: number): string => {
	const difficultyColors: { [key: number]: string } = {
		1: "bg-beginner",
		2: "bg-intermediate",
		3: "bg-advanced",
	};

	return difficultyColors[level] || "#D3D3D3";
};

const getComposerName = (composer: string): string => {
	const lowerComposer = composer.toLowerCase();

	if (composer.includes("베토벤") || lowerComposer.includes("beethoven")) {
		return "beethoven";
	}
	if (composer.includes("바흐") || lowerComposer.includes("bach")) {
		return "bach";
	}
	if (composer.includes("모차르트") || lowerComposer.includes("mozart")) {
		return "mochart";
	}
	if (composer.includes("슈베르트") || lowerComposer.includes("schubert")) {
		return "schubert";
	}
	if (composer.includes("쇼팽") || lowerComposer.includes("chopin")) {
		return "chopin";
	}

	return "default";
};

export default function ChallengeHeader({
	challengeId,
	challengeTitle,
	composerName,
	level,
	moods,
	likes,
	isLiked,
	runtime,
	challengeImgUrl,
}: ChallengeHeaderProps) {
	const difficultyLevel = getDifficultyLevel(level);
	const composer = getComposerName(composerName);
	const difficultyColor = getDifficultyColor(level);
	const { toast } = useToast();
	const { token } = useAuthStore();

	const { mutate: likeChallenge } = useChallengeLike(challengeId);

	const [tempLikes, setTempLikes] = useState(likes);
	const [isTempLiked, setIsTempLiked] = useState(isLiked);
	const [isDisabled, setIsDisabled] = useState(false);

	const goLoginPage = useGoLoginPage();

	const handleOnLike = () => {
		if (isDisabled) return;
		if (token) {
			setIsDisabled(true);
			const newLikeState = !isTempLiked;
			likeChallenge(undefined, {
				onSuccess: () => {
					if (newLikeState) {
						setTempLikes((prev) => prev + 1);
						toast({
							title: "좋아요 성공",
							description: "챌린지가 성공적으로 좋아요에 추가되었습니다.",
							variant: "success",
						});
					} else {
						setTempLikes((prev) => prev - 1);
						toast({
							title: "좋아요 취소",
							description: "챌린지 좋아요가 취소되었습니다.",
							variant: "destructive",
						});
					}
					setIsTempLiked(newLikeState);
				},
			});
			setTimeout(() => {
				setIsDisabled(false);
			}, 2000);
		} else {
			toast({
				title: "좋아요 실패",
				description: "로그인 후 이용해주시기 바랍니다.",
				variant: "destructive",
				action: (
					<Button variant="link" onClick={goLoginPage}>
						로그인
					</Button>
				),
			});
		}
	};

	return (
		<div className="flex flex-col gap-6 overflow-x-hidden">
			<img
				src={challengeImgUrl}
				className="w-full h-[200px] object-cover"
				alt={`${composer}${level}`}
			/>
			<div className="flex flex-col gap-[6px] px-5">
				<div className="flex justify-between items-center text-[24px] font-bold">
					<div>{challengeTitle}</div>
					<div className="flex gap-1.5 items-center font-medium">
						<span className="text-sm text-gray-500 dark:text-gray-300">
							{tempLikes}
						</span>
						{isTempLiked ? (
							<FaHeart
								onClick={handleOnLike}
								className="text-[#FF6F61] cursor-pointer"
							/>
						) : (
							<FaRegHeart
								onClick={handleOnLike}
								className="text-[#FF6F61] cursor-pointer"
							/>
						)}
					</div>
				</div>
				<div className="text-[#A0A0A0]">{composerName}</div>
				<div className="flex items-center gap-1.5">
					<div
						className={`h-5 ${difficultyColor} px-1.5 rounded-2xl text-sm text-white font-base`}
					>
						{difficultyLevel}
					</div>
					{moods.map((mood) => (
						<div
							key={mood.moodId}
							className="h-5 bg-[#18C9E2] px-1.5 rounded-2xl text-sm text-white font-base dark:bg-[#0288a6]"
						>
							#{mood.type}
						</div>
					))}
				</div>
				<div className="text-[#A0A0A0]">
					곡 길이{" "}
					<span className="text-gray-500">{convertRuntime(runtime)}</span>
				</div>
			</div>
		</div>
	);
}
