import { useState } from "react";
import { FaHeart, FaRegHeart } from "react-icons/fa6";
import { Link } from "react-router";
import { ChallengeRankCardProps } from "@/types/Challenge";
import ChallengeCardTag from "./ChallengeCardTag";
import useAuthStore from "@/lib/store/authStore";
import { useToast } from "@/hooks/use-toast";
import useChallengeLike from "@/hooks/useChallengeLike";
import useGoLoginPage from "@/hooks/useGoLoginPage";
import { Button } from "../ui/button";

const getDifficulty = (difficulty: number): string => {
	const levels: { [key: number]: string } = {
		1: "초급",
		2: "중급",
		3: "고급",
	};
	return levels[difficulty] || "초급";
};

const getDifficultyColor = (difficulty: number): string => {
	const difficultyColors: { [key: string]: string } = {
		1: "bg-beginner",
		2: "bg-intermediate",
		3: "bg-advanced",
	};

	return difficultyColors[difficulty] || "#D3D3D3";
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

export default function ChallengeRankCard({
	challengeId,
	rank,
	challengeTitle,
	song,
	likes,
	isLiked,
	url,
	similarity,
	challengeImgUrl,
}: ChallengeRankCardProps) {
	const { token } = useAuthStore();
	const { toast } = useToast();
	const difficulty = getDifficulty(song.level);
	const composerName = getComposerName(song.composerName);
	const difficultyColor = getDifficultyColor(song.level);
	const [tempIsLiked, setTempIsLiked] = useState(isLiked);
	const [isDisabled, setIsDisabled] = useState(false);

	const { mutate: likeChallenge } = useChallengeLike(challengeId);

	const goLoginPage = useGoLoginPage();

	return (
		<Link to={`/challenge/${challengeId}`}>
			<div className="group shadow-custom rounded-2xl hover:shadow-md transition-all duration-200 dark:bg-gray-700">
				{/* 이미지 섹션 */}
				<div className="relative">
					<img
						src={`../../src/assets/images/rank${rank}.png`}
						alt={`rank${rank}`}
						className="w-[45px] h-[45px] absolute left-[-20px] top-[-20px] z-10"
					/>
					<div className="overflow-hidden rounded-t-2xl">
						<img
							src={challengeImgUrl}
							alt={`${composerName}${song.level}`}
							className="w-full h-[134px] object-cover transition-transform duration-200 group-hover:scale-105"
						/>
					</div>

					{/* 프로그레스 바를 이미지 하단에 오버레이로 배치 */}
					{similarity && (
						<div className="absolute bottom-0 left-0 right-0 bg-black/30 backdrop-blur-sm px-3 py-2">
							<div className="flex items-center gap-2">
								<div className="flex-1 h-2 bg-white/30 rounded-full overflow-hidden">
									<div
										className="h-full bg-[#14B8CF]"
										style={{ width: `${similarity}%` }}
									/>
								</div>
								<span className="text-xs font-bold text-white min-w-[36px] text-right">
									{similarity}%
								</span>
							</div>
						</div>
					)}
					<span
						className={`absolute left-2 top-2 px-3 py-0.5 ${difficultyColor} rounded-xl text-sm text-white font-medium shadow-sm z-0`}
					>
						{difficulty}
					</span>
					<button
						type="button"
						className="absolute right-2 top-2 p-1 bg-white/80 backdrop-blur-sm rounded-full transition-colors hover:bg-white"
						onClick={(e) => {
							e.preventDefault();
							e.stopPropagation();
							if (isDisabled) return;
							if (token) {
								setIsDisabled(true);
								const newLikeState = !tempIsLiked;
								likeChallenge(undefined, {
									onSuccess: () => {
										if (newLikeState) {
											toast({
												title: "좋아요 성공",
												description:
													"챌린지가 성공적으로 좋아요에 추가되었습니다.",
												variant: "success",
											});
										} else {
											toast({
												title: "좋아요 취소",
												description: "챌린지 좋아요가 취소되었습니다.",
												variant: "destructive",
											});
										}
										setTempIsLiked(newLikeState);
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
						}}
					>
						{tempIsLiked ? (
							<FaHeart size={18} className="text-[#FF6F61]" />
						) : (
							<FaRegHeart size={18} className="text-[#FF6F61]" />
						)}
					</button>
				</div>

				{/* 컨텐츠 섹션 */}
				<div className="p-2 flex flex-col gap-2">
					<div className="h-9">
						<h3 className="text-sm font-bold dark:text-gray-200 line-clamp-2">
							{challengeTitle}
						</h3>
					</div>

					<div className="space-y-2">
						<p className="text-xs font-medium text-gray-600 dark:text-gray-300">
							{song.composerName}
						</p>

						<div className="flex flex-wrap gap-2">
							<ChallengeCardTag tag={song.instrumentName} />
							{song.moods.slice(0, 2).map((moodItem) => (
								<ChallengeCardTag key={moodItem.moodId} tag={moodItem.type} />
							))}
						</div>
					</div>
				</div>
			</div>
		</Link>
	);
}
