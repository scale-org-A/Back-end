import { FaChevronRight } from "react-icons/fa6";
import { Link } from "react-router";
import { ChallengeRankCard } from "@/components/Challenge";
import { ChallengeRankListProps } from "@/types/Challenge";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "../ui/tooltip";
import useAggregateBadges from "@/hooks/useAggregateBadges";

export default function ChallengeRankList({
	challenges,
	imgUrl,
}: ChallengeRankListProps) {
	// 챌린지 id 리스트 추출
	const challengeIds = challenges.map((challenge) => challenge.challengeId);

	const { badges } = useAggregateBadges(challengeIds);

	return (
		<div className="flex flex-col gap-5 py-8">
			<div className="flex justify-between">
				<div className="flex flex-col gap-2">
					<div className="flex gap-2 items-center">
						<img
							src={imgUrl}
							alt="play button img"
							className="object-cover object-center size-[24px]"
						/>
						<span className="text-black dark:text-gray-300 font-bold text-2xl">
							<span className="text-[#14B8CF] font-bold">인기 </span>
							챌린지
						</span>
					</div>
					<div className="flex flex-wrap gap-2 items-center">
						{badges.map((badge) => (
							<TooltipProvider key={badge.badgeId} delayDuration={100}>
								<Tooltip>
									<TooltipTrigger asChild>
										<span className="inline-flex cursor-pointer items-center gap-1 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-[#666666] dark:text-gray-600 text-xs font-medium">
											<img
												className="h-5"
												src={`${import.meta.env.VITE_S3_URI}/system/badge/${
													badge.badgeId
												}.jpg`}
												alt={badge.title}
											/>
											<strong className="font-bold">{badge.title}</strong>
											획득 가능!
										</span>
									</TooltipTrigger>
									<TooltipContent className="p-2 rounded-md text-sm">
										<p>획득 가능 경험치: {badge.exp}</p>
									</TooltipContent>
								</Tooltip>
							</TooltipProvider>
						))}
					</div>
				</div>
				<div className="flex justify-center items-center">
					<Link to="/challenge">
						<FaChevronRight className="size-5 cursor-pointer text-[#666666]" />
					</Link>
				</div>
			</div>
			<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
				{challenges.map((challenge, index) => (
					<ChallengeRankCard
						key={challenge.challengeId}
						rank={index + 1}
						challengeTitle={challenge.challengeTitle}
						challengeId={challenge.challengeId}
						song={challenge.song}
						likes={challenge.likes}
						isLiked={challenge.isLiked}
						url={challenge.challengeImgUrl}
						similarity={challenge.maxSimilarity}
						challengeImgUrl={challenge.challengeImgUrl}
					/>
				))}
			</div>
		</div>
	);
}
