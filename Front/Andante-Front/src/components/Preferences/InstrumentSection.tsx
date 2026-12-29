import { Checkbox } from "@/components/ui/checkbox";
import { Button } from "@/components/ui/button";
import { InstrumentSectionProps } from "@/types/Preferences";

const instruments = [
	{ tagId: 1, tagName: "피아노" },
	{ tagId: 2, tagName: "바이올린" },
	{ tagId: 3, tagName: "비올라" },
	{ tagId: 4, tagName: "첼로" },
	{ tagId: 5, tagName: "콘트라베이스" },
	{ tagId: 6, tagName: "플루트" },
	{ tagId: 7, tagName: "클라리넷" },
	{ tagId: 8, tagName: "오보에" },
	{ tagId: 9, tagName: "호른" },
];

export default function InstrumentSection({
	selected,
	onValueChange,
	onNext,
	onSkip,
}: InstrumentSectionProps) {
	// 체크박스 토글
	const handleCheckboxChange = (instrumentId: number) => {
		const updated = selected.includes(instrumentId)
			? selected.filter((id) => id !== instrumentId)
			: [...selected, instrumentId];

		onValueChange(updated);
	};

	return (
		<div className="flex flex-col mt-20 gap-5">
			<span className="text-2xl font-bold text-center relative">
				선호하는 악기
				<span className="absolute right-0 text-sm text-[#888888] leading-8">
					1 / 3
				</span>
			</span>

			<div className="flex flex-col gap-3">
				{instruments.map((item) => (
					<div
						key={item.tagId}
						className="flex items-center space-x-2 cursor-pointer"
					>
						<Checkbox
							id={String(item.tagId)}
							checked={selected.includes(item.tagId)}
							onCheckedChange={() => handleCheckboxChange(item.tagId)}
						/>
						<label
							htmlFor={String(item.tagId)}
							className="text-sm font-medium cursor-pointer"
						>
							{item.tagName}
						</label>
					</div>
				))}
			</div>

			<Button
				className="w-full rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
				onClick={onNext}
			>
				다음
			</Button>

			<span
				className="text-sm text-[#888888] cursor-pointer text-center"
				onClick={onSkip}
				role="button"
				tabIndex={0}
				onKeyPress={(e) => e.key === "Enter" && onSkip()}
			>
				건너뛰기
			</span>
		</div>
	);
}
