import { Link } from "react-router";
import { useQuery } from "@tanstack/react-query";
import UserRankList from "@/components/Ranking/UserRankList.tsx";
import TopThreeCards from "@/components/Ranking/TopThreeCards.tsx";
import UserRankCard from "@/components/Ranking/UserRankCard";
import { getMyRankingAPI, getUserRankingAPI } from "@/api/ranking";
import {
	MyRankProfileAPIResponse,
	UserRankingResponse,
} from "@/types/UserRank";
import RankingSkeleton from "@/components/Ranking/RankingSkeleton";
import { Button } from "@/components/ui/button";

export default function Ranking() {
	const { data: myRankingData, isLoading: isMyRankingLoading } =
		useQuery<MyRankProfileAPIResponse>({
			queryKey: ["getMyRanking"],
			queryFn: getMyRankingAPI,
		});

	const { data: userRankingData, isLoading: isUserRankingLoading } =
		useQuery<UserRankingResponse>({
			queryKey: ["getUserRanking"],
			queryFn: getUserRankingAPI,
		});

	return (
		<div className="flex flex-col gap-6 p-5">
			{isUserRankingLoading ? (
				<RankingSkeleton />
			) : (
				<>
					<div className="flex flex-col gap-3">
						<div className="font-semibold text-xl">나의 랭킹은?</div>
						<div className="flex flex-col gap-3 rounded-[10px] bg-[#F7F7F7] dark:bg-gray-700">
							{myRankingData ? (
								<UserRankCard userExpRanking={myRankingData.userExpRanking} />
							) : (
								<div className="py-3 gap-3 flex flex-col items-center justify-center">
									<span className="mx-auto">로그인 후 확인이 가능합니다.</span>
									<Button
										asChild
										className="w-16 rounded-[8px] h-8 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
									>
										<Link to="/auth/login">로그인</Link>
									</Button>
								</div>
							)}
						</div>
					</div>
					{userRankingData && (
						<TopThreeCards rankings={userRankingData.rankings.slice(0, 3)} />
					)}
					{userRankingData && (
						<UserRankList rankings={userRankingData.rankings.slice(3, 10)} />
					)}
				</>
			)}
		</div>
	);
}
