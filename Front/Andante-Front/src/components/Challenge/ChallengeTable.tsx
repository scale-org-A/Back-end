import { ChallengeRecordTableProps } from "@/types/Challenge";

export default function ChallengeRecordTable({
	title,
	items,
}: ChallengeRecordTableProps) {
	return (
		<section className="mb-3">
			<section className="flex justify-between py-2">
				<p className="text-[#01576F] font-semibold text-xl dark:text-[#14B8CF]">
					{title}
				</p>
			</section>
			{items.length === 0 ? (
				<div>기록이 없습니다</div>
			) : (
				<section className="px-4 py-4 border rounded-md shadow-md">
					<section className="flex flex-row pb-2 border-b mb-2 dark:text-gray-100">
						<p className="flex-1 text-left font-bold">번호</p>
						<p className="flex-1 text-center font-bold">
							{items[0].createdAt ? "날짜" : "설명"}
						</p>
						<p className="flex-1 text-right font-bold">기록</p>
					</section>

					{items.map((item, index) => (
						<li
							key={item.recordId}
							className="flex flex-row justify-between pb-1 dark:text-[#888888]"
						>
							<ol className="flex-1 text-left">{index + 1}</ol>
							<ol className="flex-1 text-center">
								{item.createdAt?.split("T")[0] || item.description}
							</ol>
							<ol className="flex-1 text-right">
								{title === "진도 카드 통계"
									? `${item.score}일`
									: item.similarity ?? item.score}
							</ol>
						</li>
					))}
				</section>
			)}
		</section>
	);
}
