import { Link } from "react-router";
import { Button } from "@/components/ui/button";
import BadgeBach1 from "@/assets/images/badges/badge_bach1.png";

export default function FeedDetailCompareNoRecord({
	songId,
}: {
	songId: number;
}) {
	return (
		<div className="flex flex-col px-5 gap-2">
			<span className="text-xl dark:text-gray-300">🆚 나와 비교하기</span>
			<div className="flex gap-2 flex-wrap">
				<span className="inline-flex items-center gap-2 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-[#666666] dark:text-gray-600 text-xs font-medium">
					<span>
						💎 첫 도전 시 추가{" "}
						<strong className="font-bold">2500 경험치</strong>
					</span>
				</span>
				<span className="inline-flex items-center gap-2 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-[#666666] dark:text-gray-600 text-xs font-medium">
					<img className="h-5" src={BadgeBach1} alt="바흐뱃지" />첫 도전 하시면{" "}
					<strong className="font-bold">뱃지 획득 가능!!</strong>
				</span>
			</div>
			<div className="flex flex-col items-center gap-2 px-30 py-3 bg-[#F7F7F7] dark:bg-gray-700 rounded-2xl">
				<span className="font-light text-[#777777] dark:text-gray-300 text-center">
					기록이 없습니다..
					<br />
					바로 도전하여 비교하시겠습니까?
				</span>
				<Button
					asChild
					className="w-32 rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
				>
					<Link to={`/challenge/${songId}`}>도전하기</Link>
				</Button>
			</div>
		</div>
	);
}
