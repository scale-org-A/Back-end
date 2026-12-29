import { FaCrown } from "react-icons/fa6";
import { Link } from "react-router";
import { FeedDetailCompareVictoryProps } from "@/types/Feed";
import { Button } from "@/components/ui/button";

export default function FeedDetailCompareVictory({
	feedDetail,
	mySimilarity,
	yourSimilarity,
}: FeedDetailCompareVictoryProps) {
	return (
		<div className="flex flex-col max-w-[400px] mx-auto items-center gap-2">
			<span className="font-bold text-[#1E90FF]">승리</span>
			<div className="flex items-center gap-2">
				{/* 승리자 */}
				<div className="relative flex items-center justify-between w-32">
					<FaCrown
						className="absolute top-[-5px] left-[-5px] text-[#F3A221] drop-shadow-[0_0_6px_#C97E2D]"
						size={30}
					/>
					<div className="flex flex-col items-center justify-center">
						<img
							className="w-20 h-20 rounded-full"
							src={feedDetail.myProfileImage}
							alt="이긴사람프로필이미지"
						/>
						<span className="text-gray-700 text-sm">
							{feedDetail.myNickname}
						</span>
					</div>
					<span className="text-sm font-light">{mySimilarity}%</span>
				</div>
				<span className="">⚔️</span>
				{/* 패배자 */}
				<div className="flex items-center gap-2 w-32">
					<span className="text-xs font-light text-[#888888]">
						{yourSimilarity}%
					</span>
					<div className="flex flex-col items-center justify-center">
						<img
							className="w-[60px] h-[60px] rounded-full opacity-50"
							src={feedDetail.profileImage}
							alt="진사람프로필이미지"
						/>
						<span className="text-gray-700 text-sm">{feedDetail.nickname}</span>
					</div>
				</div>
			</div>
			<span className="font-light text-[#777777] dark:text-gray-300 text-center">
				{yourSimilarity && (
					<span className="text-[#1BD8F2]">
						{Number(mySimilarity - yourSimilarity).toFixed(2)}% 차이로{" "}
					</span>
				)}
				승리하셨습니다!!
				<br />
				새로운 기록을 갱신하시겠습니까?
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
