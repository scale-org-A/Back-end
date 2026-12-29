import UserRankProfileButton from "@/components/Ranking/UserRankProfileButton.tsx";
import { ChallengeSimilarityRankProps } from "@/types/UserRank.ts";
import { Link } from "react-router";

export default function ChallengeSimilarityRankCard({
	rank,
	path,
	nickname,
	level,
	exp,
	similarity,
	userId,
}: ChallengeSimilarityRankProps) {
	return (
		<div className="flex p-2.5 justify-between items-center self-stretch border-b-[1.5px] rounded-[10px] dark:bg-gray-700">
			<div className="flex gap-3 items-center">
				<div className="font-semibold text-[18px] w-5 dark:text-gray-200">
					{rank}
				</div>
				<div className="flex gap-3 items-center">
					<Link to={`/profile/${userId}`}>
						<img
							src={path}
							alt="사진"
							className="rounded-full w-[52px] h-[52px]"
						/>
					</Link>
					<div>
						<Link to={`/profile/${userId}`}>
							<div className="font-semibold text-[18px] dark:text-gray-200">
								{nickname}
							</div>
						</Link>
						{level && exp ? (
							<div className="flex gap-3 text-[14px] items-center">
								<div className="font-semibold text-[#14B8CF]">{level} Lv</div>

								<div className="font-semibold text-[#9B9B9B]">
									{exp.toLocaleString()} exp
								</div>
							</div>
						) : null}
					</div>
				</div>
			</div>
			{level && exp ? (
				<UserRankProfileButton />
			) : (
				similarity && <div className="font-semibold">{similarity}%</div>
			)}
		</div>
	);
}
