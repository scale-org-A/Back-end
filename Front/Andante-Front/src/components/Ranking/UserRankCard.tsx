import { Link } from "react-router";
import UserRankProfileButton from "@/components/Ranking/UserRankProfileButton.tsx";
import {
	MyRankProfileAPIResponse,
	UserRankProfileProps,
} from "@/types/UserRank.ts";

export interface UserRankCardProps {
	userExpRanking: UserRankProfileProps;
}

export default function UserRankCard({
	userExpRanking,
}: MyRankProfileAPIResponse) {
	return (
		<div className="flex p-2.5 justify-between items-center self-stretch border-b-[1.5px] rounded-[10px] dark:bg-gray-700">
			<div className="flex gap-3 items-center">
				<div className="font-semibold text-[18px] w-5 dark:text-gray-200">
					{userExpRanking.rank}
				</div>
				<div className="flex gap-3 items-center">
					<img
						src={userExpRanking.user.imgUrl}
						alt="사진"
						className="rounded-full w-[52px] h-[52px]"
					/>
					<div>
						<div className="font-semibold text-[18px] dark:text-gray-200">
							{userExpRanking.user.nickname}
						</div>
						{userExpRanking.level && userExpRanking.exp ? (
							<div className="flex gap-3 text-[14px] items-center">
								<div className="font-semibold text-gray-500 dark:text-gray-400">
									{userExpRanking.level} Lv
								</div>
								<div className="font-semibold text-[#9B9B9B]">
									{userExpRanking.exp.toLocaleString()} exp
								</div>
							</div>
						) : null}
					</div>
				</div>
			</div>
			<Link to={`/profile/${userExpRanking.user.userId}`}>
				<UserRankProfileButton />
			</Link>
			{/* {level && exp ? (
				<UserRankProfileButton />
			) : (
				<div className="font-semibold">{similarity}%</div>
			)} */}
		</div>
	);
}
