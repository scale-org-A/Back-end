import FirstRankCard from "@/components/Ranking/FirstRankCard.tsx";
import SecondRankCard from "@/components/Ranking/SecondRankCard.tsx";
import ThirdRankCard from "@/components/Ranking/ThirdRankCard.tsx";
import { UserRankProfileProps } from "@/types/UserRank";

export interface TopThreeCardsProps {
	rankings: UserRankProfileProps[];
}

export default function TopThreeCards({ rankings }: TopThreeCardsProps) {
	return (
		<div className="flex flex-col gap-3">
			<div className="font-bold text-2xl">
				총 <span className="text-[#14B8CF]">경험치</span> 랭킹
			</div>
			{/* props: 프로필 사진, 이름, 레벨, 경험치 */}
			<div className="flex h-[300px] gap-2.5">
				<FirstRankCard
					rank={rankings[0].rank}
					level={rankings[0].level}
					exp={rankings[0].exp}
					user={rankings[0].user}
				/>
				<div className="flex flex-col flex-1 gap-2.5">
					<SecondRankCard
						rank={rankings[1].rank}
						level={rankings[1].level}
						exp={rankings[1].exp}
						user={rankings[1].user}
					/>
					<ThirdRankCard
						rank={rankings[2].rank}
						level={rankings[2].level}
						exp={rankings[2].exp}
						user={rankings[2].user}
					/>
				</div>
			</div>
		</div>
	);
}
