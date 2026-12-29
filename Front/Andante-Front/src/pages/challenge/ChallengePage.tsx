import { useInfiniteQuery } from "@tanstack/react-query";
import { useCallback, useRef, useState } from "react";
import { ChallengeCard, ChallengeCardSkeleton } from "@/components/Challenge";
import {
	getChallengesPageAPI,
	getFilteringChallengesPageAPI,
} from "@/api/challenge";
import { ChallengeFilteringTag } from "@/components/Tag";
import { SelectedTagsType } from "@/types/Tag.ts";
import useAggregateBadges from "@/hooks/useAggregateBadges";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "@/components/ui/tooltip";
import { Skeleton } from "@/components/ui/skeleton";

const categories = [
	{
		id: "difficulty",
		title: "난이도",
		tags: [
			{ tagId: 1, tagName: "초급" },
			{ tagId: 2, tagName: "중급" },
			{ tagId: 3, tagName: "고급" },
		],
	},
	{
		id: "mood",
		title: "분위기",
		tags: [
			{ tagId: 1, tagName: "낭만적인" },
			{ tagId: 2, tagName: "행복한" },
			{ tagId: 3, tagName: "슬픈" },
			{ tagId: 4, tagName: "편안한" },
			{ tagId: 5, tagName: "활기찬" },
			{ tagId: 6, tagName: "유쾌한" },
			{ tagId: 7, tagName: "축하하는" },
			{ tagId: 8, tagName: "비극적인" },
			{ tagId: 9, tagName: "열정적인" },
			{ tagId: 10, tagName: "극적인" },
		],
	},
	{
		id: "composer",
		title: "작곡가",
		tags: [
			{ tagId: 1, tagName: "슈베르트" },
			{ tagId: 2, tagName: "모차르트" },
			{ tagId: 3, tagName: "쇼팽" },
			{ tagId: 4, tagName: "바흐" },
			{ tagId: 5, tagName: "베토벤" },
		],
	},
];

