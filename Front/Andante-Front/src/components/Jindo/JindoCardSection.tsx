import { JindoCardSectionProps } from "@/types/Jindo";
import JindoRecord from "./JindoRecord";

export default function JindoCardSection({
	startDate,
	endDate,
	jindoList,
}: JindoCardSectionProps) {
	// 날짜 범위를 YYYY-MM-DD 문자열로 변환
	const dateSet = new Set(
		jindoList?.map((jindo) =>
			new Date(jindo.createdAt).toLocaleDateString("en-CA", {
				timeZone: "Asia/Seoul",
			}),
		),
	);

	const dateRange: { createdAt: string; isActive: boolean; index: number }[] =
		[];
	const currentDate = new Date(startDate);
	let index = 1;

	while (currentDate <= endDate) {
		const formattedDate = currentDate.toLocaleDateString("en-CA", {
			timeZone: "Asia/Seoul",
		});
		dateRange.push({
			createdAt: formattedDate,
			isActive: dateSet.has(formattedDate),
			index,
		});
		currentDate.setDate(currentDate.getDate() + 1);
		index += 1;
	}

	return (
		<>
			<p className="font-semibold mb-6 mt-10 dark:text-gray-400">
				{startDate.toLocaleDateString("en-CA", {
					timeZone: "Asia/Seoul",
				})}{" "}
				~{" "}
				{endDate.toLocaleDateString("en-CA", {
					timeZone: "Asia/Seoul",
				})}{" "}
				진도 카드
			</p>
			<section className="grid gap-2 grid-cols-10 py-3 bg-[#F7F7F7] rounded-2xl px-5 dark:bg-gray-700">
				{dateRange.map((jindo) => (
					<JindoRecord
						createdAt={jindo.createdAt}
						key={jindo.index}
						isActived={jindo.isActive}
						index={jindo.index}
					/>
				))}
			</section>
		</>
	);
}
