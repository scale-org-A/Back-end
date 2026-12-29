import { Link } from "react-router";
import { FeedDetailCompareVictoryProps } from "@/types/Feed";
import { Button } from "@/components/ui/button";

export default function FeedDetailCompareTie({
	feedDetail,
	mySimilarity,
	yourSimilarity,
}: FeedDetailCompareVictoryProps) {
	return (
		<div className="flex flex-col max-w-[400px] mx-auto items-center gap-2">
			<span className="font-bold">동점</span>
			<div className="flex items-center gap-2">
				{/* 나 */}
				<div className="flex items-center justify-between w-32">
					<div className="flex flex-col items-center justify-center">
						<img
							className="w-16 h-16 rounded-full"
							src={feedDetail.myProfileImage}
							alt="내프로필이미지"
						/>
						<span className="text-gray-700 text-sm">
							{feedDetail.myNickname}
						</span>
					</div>
					<span className="text-sm font-light">{mySimilarity}%</span>
				</div>
				<span className="">⚔️</span>
				{/* 상대방 */}
				<div className="flex items-center justify-between w-32">
					<span className="text-sm font-light">{yourSimilarity}%</span>
					<div className="flex flex-col items-center justify-center">
						<img
							className="w-16 h-16 rounded-full"
							src={feedDetail.profileImage}
							alt="상대프로필이미지"
						/>
						<span className="text-gray-700 text-sm">{feedDetail.nickname}</span>
					</div>
				</div>
			</div>
			<span className="font-light text-[#777777] dark:text-gray-300 text-center">
				동점입니다!
				<br />
				조금만 더 하시면 승리하실 수 있을 것 같아요!!
			</span>
			{feedDetail.song && (
				<Button
					asChild
					className="w-32 rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
				>
					<Link to={`/challenge/${feedDetail.song.songId}`}>도전하기</Link>
				</Button>
			)}
		</div>
	);
}
