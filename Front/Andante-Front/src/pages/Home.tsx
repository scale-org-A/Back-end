import { useQuery } from "@tanstack/react-query";
import {
	getChallengesRecoomendAPI,
	getMyChallengingAPI,
} from "@/api/challenge";
import {
	ChallengeCardSkeleton,
	ChallengeList,
	ChallengeListHeaderSkeleton,
	ChallengeRankList,
} from "@/components/Challenge";
import MainProfileCard from "@/components/Profile/MainProfileCard";
import {
	ChallengePageAPIResponse,
	ChallengeRecommendAPIResponse,
} from "@/types/Challenge";
import useUserStore from "@/lib/store/userStore";
import ChallengeCarousel from "@/components/Challenge/ChallengeCarousel";
import { getMyMainProfileAPI } from "@/api/user";
import { MyMainProfileReponse } from "@/types/User";

export default function Home() {
	const { user } = useUserStore();

	const {
		data: challengesRecommendData,
		isLoading: isChallengesRecommendLoading,
		isError,
	} = useQuery<ChallengeRecommendAPIResponse>({
		queryKey: ["getChallengeRecommend"],
		queryFn: getChallengesRecoomendAPI,
		staleTime: 1000 * 60 * 5,
	});

	const { data: myChallengingData, isLoading: isMyChallengingLoading } =
		useQuery<ChallengePageAPIResponse>({
			queryKey: ["getMyChallenging"],
			queryFn: getMyChallengingAPI,
		});

	const { data: myMainProfileData, isLoading: isMyMainProfileLoading } =
		useQuery<MyMainProfileReponse>({
			queryKey: ["getMyMainProfile"],
			queryFn: getMyMainProfileAPI,
		});

	return (
		<div className="flex flex-col px-5">
			{/* 메인프로필 */}
			{myMainProfileData && (
				<MainProfileCard
					mainProfileData={myMainProfileData}
					isMyMainProfileLoading={isMyMainProfileLoading}
				/>
			)}

			{isChallengesRecommendLoading
				? /* eslint-disable react/no-array-index-key */
				  Array.from({ length: 3 }).map((_, index) => (
						<div
							key={`skeletonList-${index}`}
							className="flex flex-col gap-5 py-8"
						>
							<ChallengeListHeaderSkeleton />
							<div className="grid grid-cols-[repeat(auto-fill,_minmax(180px,_1fr))] gap-[10px]">
								{Array.from({ length: 3 }).map((_, index2) => (
									<ChallengeCardSkeleton key={`skeleton${index}-${index2}`} />
								))}
							</div>
						</div>
				  ))
				: challengesRecommendData && (
						<>
							{/* 진행 중인 챌린지 */}
							{myChallengingData &&
								(myChallengingData.challenges.length > 0 ? (
									<ChallengeCarousel
										title="진행 중"
										challenges={myChallengingData.challenges}
										imgUrl="../../src/assets/images/play_button.png"
									/>
								) : (
									<div className="flex flex-col gap-5 py-8">
										<div className="flex justify-between">
											<div className="flex gap-2 items-center">
												<img
													src="../../src/assets/images/play_button.png"
													alt="play button img"
													className="object-cover object-center size-[24px]"
												/>
												<span className="text-black dark:text-gray-300 font-bold text-2xl">
													<span className="text-[#14B8CF] font-bold">
														진행 중{" "}
													</span>
													챌린지
												</span>
											</div>
										</div>
										<span className="text-center my-5">
											진행 중인 챌린지가 없습니다.
										</span>
									</div>
								))}

							{/* 맞춤 챌린지 */}
							{challengesRecommendData.recommendedChallenges && (
								<ChallengeList
									title={`${user?.nickname}님을 위한 맞춤`}
									challenges={challengesRecommendData.recommendedChallenges}
									imgUrl="../../src/assets/images/target.png"
									isDaily={false}
								/>
							)}
							{/* 일일 챌린지 */}
							<ChallengeList
								title="일일"
								challenges={challengesRecommendData.todayChallenges}
								imgUrl="../../src/assets/images/schedule.png"
								isDaily
							/>
							{/* 인기 챌린지 */}
							<ChallengeRankList
								challenges={
									challengesRecommendData.popularChallenges.challenges
								}
								imgUrl="../../src/assets/images/fire.png"
							/>
						</>
				  )}
		</div>
	);
}
