interface ExpBarProps {
	nowLevelExp: number;
	nowLevelMaxExp: number;
	myPage: boolean;
}

export default function ExpBar({
	nowLevelExp,
	nowLevelMaxExp,
	myPage,
}: ExpBarProps) {
	const progress = (nowLevelExp / nowLevelMaxExp) * 100;

	return (
		<div
			className={`relative w-full h-8 rounded-full bg-[#F7F7F7] dark:bg-gray-${
				myPage ? "700" : "800"
			} overflow-hidden`}
		>
			<div
				className="h-full rounded-full transition-all bg-gradient-to-r from-[#111111] to-[#555555] dark:from-gray-700 dark:via-gray-500 dark:to-gray-300"
				style={{ width: `${progress}%` }}
			>
				<span className="absolute left-1/2 top-1/2 transform -translate-x-1/2 -translate-y-1/2 text-gray-400 font-bold text-sm">
					{nowLevelExp} / {nowLevelMaxExp} EXP
				</span>
			</div>
		</div>
	);
}
