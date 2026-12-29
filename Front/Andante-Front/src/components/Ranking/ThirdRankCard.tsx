import { useNavigate } from "react-router";
import { UserRankProfileProps } from "@/types/UserRank.ts";

export default function ThirdRankCard({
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
			className="flex items-center p-2 md:p-3 gap-3 md:gap-6 justify-center flex-1 rounded-[20px] md:rounded-[25px] bg-gradient-to-b from-white via-[rgba(247,254,255,0.60)] to-[#F8FFFF] shadow-[0px_2px_8px_0px_rgba(0,0,0,0.18)] cursor-pointer dark:bg-none dark:bg-gray-700"
		>
			<div className="relative">
				<img
					className="absolute top-[-8px] left-[-8px] w-10 h-10 md:w-12 md:h-12"
					src="/src/assets/images/user_rank3.png"
					alt="순위 아이콘"
				/>
				<img
					src={user.imgUrl}
					alt="사진"
					className="rounded-full w-[80px] h-[80px] md:w-[100px] md:h-[100px]"
				/>
			</div>
			<div className="flex flex-col gap-1 md:gap-2 items-center justify-center">
				<div className="font-bold text-lg md:text-[24px] dark:text-gray-200">
					{user.nickname}
				</div>
				<div className="font-bold text-[14px] md:text-[20px] text-[#5DB535]">
					{level} Lv
				</div>
				<div className="font-semibold text-xs md:text-[14px] text-[#9B9B9B]">
					{exp.toLocaleString()} exp
				</div>
			</div>
		</div>
	);
}
