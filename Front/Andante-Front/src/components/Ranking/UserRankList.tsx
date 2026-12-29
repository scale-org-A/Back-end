import UserRankCard from "@/components/Ranking/UserRankCard";
import { UserRankProfileProps } from "@/types/UserRank";

export interface UserRankListProps {
	rankings: UserRankProfileProps[];
}

export default function UserRankList({ rankings }: UserRankListProps) {
	return (
		<div className="flex flex-col gap-3">
			{rankings.map((ranking) => (
				<UserRankCard key={ranking.rank} userExpRanking={ranking} />
			))}
		</div>
	);
}
