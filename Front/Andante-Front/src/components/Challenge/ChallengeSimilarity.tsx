import { useQuery } from "@tanstack/react-query";
import ChallengeSimilarityRankCard from "@/components/Ranking/ChallengeSimilarityRankCard";
import {
	MyChallengeRankAPIResponse,
	UserChallengeRankingResponse,
	UserRankingResponse,
} from "@/types/UserRank";
import {
	getChallengeMyRankingAPI,
	getChallengeUserRankingAPI,
} from "@/api/ranking";
import { Link } from "react-router-dom";

export default function ChallengeSimilarity({
	challengeId,
}: {
	challengeId: string;
}) {
	const {
		data: myChallengeRankingData,
		isLoading: isMyChallengeRankingLoading,
	} = useQuery<MyChallengeRankAPIResponse>({
		queryKey: ["getChallengeMyRanking"],
		queryFn: () => getChallengeMyRankingAPI(challengeId),
		enabled: !!challengeId,
	});

	const {
		data: userChallengeRankingData,
		isLoading: isUserChallengeRankingLoading,
	} = useQuery<UserChallengeRankingResponse>({
		queryKey: ["getChallengeUserRanking"],
		queryFn: () => getChallengeUserRankingAPI(challengeId),
		enabled: !!challengeId,
	});

	return (
		<div className="flex flex-col gap-5">
			<div className="font-bold text-[24px]">
				나의 유사도 <span className="text-[#14B8CF]">랭킹</span>은?
			</div>
			{myChallengeRankingData ? (
				<div className="flex flex-col gap-3 rounded-[10px] bg-[#F7F7F7]">
					<ChallengeSimilarityRankCard
						rank={myChallengeRankingData?.userSimilarityRanking.rank}
						path={myChallengeRankingData?.userSimilarityRanking.user.imgUrl}
						nickname={
							myChallengeRankingData?.userSimilarityRanking.user.nickname
						}
						similarity={
							myChallengeRankingData?.userSimilarityRanking.similarity
						}
					/>
				</div>
			) : (
				<span className="text-center py-5">기록이 존재하지 않습니다</span>
			)}
			<div className="flex items-center">
				<span className="font-semibold text-[18px]">
					통합 유사도 <span className="text-[#14B8CF]">랭킹</span>
				</span>
			</div>
			<div className="flex flex-col gap-3">
				{userChallengeRankingData ? (
					userChallengeRankingData?.rankings.map((ranking) => (
						<ChallengeSimilarityRankCard
							key={`${ranking.rank}-${ranking.user.userId}`}
							rank={ranking.rank}
							path={ranking.user.imgUrl}
							nickname={ranking.user.nickname}
							similarity={ranking.similarity}
							userId={ranking.user.userId}
						/>
					))
				) : (
					<div className="text-center py-5">기록이 존재하지 않습니다.</div>
				)}
			</div>
		</div>
	);
}
