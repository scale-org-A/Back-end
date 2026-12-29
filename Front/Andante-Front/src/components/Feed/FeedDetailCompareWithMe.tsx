import { FeedDetailUserProfileProps } from "@/types/Feed";
import FeedDetailCompareVictory from "./FeedDetailCompareVictory";
import FeedDetailCompareDefeat from "./FeedDetailCompareDefeat";
import FeedDetailCompareNoRecord from "./FeedDetailCompareNoRecord";
import FeedDetailCompareTie from "./FeedDetailCompareTie";
import useAvailableBadges from "@/hooks/useAvailableBadges";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "../ui/tooltip";
import { Skeleton } from "../ui/skeleton";

export default function FeedDetailCompareWithMe({
	feedDetail,
}: FeedDetailUserProfileProps) {
	const { similarity: yourSimilarity, mySimilarity, song } = feedDetail;

	if (!mySimilarity && song) {
		return <FeedDetailCompareNoRecord songId={song.songId} />;
	}

	let comparisonComponent = null;
	if (mySimilarity != null && yourSimilarity != null) {
		if (mySimilarity > yourSimilarity) {
			comparisonComponent = (
				<FeedDetailCompareVictory
					feedDetail={feedDetail}
					mySimilarity={mySimilarity}
					yourSimilarity={yourSimilarity}
				/>
			);
		} else if (mySimilarity === yourSimilarity) {
			comparisonComponent = (
				<FeedDetailCompareTie
					feedDetail={feedDetail}
					mySimilarity={mySimilarity}
					yourSimilarity={yourSimilarity}
				/>
			);
		} else {
			comparisonComponent = (
				<FeedDetailCompareDefeat
					feedDetail={feedDetail}
					mySimilarity={mySimilarity}
					yourSimilarity={yourSimilarity}
				/>
			);
		}
	}

	const {
		data: availableBadges,
		isLoading,
		isError,
	} = useAvailableBadges(feedDetail.song?.songId);

	return (
		<div className="flex flex-col px-5 gap-2">
			<span className="text-xl dark:text-gray-300">🆚 나와 비교하기</span>

			{/* 집계된 뱃지 영역 */}
			{/* eslint-disable no-nested-ternary */}
			{/* eslint-disable react/no-array-index-key */}
			<div className="flex flex-wrap gap-2 items-center">
				{isLoading
					? // 로딩 시, 3개의 Skeleton 아이템을 보여줌 (필요에 따라 개수 및 스타일 조정)
					  Array.from({ length: 3 }).map((_, index) => (
							<Skeleton key={index} className="w-40 h-6 rounded-md" />
					  ))
					: isError
					? null
					: availableBadges.map((badge) => (
							<TooltipProvider key={badge.badgeId} delayDuration={100}>
								<Tooltip>
									<TooltipTrigger asChild>
										<span className="inline-flex cursor-pointer items-center gap-1 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-xs font-medium text-[#666666] dark:text-gray-600">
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
									<TooltipContent className="p-2 dark:bg-gray-800 rounded-md text-sm">
										<p>획득 가능 경험치: {badge.exp}</p>
									</TooltipContent>
								</Tooltip>
							</TooltipProvider>
					  ))}
			</div>
			<div className="flex px-30 py-3 bg-[#F7F7F7] dark:bg-gray-700 rounded-2xl">
				{comparisonComponent}
			</div>
		</div>
	);
}