export default function ChallengePage() {
	const [selectedTags, setSelectedTags] = useState<SelectedTagsType>({
		difficulty: [],
		instrument: [],
		mood: [],
		composer: [],
	});

	const isFilterEmpty =
		selectedTags.difficulty.length === 0 &&
		selectedTags.instrument.length === 0 &&
		selectedTags.mood.length === 0 &&
		selectedTags.composer.length === 0;

	const {
		data: allChallengesData,
		fetchNextPage: allFetchNextPage,
		hasNextPage: allHasNextPage,
		isFetchingNextPage: allIsFetchingNextPage,
		isLoading: isAllChallengesLoading,
	} = useInfiniteQuery({
		queryKey: ["getAllChallenges"],
		queryFn: ({ pageParam = 0 }) => getChallengesPageAPI(pageParam),
		initialPageParam: 0,
		getNextPageParam: (lastPage) => {
			if (lastPage.challenges.length === 0) return undefined;
			return lastPage.maxId;
		},
		enabled: isFilterEmpty,
	});

	const {
		data: filteringChallengesData,
		fetchNextPage: filteringChallengesFetchNextPage,
		hasNextPage: filteringChallengesHasNextPage,
		isFetchingNextPage: isFilteringChallengesFetchingNextPage,
		isLoading: isFilteringChallengesLoading,
	} = useInfiniteQuery({
		queryKey: ["getFilteringChallenges", selectedTags],
		queryFn: ({ pageParam = 0 }) =>
			getFilteringChallengesPageAPI({
				level: selectedTags.difficulty,
				mood: selectedTags.mood,
				instrument: selectedTags.instrument,
				composer: selectedTags.composer,
				maxId: pageParam,
			}),
		initialPageParam: 0,
		getNextPageParam: (lastPage) => {
			if (lastPage.challenges.length === 0) return undefined;
			return lastPage.maxId;
		},
		enabled: !isFilterEmpty,
	});

	// isFilterEmpty면 전체 챌린지, 아니면 필터링 챌린지
	const challengesData = isFilterEmpty
		? allChallengesData
		: filteringChallengesData;
	const fetchNext = isFilterEmpty
		? allFetchNextPage
		: filteringChallengesFetchNextPage;
	const hasMore = isFilterEmpty
		? allHasNextPage
		: filteringChallengesHasNextPage;
	const isLoading = isFilterEmpty
		? isAllChallengesLoading
		: isFilteringChallengesLoading;
	const isFetchingNextPage = isFilterEmpty
		? allIsFetchingNextPage
		: isFilteringChallengesFetchingNextPage;

	// 무한스크롤 로직에서 위 fetchNext, hasMore, isFetchingNextPage 사용
	const observerRef = useRef<IntersectionObserver | null>(null);
	const loadMoreRef = useCallback(
		(node: HTMLElement | null) => {
			if (isFetchingNextPage) return;
			if (observerRef.current) observerRef.current.disconnect();

			observerRef.current = new IntersectionObserver((entries) => {
				if (entries[0].isIntersecting && hasMore) {
					fetchNext();
				}
			});

			if (node) observerRef.current.observe(node);
		},
		[isFetchingNextPage, fetchNext, hasMore],
	);

	// 최종 배열
	const allChallenges =
		challengesData?.pages.flatMap((p) => p.challenges) || [];

	const handleTagClick = (tagId: number, category: keyof SelectedTagsType) => {
		setSelectedTags((prev) => {
			const alreadySelected = prev[category].includes(tagId);
			return {
				...prev,
				[category]: alreadySelected
					? prev[category].filter((id) => id !== tagId)
					: [...prev[category], tagId],
			};
		});
	};

	// 선택된 태그들에 대한 설명 생성
	function getTagDescription() {
		// “React Node” 배열을 누적할 변수
		const descriptionParts: React.ReactNode[] = [];

		// 헬퍼 함수: [“초급”, “중급”] -> <span style=...>초급</span>, <span>, </span>, <span style=...>중급</span> 형태로 변환
		const renderNames = (names: string[]) =>
			names.map((name, idx) => (
				<span key={name}>
					{/* 태그 이름만 색상 적용 */}
					<span className="text-[#14B8CF]">{name}</span>
					{/* 콤마는 기본색. 마지막 아이템 후에는 콤마 표시 X */}
					{idx < names.length - 1 && <span>, </span>}
				</span>
			));

		// [1] composer
		const composerCategory = categories.find((cat) => cat.id === "composer");
		if (composerCategory) {
			// selectedTags.composer가 예: [1,4]라면
			const matched = composerCategory.tags.filter((tagObj) =>
				selectedTags.composer.includes(tagObj.tagId),
			);
			// matched: [{tagId:1, tagName:"슈베르트"}, {tagId:4, tagName:"바흐"}]
			if (matched.length > 0) {
				const names = matched.map((t) => t.tagName); // ["슈베르트", "바흐"]
				descriptionParts.push(<>{renderNames(names)}의 </>);
			}
		}

		// [2] mood
		const moodCategory = categories.find((cat) => cat.id === "mood");
		if (moodCategory) {
			const matched = moodCategory.tags.filter((tagObj) =>
				selectedTags.mood.includes(tagObj.tagId),
			);
			if (matched.length > 0) {
				const names = matched.map((t) => t.tagName);
				descriptionParts.push(<>{renderNames(names)} 분위기의 </>);
			}
		}

		// [3] difficulty
		const diffCategory = categories.find((cat) => cat.id === "difficulty");
		if (diffCategory) {
			const matched = diffCategory.tags.filter((tagObj) =>
				selectedTags.difficulty.includes(tagObj.tagId),
			);
			if (matched.length > 0) {
				const names = matched.map((t) => t.tagName);
				descriptionParts.push(<>{renderNames(names)} 난이도 </>);
			}
		}

		// 그 외 instrument 등 다른 카테고리도 같은 방식으로 처리 가능

		// 최종 결과
		if (descriptionParts.length > 0) {
			return (
				<>
					{descriptionParts}
					챌린지예요
				</>
			);
		}
		return (
			<span>
				<span className="text-[#14B8CF]">전체</span> 챌린지
			</span>
		);
	}

	// 태그 초기화 함수
	const handleResetTags = () => {
		setSelectedTags({
			difficulty: [],
			instrument: [],
			mood: [],
			composer: [],
		});
	};

	const challengeIdsForBadges = allChallenges.map(
		(challenge) => challenge.challengeId,
	);
	const {
		badges: aggregatedBadges,
		isLoading: badgesLoading,
		error: badgesError,
	} = useAggregateBadges(challengeIdsForBadges);

	return (
		<div className="flex flex-col gap-10 p-5">
			{/* 태그 필터링 */}
			<div className="space-y-3">
				<div className="flex gap-2 items-center">
					<span className="text-black dark:text-gray-300 font-bold text-2xl">
						# <span className="text-[#14B8CF] font-bold">태그</span>로
						필터링하기
					</span>
				</div>
				<ChallengeFilteringTag
					onTagClick={handleTagClick}
					selectedTags={selectedTags}
					onReset={handleResetTags}
				/>
			</div>

			{/* 전체 챌린지 or 검색 챌린지 */}
			<div className="flex flex-col gap-3">
				<span className="text-black dark:text-gray-300 font-bold text-2xl">
					# <span className="font-bold">{getTagDescription()}</span>
				</span>

				{/* 집계된 뱃지 영역 */}
				{/* eslint-disable no-nested-ternary */}
				{/* eslint-disable react/no-array-index-key */}
				<div className="flex flex-wrap gap-2 items-center">
					{badgesLoading
						? // 로딩 시, 3개의 Skeleton 아이템을 보여줌 (필요에 따라 개수 및 스타일 조정)
						  Array.from({ length: 3 }).map((_, index) => (
								<Skeleton key={index} className="w-40 h-6 rounded-md" />
						  ))
						: badgesError
						? null
						: aggregatedBadges.map((badge) => (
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

				{/* 리스트 */}
				{/* eslint-disable no-nested-ternary */}
				{isLoading ? (
					<>
						{Array.from({ length: 3 }).map((_, index) => (
							/* eslint-disable react/no-array-index-key */
							<ChallengeCardSkeleton key={`skeleton${index}`} />
						))}
					</>
				) : allChallenges.length === 0 ? (
					<div className="py-4 text-center text-gray-500">
						필터링된 챌린지가 없습니다.
					</div>
				) : (
					<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-2.5">
						{allChallenges.map((challenge) => (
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
				)}

				{/* 무한스크롤 감지 ref */}
				{hasMore && (
					<div ref={loadMoreRef} className="py-4 text-center">
						{isFetchingNextPage && (
							<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
								{Array.from({ length: 3 }).map((_, index) => (
									/* eslint-disable react/no-array-index-key */
									<ChallengeCardSkeleton key={`skeleton${index}`} />
								))}
							</div>
						)}
					</div>
				)}
			</div>
		</div>
	);
}
