import ExpBar from "./ExpBar";
import { MainProfileCardInfoProps } from "@/types/User";

export default function MainProfileCardInfo({
	nickname,
	imageURL,
	level,
	nowLevelExp,
	nowLevelMaxExp,
}: MainProfileCardInfoProps) {
	return (
		<div className="flex">
			<img
				className="w-32 h-32 rounded-full p-2.5"
				src={imageURL}
				alt={nickname}
			/>
			<div className="flex flex-col p-2.5 flex-grow justify-between">
				<div className="flex justify-between items-center">
					<p className="text-xl font-bold dark:text-gray-200">{nickname}</p>
					<span className="h-8 bg-[#1BD8F2] dark:bg-[#0288a6] px-5 rounded-2xl text-white text-xl font-bold leading-8">
						Level {level}
					</span>
				</div>
				<div className="flex flex-col gap-1">
					<p className="text-xs text-[#888888] dark:text-gray-400 font-semibold">
						경험치
					</p>
					<ExpBar
						nowLevelExp={nowLevelExp}
						nowLevelMaxExp={nowLevelMaxExp}
						myPage={false}
					/>
				</div>
			</div>
		</div>
	);
}
