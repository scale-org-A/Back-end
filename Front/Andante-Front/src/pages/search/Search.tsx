import { useQuery } from "@tanstack/react-query";
import { useSearchParams } from "react-router-dom";
import SearchRankCard from "@/components/Search/SearchRankCard";
import SearchResult from "@/components/Search/SearchResult";
import { ChallengesRankingAPIResponse } from "@/types/Challenge";
import { getSearchRankChallengesAPI } from "@/api/challenge";
import SearchRankCardSkeleton from "@/components/Search/SearchRankCardSkeleton";

function formatDate(dateStr: string): string {
	const date = new Date(dateStr);
	const month = date.getMonth() + 1; // 월은 0부터 시작하므로 1을 더해줍니다.
	const day = date.getDate();
	const weekdays = [
		"일요일",
		"월요일",
		"화요일",
		"수요일",
		"목요일",
		"금요일",
		"토요일",
	];
	const weekday = weekdays[date.getDay()];
	const hours = date.getHours().toString().padStart(2, "0");
	const minutes = date.getMinutes().toString().padStart(2, "0");

	return `${month}월 ${day}일 ${weekday} ${hours}:${minutes}`;
}

export default function Search() {
	const [searchParams] = useSearchParams();
	const query = searchParams.get("keyword");
	const { data: searchRankData, isLoading: isSearchRankLoading } =
		useQuery<ChallengesRankingAPIResponse>({
			queryKey: ["searchRank"],
			queryFn: getSearchRankChallengesAPI,
		});

	// q 파라미터가 없을 경우 (검색 전 컴포넌트)
	return query ? (
		<SearchResult query={query} />
	) : (
		<div className="flex flex-col gap-4 p-5">
			<div className="flex flex-col">
				{searchRankData?.endTime && (
					<span className="text-xs text-[#666666]">
						{formatDate(searchRankData?.endTime)}
					</span>
				)}
				<span className="text-xl font-bold">
					지금 가장 많이 도전하고 있어요
				</span>
			</div>
			<div className="flex flex-col gap-2">
				{/* 챌린지 인기 랭킹 (검색 전 컴포넌트) */}
				{/* eslint-disable no-nested-ternary */}
				{isSearchRankLoading
					? Array.from({ length: 10 }).map((_, index) => (
							/* eslint-disable react/no-array-index-key */
							<SearchRankCardSkeleton key={`skeleton${index}`} />
					  ))
					: searchRankData &&
					  (searchRankData?.challenges.length > 0 ? (
							searchRankData.challenges.map((challenge, index) => (
								<SearchRankCard
									key={challenge.challengeId}
									challengeId={challenge.challengeId}
									rank={index + 1}
									composer={challenge.song.composerName}
									song={challenge.song.songTitle}
									likes={challenge.likes}
									isLiked={challenge.isLiked}
									level={challenge.song.level}
									similarity={challenge.maxSimilarity}
									instrument={challenge.song.instrumentName}
									challengeImgUrl={challenge.challengeImgUrl}
									moods={challenge.song.moods}
								/>
							))
					  ) : (
							<span className="mx-auto mt-10">
								챌린지 랭킹 데이터가 존재하지 않습니다.
							</span>
					  ))}
			</div>
		</div>
	);
}
