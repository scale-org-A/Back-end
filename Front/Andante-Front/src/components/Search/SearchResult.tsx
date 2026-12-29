import { useInfiniteQuery } from "@tanstack/react-query";
import { Link } from "react-router";
import { FaArrowDown } from "react-icons/fa6";
import {
	ChallengeCard,
	ChallengeCardSkeleton,
	ChallengeListHeaderSkeleton,
} from "@/components/Challenge";
import { Button } from "@/components/ui/button";
import { getChallengeSearchAPI } from "@/api/challenge";
import { Skeleton } from "@/components/ui/skeleton";
import useAggregateBadges from "@/hooks/useAggregateBadges";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "@/components/ui/tooltip";

export default function SearchResult({ query }: { query: string }) {
	// 제목 검색 쿼리
	const {
		data: titleData,
		isLoading: isTitleLoading,
		fetchNextPage: fetchNextTitlePage,
		isFetchingNextPage: isFetchingTitleNextPage,
		hasNextPage: hasNextTitlePage,
	} = useInfiniteQuery({
		queryKey: ["getSearchTitle", query],
		queryFn: ({ pageParam = 0 }) =>
			getChallengeSearchAPI(query, "title", pageParam),
		initialPageParam: 0,
		getNextPageParam: (lastPage) => {
			if (lastPage.challenges.length === 0) return undefined;
			return lastPage.maxId;
		},
		enabled: !!query,
	});

	// 작곡가 검색 쿼리
	const {
		data: composerData,
		isLoading: isComposerLoading,
		fetchNextPage: fetchNextComposerPage,
		isFetchingNextPage: isFetchingComposerNextPage,
		hasNextPage: hasNextComposerPage,
	} = useInfiniteQuery({
		queryKey: ["getSearchComposer", query],
		queryFn: ({ pageParam = 0 }) =>
			getChallengeSearchAPI(query, "composer", pageParam),
		initialPageParam: 0,
		getNextPageParam: (lastPage) => {
			if (lastPage.challenges.length === 0) return undefined;
			return lastPage.maxId;
		},
		enabled: !!query,
	});

	// 최종 배열
	const allTitleChallenges =
		titleData?.pages.flatMap((p) => p.challenges) || [];
	const allComposerChallenges =
		composerData?.pages.flatMap((p) => p.challenges) || [];

	// 첫 번째 페이지의 totalCount
	const titleTotalCount = titleData?.pages?.[0]?.totalCount;
	const composerTotalCount = composerData?.pages?.[0]?.totalCount;

	// useAggregateBadges 적용 (각각 별도로)
	const {
		badges: titleAggregatedBadges,
		isLoading: isTitleBadgesLoading,
		error: titleBadgesError,
	} = useAggregateBadges(
		allTitleChallenges.map((challenge) => challenge.challengeId),
	);
	const {
		badges: composerAggregatedBadges,
		isLoading: isComposerBadgesLoading,
		error: composerBadgesError,
	} = useAggregateBadges(
		allComposerChallenges.map((challenge) => challenge.challengeId),
	);

	return (
		<div className="flex flex-col gap-4 p-5">
			<div className="flex flex-col">
				<span className="text-xs text-[#666666]">
					{new Date().toLocaleString("ko-KR", {
						weekday: "short",
						year: "numeric",
						month: "short",
						day: "numeric",
						hour: "2-digit",
						minute: "2-digit",
					})}
				</span>
				<span className="text-xl font-bold">
					{query}
					<span className="font-medium text-gray-500"> 검색 결과</span>
				</span>
			</div>

			<div className="flex flex-col gap-20">
				{/* 제목(연주곡) 결과 */}
				{isTitleLoading ? (
					<div className="flex flex-col gap-2">
						<ChallengeListHeaderSkeleton />
						<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
							{Array.from({ length: 3 }).map((_, index) => (
								<ChallengeCardSkeleton key={`skeleton${index}`} />
							))}
						</div>
					</div>
				) : (
					titleData && (
						<div className="flex flex-col gap-4">
							{/* 연주곡 영역 헤더 */}
							<div className="flex flex-col gap-2">
								<span className="text-lg font-medium">
									연주곡{" "}
									{titleTotalCount > 0 && (
										<span className="text-[#1BD8F2]">{titleTotalCount}</span>
									)}
								</span>
								{/* 제목 결과에 대한 집계된 뱃지 영역 */}
								{/* eslint-disable no-nested-ternary */}
								<div className="flex flex-wrap gap-2 items-center">
									{isTitleBadgesLoading
										? Array.from({ length: 3 }).map((_, index) => (
												<Skeleton
													key={`title-badge-${index}`}
													className="w-40 h-6 rounded-md"
												/>
										  ))
										: titleBadgesError
										? null
										: titleAggregatedBadges.map((badge) => (
												<TooltipProvider
													key={badge.badgeId}
													delayDuration={100}
												>
													<Tooltip>
														<TooltipTrigger asChild>
															<span className="inline-flex cursor-pointer items-center gap-1 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-xs font-medium text-[#666666] dark:text-gray-600">
																<img
																	className="h-5"
																	src={`${
																		import.meta.env.VITE_S3_URI
																	}/system/badge/${badge.badgeId}.jpg`}
																	alt={badge.title}
																/>
																<strong className="font-bold">
																	{badge.title}
																</strong>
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
							</div>
							{allTitleChallenges.length > 0 ? (
								<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
									{allTitleChallenges.map((challenge) => (
										<ChallengeCard
											key={challenge.challengeId}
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
							) : (
								<div className="flex flex-col gap-2 items-center justify-center">
									<span className="text-lg font-semibold text-[#AAAAAA]">
										<span className="text-[#18C9E2]">{query}</span>에 대한
										연주곡 결과가 없어요
									</span>
									<span className="text-[#999999]">
										챌린지 페이지에서 확인 해보세요
									</span>
									<Button
										asChild
										className="w-32 rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
									>
										<Link to="/challenge">바로가기</Link>
									</Button>
								</div>
							)}
							{hasNextTitlePage && (
								<div className="flex flex-col items-center mt-4">
									{!isFetchingTitleNextPage ? (
										<FaArrowDown
											className="cursor-pointer"
											size={16}
											onClick={() => fetchNextTitlePage()}
										/>
									) : (
										<div className="flex gap-10">
											<ChallengeCardSkeleton />
											<ChallengeCardSkeleton />
											<ChallengeCardSkeleton />
										</div>
									)}
								</div>
							)}
						</div>
					)
				)}

				{/* 작곡가 결과 */}
				{isComposerLoading ? (
					<div className="flex flex-col gap-2">
						<ChallengeListHeaderSkeleton />
						<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
							{Array.from({ length: 3 }).map((_, index) => (
								<ChallengeCardSkeleton key={`skeleton${index}`} />
							))}
						</div>
					</div>
				) : (
					composerData && (
						<div className="flex flex-col gap-4">
							{/* 작곡가 영역 헤더 */}
							<div className="flex flex-col gap-2">
								<span className="text-lg font-medium">
									작곡가{" "}
									{composerTotalCount > 0 && (
										<span className="text-[#1BD8F2]">{composerTotalCount}</span>
									)}
								</span>
								{/* 작곡가 결과에 대한 집계된 뱃지 영역 */}
								<div className="flex flex-wrap gap-2 items-center">
									{isComposerBadgesLoading
										? Array.from({ length: 3 }).map((_, index) => (
												<Skeleton
													key={`composer-badge-${index}`}
													className="w-40 h-6 rounded-md"
												/>
										  ))
										: composerBadgesError
										? null
										: composerAggregatedBadges.map((badge) => (
												<TooltipProvider
													key={badge.badgeId}
													delayDuration={100}
												>
													<Tooltip>
														<TooltipTrigger asChild>
															<span className="inline-flex cursor-pointer items-center gap-1 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-xs font-medium text-[#666666] dark:text-gray-600">
																<img
																	className="h-5"
																	src={`${
																		import.meta.env.VITE_S3_URI
																	}/system/badge/${badge.badgeId}.jpg`}
																	alt={badge.title}
																/>
																<strong className="font-bold">
																	{badge.title}
																</strong>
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
							</div>
							{allComposerChallenges.length > 0 ? (
								<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
									{allComposerChallenges.map((challenge) => (
										<ChallengeCard
											key={challenge.challengeId}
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
							) : (
								<div className="flex flex-col gap-2 items-center justify-center">
									<span className="text-lg font-semibold text-[#AAAAAA]">
										<span className="text-[#18C9E2]">{query}</span>에 대한
										작곡가 결과가 없어요
									</span>
									<span className="text-[#999999]">
										챌린지 페이지에서 확인 해보세요
									</span>
									<Button
										asChild
										className="w-32 rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
									>
										<Link to="/challenge">바로가기</Link>
									</Button>
								</div>
							)}
							{hasNextComposerPage && (
								<div className="flex flex-col items-center mt-4">
									{!isFetchingComposerNextPage ? (
										<FaArrowDown
											className="cursor-pointer"
											size={16}
											onClick={() => fetchNextComposerPage()}
										/>
									) : (
										<div className="flex gap-10">
											<ChallengeCardSkeleton />
											<ChallengeCardSkeleton />
											<ChallengeCardSkeleton />
										</div>
									)}
								</div>
							)}
						</div>
					)
				)}
			</div>
		</div>
	);
}
