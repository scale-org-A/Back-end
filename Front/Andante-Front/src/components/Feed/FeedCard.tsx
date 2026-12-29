import { FaRegHeart, FaRegComment } from "react-icons/fa6";

export default function FeedCard() {
	return (
		<div className="flex flex-col py-3 border-b dark:border-b-gray-600 gap-3">
			<div className="flex gap-3">
				<img
					className="w-10 h-10 rounded-full"
					src="../../src/assets/images/profile_img2.png"
					alt="반주킹"
				/>
				<div className="flex flex-grow justify-between items-center">
					<div className="flex flex-col">
						<span className="text-sm font-medium">
							반주킹
							<span className="text-xs font-medium text-[#888888] dark:text-gray-400">
								{" "}
								• 1월 7일
							</span>
						</span>
					</div>
				</div>
			</div>
			<div className="w-[470px] h-[585px] border rounded-[8px] flex items-center bg-black">
				<img
					className="w-[468px]"
					src="../../src/assets/images/feed_thumbnail.png"
					alt="챌린지영상_썸네일"
				/>
			</div>
			<div className="flex gap-3.5">
				<div className="flex gap-2.5">
					<FaRegHeart className="size-6" />
					<p className="font-semibold">11</p>
				</div>
				<div className="flex gap-2.5">
					<FaRegComment className="size-6" />
					<p className="font-semibold">8</p>
				</div>
			</div>
			<span className="text-sm font-medium">
				반주킹
				<span className="font-light text-[#444444] dark:text-gray-400">
					{" "}
					제가 개인적으로 좋아하는 월광 소나타를 편곡해서 연주해봤습니다. 많은
					관심 부탁드리고 초보라서ㅠㅠ 욕설은 자제해주세요!
				</span>
			</span>
		</div>
	);
}
