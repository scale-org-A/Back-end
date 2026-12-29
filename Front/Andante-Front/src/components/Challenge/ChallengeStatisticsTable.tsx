import { ChallengeStatisticTableProps } from "@/types/Challenge";

export default function ChallengeStatisticsTable({
	items,
}: ChallengeStatisticTableProps) {
	return (
		<section className="py-4">
			<section className="flex justify-between py-2">
				<p className="text-[#01576F] font-semibold text-xl dark:text-[#14B8CF]">
					통계 보기
				</p>
			</section>

			<section className="px-4 py-4 shadow-md border rounded-sm">
				<section className="flex flex-row pb-2 border-b mb-2 dark:text-gray-100">
					<p className="flex-1 text-left font-bold">날짜</p>
					<p className="flex-1 text-right font-bold">기록</p>
				</section>
				{items.length === 0 && (
					<div className=" pb-1 dark:text-[#888888]">기록이 없습니다</div>
				)}
				{items.map((item) => (
					<li
						key={item.recordId}
						className="flex flex-row justify-between pb-1 dark:text-[#888888]"
					>
						<ol className="flex-1 text-left">{item.description}</ol>
						<ol className="flex-1 text-right">{item.score?.split("T")[0]}</ol>
					</li>
				))}
			</section>
		</section>
	);
}
