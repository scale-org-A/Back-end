import { Link } from "react-router";
import JindoCard from "./JindoCard";
import { MainProfileCardJindoProps } from "@/types/Jindo";

interface MainProfileCardWeeklyJindoListProps {
	weeklyJindoList: MainProfileCardJindoProps[];
}

export default function MainProfileCardWeeklyJindoList({
	weeklyJindoList,
}: MainProfileCardWeeklyJindoListProps) {
	return (
		<div className="flex flex-col px-2.5 py-3.5">
			<div className="flex justify-between items-center">
				<p className="text-sm font-semibold dark:text-gray-400">
					주간 진도 카드
				</p>
				<Link to="/auth/mypage">
					<p className="text-xs font-semibold text-[#888888] dark:text-gray-500">
						전체 보기
					</p>
				</Link>
			</div>
			<div className="flex flex-wrap items-center gap-[7px] mt-2">
				{weeklyJindoList.map((streak) => (
					<JindoCard
						key={streak.createdAt}
						day={parseInt(streak.createdAt.split("-")[2], 10)}
						level={streak.count >= 5 ? 5 : streak.count}
						count={streak.count}
					/>
				))}
			</div>
		</div>
	);
}
