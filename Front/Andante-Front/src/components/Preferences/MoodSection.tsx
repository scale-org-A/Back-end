import { Checkbox } from "@/components/ui/checkbox";
import { Button } from "@/components/ui/button";
import { MoodSectionProps } from "@/types/Preferences";

const moods = [
	{ tagId: 1, tagName: "낭만적인" },
	{ tagId: 2, tagName: "행복한" },
	{ tagId: 3, tagName: "슬픈" },
	{ tagId: 4, tagName: "편안한" },
	{ tagId: 5, tagName: "활기찬" },
	{ tagId: 6, tagName: "유쾌한" },
	{ tagId: 7, tagName: "축하하는" },
	{ tagId: 8, tagName: "비극적인" },
	{ tagId: 9, tagName: "열정적인" },
	{ tagId: 10, tagName: "극적인" },
];

export default function MoodSection({
	selected,
	onValueChange,
	onBack,
	onSubmit,
}: MoodSectionProps) {
	const handleCheckboxChange = (moodId: number) => {
		const updated = selected.includes(moodId)
			? selected.filter((id) => id !== moodId)
			: [...selected, moodId];

		onValueChange(updated);
	};

	return (
		<div className="flex flex-col mt-20 gap-5">
			<span className="text-2xl font-bold text-center relative">
				선호하는 분위기
				<span
					className="absolute left-0 text-sm text-[#888888] leading-8 cursor-pointer"
					onClick={onBack}
					role="button"
					tabIndex={0}
					onKeyPress={(e) => e.key === "Enter" && onBack()}
				>
					뒤로가기
				</span>
				<span className="absolute right-0 text-sm text-[#888888] leading-8">
					3 / 3
				</span>
			</span>

			<div className="flex flex-col gap-3">
				{moods.map((item) => (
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
				<div className="flex items-center space-x-2 cursor-pointer mt-2">
					<Checkbox id="privacyConsent" />
					<label
						htmlFor="privacyConsent"
						className="text-sm font-medium cursor-pointer"
					>
						[선택] 개인 정보 수집에 동의합니다.
					</label>
				</div>
			</div>

			<Button
				className="w-full rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
				onClick={onSubmit}
			>
				회원가입
			</Button>
		</div>
	);
}
