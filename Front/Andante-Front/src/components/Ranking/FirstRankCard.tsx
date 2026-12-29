import { useNavigate } from "react-router";
import { UserRankProfileProps } from "@/types/UserRank.ts";

export default function FirstRankCard({
	rank,
	level,
	exp,
	user,
}: UserRankProfileProps) {
	const navigate = useNavigate();

	const handleClick = () => {
		navigate(`/profile/${user.userId}`);
	};
	return (
		<div
			onClick={handleClick}
			onKeyDown={(e) => {
				if (e.key === "Enter" || e.key === " ") {
					handleClick();
				}
			}}
			role="button"
			tabIndex={0}
			className="flex flex-col items-center justify-center gap-2 flex-1 rounded-[25px] bg-gradient-to-b from-white via-[rgba(247,254,255,0.60)] to-[#F8FFFF] shadow-[0px_2px_8px_0px_rgba(0,0,0,0.18)] cursor-pointer dark:bg-none dark:bg-gray-700"
		>
			<div className="relative">
				<img
					className="absolute top-[-20px] left-[-10px] w-16 h-16"
					src="/src/assets/images/user_rank1.png"
					alt="1emd"
				/>
				<img
					src={user.imgUrl}
					alt="사진"
					className="rounded-full w-[100px] h-[100px]"
				/>
			</div>
			<div className="font-bold text-[24px] dark:text-gray-200">
				{user.nickname}
			</div>
			<div className="font-bold text-[20px] text-[#FF6F61]">{level} Lv</div>
			<div className="font-semibold text-[14px] text-[#9B9B9B]">
				{exp.toLocaleString()} exp
			</div>
		</div>
	);
}
